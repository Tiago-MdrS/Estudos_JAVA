
package br.com.financecontrol;

import java.util.ArrayList;
import java.util.Scanner;
import java.text.NumberFormat;
import java.util.Locale;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.TreeMap;

public class Main {

    public static String formatarMoeda(double valor) {
        NumberFormat formato = NumberFormat.getCurrencyInstance(
                new Locale("pt", "BR")
        );

        return formato.format(valor);
    }

    public static void main(String[] args) {

        Scanner entrada = new Scanner(System.in);

        int opcao = 0;

        ArrayList<Transacao> historico = new ArrayList<>();

        System.out.println("===========================");
        System.out.println("      FINANCE CONTROL");
        System.out.println("===========================");

        System.out.print("Informe seu saldo inicial: ");
        double saldoInicial = entrada.nextDouble();

        if (saldoInicial < 0) {

            System.out.println("Saldo inicial inválido!");

        } else {

            Conta conta = new Conta(saldoInicial);

            System.out.println("Saldo inicial registrado com sucesso!");

            while (opcao != 7) {

                System.out.println("\n========== MENU ==========");
                System.out.println("1 - Consultar saldo");
                System.out.println("2 - Registrar receita");
                System.out.println("3 - Registrar despesa");
                System.out.println("4 - Consultar histórico");
                System.out.println("5 - Consultar resumo financeiro");
                System.out.println("6 - Consultar despesas por categoria");
                System.out.println("7 - Sair");
                System.out.print("Escolha uma opção: ");

                opcao = entrada.nextInt();

                switch (opcao) {

                    case 1:
                        consultarSaldo(conta);
                        break;

                    case 2:
                        registrarReceita(conta, entrada, historico);
                        break;

                    case 3:
                        registrarDespesa(conta, entrada, historico);
                        break;

                    case 4:
                        consultarHistorico(historico);
                        break;

                    case 5:
                        consultarResumo(historico, conta);
                        break;

                    case 6:
                        consultarDespesasPorcategoria(historico);
                        break;

                    case 7:
                        System.out.println("Obrigado por utilizar o Finance Control!");
                        break;

                    default:
                        System.out.println("Opção inválida!");
                        break;
                }
            }
        }

        entrada.close();
    }

    public static void consultarSaldo(Conta conta) {

        System.out.println(
                "Saldo atual: " + formatarMoeda(conta.consultarSaldo())
        );
    }

    public static void registrarReceita(
            Conta conta,
            Scanner entrada,
            ArrayList<Transacao> historico) {

        System.out.print("Informe o valor da receita: ");
        double receita = entrada.nextDouble();

        entrada.nextLine();

        System.out.print("Informe a categoria da receita: ");
        String categoria = entrada.nextLine();

        if (conta.registrarReceita(receita)) {

            historico.add(new Transacao(
                    "Receita",
                    categoria,
                    receita,
                    conta.consultarSaldo()
            ));

            System.out.println("Receita registrada!");

        } else {

            System.out.println("Erro: informe um valor maior que zero.");
        }
    }


    public static void registrarDespesa(
            Conta conta,
            Scanner entrada,
            ArrayList<Transacao> historico) {

        System.out.print("Informe o valor da despesa: ");
        double despesa = entrada.nextDouble();

        entrada.nextLine();

        if (despesa <= 0) {

            System.out.println("Erro: informe um valor maior que zero.");

        } else if (!conta.possuiSaldoSuficiente(despesa)) {

            System.out.println("Erro: saldo insuficiente!");

        } else {

            System.out.print("Informe a categoria da despesa: ");
            String categoria = entrada.nextLine();

            conta.registrarDespesa(despesa);

            historico.add(new Transacao(
                    "Despesa",
                    categoria,
                    despesa,
                    conta.consultarSaldo()
            ));

            System.out.println("Despesa registrada!");
        }
    }


    public static void consultarHistorico(
            ArrayList<Transacao> historico) {

        System.out.println("\n===== HISTÓRICO FINANCEIRO =====");

        if (historico.isEmpty()) {

            System.out.println("Nenhuma transação registrada.");

        } else {

            DateTimeFormatter formatoData =
                    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

            for (Transacao transacao : historico) {

                System.out.println(
                        transacao.getTipo() + ": "
                                + formatarMoeda(transacao.getValor())
                );

                System.out.println(
                        "Categoria: " + transacao.getCategoria()
                );

                System.out.println(
                        "Data: " + transacao.getDataHora().format(formatoData)
                );

                System.out.println(
                        "Saldo após operação: "
                                + formatarMoeda(transacao.getSaldoAposTransacao())
                );

                System.out.println("-----------------------------------");
            }
        }
    }

    public static void consultarResumo(
            ArrayList<Transacao> historico,
            Conta conta) {

        double totalReceitas = 0;
        double totalDespesas = 0;

        for (Transacao transacao : historico) {

            if (transacao.getTipo().equals("Receita")) {
                totalReceitas += transacao.getValor();

            } else if (transacao.getTipo().equals("Despesa")) {
                totalDespesas += transacao.getValor();
            }
        }

        System.out.println("\n===== RESUMO FINANCEIRO =====");
        System.out.println("Total de receitas: " + formatarMoeda(totalReceitas));
        System.out.println("Total de despesas: " + formatarMoeda(totalDespesas));
        System.out.println("Saldo atual: " + formatarMoeda(conta.consultarSaldo()));
    }

    public static void consultarDespesasPorcategoria( ArrayList<Transacao> historico) {
        TreeMap<String, Double> despesasPorcategoria = new TreeMap<>();

        for( Transacao transacao : historico) {
            if (transacao.getTipo().equals("Despesa")){
                String categoria = transacao.getCategoria();
                double valor = transacao.getValor();

                despesasPorcategoria.put(
                        categoria,
                        despesasPorcategoria.getOrDefault(categoria, 0.0) + valor
                );
            }
        }
        System.out.println("\n===== DESPESAS POR CATEGORIA =====");

        if (despesasPorcategoria.isEmpty()) {
            System.out.println("Nenhuma despesa registrada.");
        } else {
            for (String categoria : despesasPorcategoria.keySet()) {
                System.out.println(
                        categoria + ": "
                                + formatarMoeda(despesasPorcategoria.get(categoria))
                );
            }
        }
    }
}
