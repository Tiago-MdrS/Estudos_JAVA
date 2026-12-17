
package br.com.financecontrol;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.io.BufferedReader;
import java.io.FileReader;
import java.time.LocalDateTime;

public class GerenciadorArquivo {

    private static final String ARQUIVO = "financecontrol.txt";

    public static boolean arquivoExiste() {
        return Files.exists(Path.of(ARQUIVO));
    }

    public static void salvar(
            double saldoInicial,
            ArrayList<Transacao> historico) {

        try (BufferedWriter escritor = new BufferedWriter(
                new FileWriter(ARQUIVO, StandardCharsets.UTF_8))) {

            escritor.write(String.valueOf(saldoInicial));
            escritor.newLine();

            for (Transacao transacao : historico) {

                String categoriaCodificada = Base64.getEncoder()
                        .encodeToString(
                                transacao.getCategoria()
                                        .getBytes(StandardCharsets.UTF_8)
                        );

                escritor.write(
                        transacao.getTipo() + ";" +
                                categoriaCodificada + ";" +
                                transacao.getValor() + ";" +
                                transacao.getDataHora()
                );

                escritor.newLine();
            }

            System.out.println("Dados salvos com sucesso!");

        } catch (IOException e) {
            System.out.println("Erro ao salvar os dados: " + e.getMessage());
        }
    }

    public static Conta carregar(ArrayList<Transacao> historico) {

        ArrayList<Transacao> transacoesCarregadas = new ArrayList<>();

        try (BufferedReader leitor = new BufferedReader(
                new FileReader(ARQUIVO, StandardCharsets.UTF_8))) {

            String primeiraLinha = leitor.readLine();

            if (primeiraLinha == null) {
                throw new IOException("Arquivo vazio.");
            }

            double saldoInicial = Double.parseDouble(primeiraLinha);

            if (!Double.isFinite(saldoInicial) || saldoInicial < 0) {
                throw new IOException("Saldo inicial inválido.");
            }

            String linha;

            while ((linha = leitor.readLine()) != null) {

                String[] dados = linha.split(";", -1);

                if (dados.length != 4) {
                    throw new IOException("Formato de transação inválido.");
                }

                String tipo = dados[0];

                if (!tipo.equals("Receita") && !tipo.equals("Despesa")) {
                    throw new IOException("Tipo de transação inválido.");
                }

                String categoria = new String(
                        Base64.getDecoder().decode(dados[1]),
                        StandardCharsets.UTF_8
                );

                if (categoria.trim().isEmpty()) {
                    throw new IOException("Categoria inválida.");
                }

                double valor = Double.parseDouble(dados[2]);

                if (!Double.isFinite(valor) || valor <= 0) {
                    throw new IOException("Valor de transação inválido.");
                }

                LocalDateTime dataHora = LocalDateTime.parse(dados[3]);

                Transacao transacao = new Transacao(
                        tipo,
                        categoria,
                        valor,
                        0
                );

                transacao.setDataHora(dataHora);

                transacoesCarregadas.add(transacao);
            }

            double saldoSimulado = saldoInicial;

            for (Transacao transacao : transacoesCarregadas) {

                if (transacao.getTipo().equals("Receita")) {

                    saldoSimulado += transacao.getValor();

                } else {

                    if (transacao.getValor() > saldoSimulado) {
                        throw new IOException(
                                "Histórico possui despesas com saldo insuficiente."
                        );
                    }

                    saldoSimulado -= transacao.getValor();
                }
            }

            Conta conta = new Conta(saldoInicial);

            historico.addAll(transacoesCarregadas);
            conta.recalcularSaldo(historico);

            return conta;

        } catch (java.io.FileNotFoundException e) {

            return null;

        } catch (IOException | IllegalArgumentException e) {

            System.out.println(
                    "Erro ao carregar os dados: " + e.getMessage()
            );

            System.out.println(
                    "O arquivo original foi preservado."
            );

            return null;
        }
    }
}
