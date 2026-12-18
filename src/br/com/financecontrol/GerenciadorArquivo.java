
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



    public static boolean salvar(
            double saldoInicial,
            ArrayList<Transacao> historico) {

        Path arquivoOriginal = Path.of(ARQUIVO).toAbsolutePath();
        Path arquivoTemporario = null;

        try {

            // Cria um arquivo temporário na mesma pasta do original.
            arquivoTemporario = Files.createTempFile(
                    arquivoOriginal.getParent(),
                    "financecontrol-",
                    ".tmp"
            );

            // Grava os dados no arquivo temporário.
            try (BufferedWriter escritor = Files.newBufferedWriter(
                    arquivoTemporario,
                    StandardCharsets.UTF_8)) {

                escritor.write(String.valueOf(saldoInicial));
                escritor.newLine();

                for (Transacao transacao : historico) {

                    String categoriaCodificada = Base64.getEncoder()
                            .encodeToString(
                                    transacao.getCategoria()
                                            .getBytes(StandardCharsets.UTF_8)
                            );

                    String descricao = transacao.getDescricao() == null
                            ? ""
                            : transacao.getDescricao();

                    String descricaoCodificada = Base64.getEncoder()
                            .encodeToString(
                                    descricao.getBytes(StandardCharsets.UTF_8)
                            );

                    escritor.write(
                            transacao.getTipo() + ";" +
                                    categoriaCodificada + ";" +
                                    transacao.getValor() + ";" +
                                    transacao.getDataHora() + ";" +
                                    descricaoCodificada
                    );

                    escritor.newLine();
                }
            }

            // Tenta substituir o original atomicamente.
            try {

                Files.move(
                        arquivoTemporario,
                        arquivoOriginal,
                        java.nio.file.StandardCopyOption.ATOMIC_MOVE,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING
                );

            } catch (java.nio.file.AtomicMoveNotSupportedException
                     | java.nio.file.FileAlreadyExistsException e) {

                // Alternativa quando a operação atômica não é suportada.
                Files.move(
                        arquivoTemporario,
                        arquivoOriginal,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING
                );
            }

            System.out.println("Dados salvos com sucesso!");
            return true;

        } catch (IOException e) {

            System.out.println(
                    "Erro ao salvar os dados: " + e.getMessage()
            );

            return false;

        } finally {

            // Remove o temporário caso ele ainda exista.
            if (arquivoTemporario != null) {

                try {
                    Files.deleteIfExists(arquivoTemporario);

                } catch (IOException e) {
                    System.out.println(
                            "Aviso: não foi possível remover o arquivo temporário: "
                                    + e.getMessage()
                    );
                }
            }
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

                if (dados.length != 4 && dados.length != 5) {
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

                String descricao = "";

                if (dados.length == 5) {
                    descricao = new String(
                            Base64.getDecoder().decode(dados[4]),
                            StandardCharsets.UTF_8
                    );
                }

                Transacao transacao = new Transacao(
                        tipo,
                        categoria,
                        valor,
                        0
                );

                transacao.setDataHora(dataHora);
                transacao.setDescricao(descricao);

                transacoesCarregadas.add(transacao);
            }

            double saldoSimulado = saldoInicial;

            for (Transacao transacao : transacoesCarregadas) {

                if (transacao.getTipo().equals("Receita")) {

                    saldoSimulado += transacao.getValor();

                    if (!Double.isFinite(saldoSimulado)) {
                        throw new IOException("Saldo calculado inválido.");
                    }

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
