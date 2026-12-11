
package br.com.financecontrol;

import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner entrada = new Scanner(System.in);



        double saldo = 0;
        int opcao = 0;
        ArrayList<String> historico = new ArrayList<>();

        System.out.println("===========================");
        System.out.println("      FINANCE CONTROL");
        System.out.println("===========================");

        System.out.print("Informe seu saldo inicial: ");
        saldo = entrada.nextDouble();

        if (saldo < 0) {

            System.out.println("Saldo inicial inválido!");

        } else {

            System.out.println("Saldo inicial registrado com sucesso!");

            while (opcao != 5) {

                System.out.println("\n========== MENU ==========");
                System.out.println("1 - Consultar saldo");
                System.out.println("2 - Registrar receita");
                System.out.println("3 - Registrar despesa");
                System.out.println("4 - Consultar histórico");
                System.out.println("5 - Sair");
                System.out.print("Escolha uma opção: ");

                opcao = entrada.nextInt();

                switch (opcao) {

                    case 1:
                        consultarSaldo(saldo);
                        break;

                    case 2:
                        saldo = registrarReceita(saldo, entrada, historico);
                        break;

                    case 3:
                        saldo = registrarDespesa(saldo, entrada, historico);
                        break;

                    case 4:
                        consultarHistorico(historico);
                        break;

                    case 5:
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
    public static void consultarSaldo(double saldo) {
        System.out.println("Saldo atual: R$ " + saldo);
    }

    public static double registrarReceita(double saldo, Scanner entrada, ArrayList<String> historico) {
        System.out.println("Informe o valor da receita: ");
        double receita = entrada.nextDouble();

        if (receita > 0) {
            saldo += receita;
            historico.add("Receita: R$ " + receita);
            System.out.println("Receita registrada!");
        } else{
            System.out.println("Erro: informe um valor maior que zero.");
        }
        return saldo;
    }

    public static double registrarDespesa(double saldo, Scanner entrada, ArrayList<String> historico) {
        System.out.println("Informe o valor da despesa: ");
        double despesa = entrada.nextDouble();
        if (despesa > 0) {
            saldo -= despesa;
            historico.add("Despesa: R$ " + despesa);
            System.out.println("Despesa registrada!");

        } else {
            System.out.println("Erro: informe um valor maior que zero.");
        }
        return saldo;
    }
    public static void consultarHistorico(ArrayList<String> historico) {

        System.out.println("\n===== HISTÓRICO FINANCEIRO =====");

        if (historico.isEmpty()) {
            System.out.println("Nenhuma transação registrada.");
        } else {
            for (String transacao : historico) {
                System.out.println(transacao);
            }
        }
    }

}
