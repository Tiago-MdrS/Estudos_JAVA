
package br.com.financecontrol;

import java.util.ArrayList;
import java.util.Scanner;
import java.text.NumberFormat;
import java.util.Locale;
import java.time.format.DateTimeFormatter;
import java.util.TreeMap;

public class Main {


    public static String formatarMoeda(double valor) {
        NumberFormat formato = NumberFormat.getCurrencyInstance(
                Locale.of("pt", "BR")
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

        // Verifica se o arquivo já existe.
        boolean arquivoExiste = GerenciadorArquivo.arquivoExiste();

        // Tenta carregar os dados salvos.
        Conta conta = GerenciadorArquivo.carregar(historico);

        // Se o arquivo existe, mas não foi possível carregar os dados,
        // encerra o programa para proteger o arquivo original.
        if (arquivoExiste && conta == null) {

            System.out.println("Não foi possível iniciar o Finance Control.");
            System.out.println("Verifique o arquivo de dados antes de continuar.");

            entrada.close();
            return;
        }

        // Se não existir arquivo, solicita o saldo inicial.
        if (!arquivoExiste) {

            System.out.print("Informe seu saldo inicial: ");
            double saldoInicial = entrada.nextDouble();

            if (!Double.isFinite(saldoInicial) || saldoInicial < 0) {
                System.out.println("Saldo inicial inválido!");
                entrada.close();
                return;
            }

            conta = new Conta(saldoInicial);

            GerenciadorArquivo.salvar(
                    conta.consultarSaldoInicial(),
                    historico
            );

            System.out.println("Saldo inicial registrado com sucesso!");

        } else {

            System.out.println("Dados anteriores carregados com sucesso!");
            System.out.println(
                    "Saldo atual: " + formatarMoeda(conta.consultarSaldo())
            );
        }

        while (opcao != 9) {

            System.out.println("\n========== MENU ==========");
            System.out.println("1 - Consultar saldo");
            System.out.println("2 - Registrar receita");
            System.out.println("3 - Registrar despesa");
            System.out.println("4 - Consultar histórico");
            System.out.println("5 - Consultar resumo financeiro");
            System.out.println("6 - Consultar despesas por categoria");
            System.out.println("7 - Editar transação");
            System.out.println("8 - Excluir transação");
            System.out.println("9 - Sair");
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
                    consultarDespesasPorCategoria(historico);
                    break;

                case 7:
                    editarTransacao(conta, entrada, historico);
                    break;

                case 8:
                    excluirTransacao(conta, entrada, historico);
                    break;

                case 9:
                    System.out.println(
                            "Obrigado por utilizar o Finance Control!"
                    );
                    break;

                default:
                    System.out.println("Opção inválida!");
                    break;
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
        String categoria = entrada.nextLine().trim();

        if (categoria.isEmpty()) {
            System.out.println("Erro: informe uma categoria.");
            return;
        }

        categoria = categoria.substring(0, 1).toUpperCase()
                + categoria.substring(1).toLowerCase();

        if (conta.registrarReceita(receita)) {

            historico.add(new Transacao(
                    "Receita",
                    categoria,
                    receita,
                    conta.consultarSaldo()
            ));

            System.out.println("Receita registrada!");

            // Salva os dados após registrar a receita.
            GerenciadorArquivo.salvar(
                    conta.consultarSaldoInicial(),
                    historico
            );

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
            return;
        }

        if (!conta.possuiSaldoSuficiente(despesa)) {
            System.out.println("Erro: saldo insuficiente!");
            return;
        }

        System.out.print("Informe a categoria da despesa: ");
        String categoria = entrada.nextLine().trim();

        if (categoria.isEmpty()) {
            System.out.println("Erro: informe uma categoria.");
            return;
        }

        categoria = categoria.substring(0, 1).toUpperCase()
                + categoria.substring(1).toLowerCase();

        conta.registrarDespesa(despesa);

        historico.add(new Transacao(
                "Despesa",
                categoria,
                despesa,
                conta.consultarSaldo()
        ));

        System.out.println("Despesa registrada!");

        // Salva os dados após registrar a despesa.
        GerenciadorArquivo.salvar(
                conta.consultarSaldoInicial(),
                historico
        );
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

    public static void consultarDespesasPorCategoria(
            ArrayList<Transacao> historico) {

        TreeMap<String, Double> despesasPorCategoria = new TreeMap<>();

        for (Transacao transacao : historico) {

            if (transacao.getTipo().equals("Despesa")) {

                String categoria = transacao.getCategoria();
                double valor = transacao.getValor();

                despesasPorCategoria.put(
                        categoria,
                        despesasPorCategoria.getOrDefault(categoria, 0.0) + valor
                );
            }
        }

        System.out.println("\n===== DESPESAS POR CATEGORIA =====");

        if (despesasPorCategoria.isEmpty()) {

            System.out.println("Nenhuma despesa registrada.");

        } else {

            for (String categoria : despesasPorCategoria.keySet()) {

                System.out.println(
                        categoria + ": "
                                + formatarMoeda(despesasPorCategoria.get(categoria))
                );
            }
        }
    }

    public static void editarTransacao(
            Conta conta,
            Scanner entrada,
            ArrayList<Transacao> historico) {

        if (historico.isEmpty()) {
            System.out.println("Nenhuma transação disponível para edição.");
            return;
        }

        System.out.println("\n===== TRANSAÇÕES DISPONÍVEIS =====");

        for (int i = 0; i < historico.size(); i++) {

            Transacao transacao = historico.get(i);

            System.out.println(
                    (i + 1) + " - "
                            + transacao.getTipo() + " | "
                            + transacao.getCategoria() + " | "
                            + formatarMoeda(transacao.getValor())
            );
        }

        System.out.print("Escolha a transação que deseja editar: ");
        int indice = entrada.nextInt();
        entrada.nextLine();

        if (indice < 1 || indice > historico.size()) {
            System.out.println("Transação inválida!");
            return;
        }

        Transacao transacao = historico.get(indice - 1);

        System.out.print("Informe o novo valor: ");
        double novoValor = entrada.nextDouble();
        entrada.nextLine();

        if (!Double.isFinite(novoValor) || novoValor <= 0) {
            System.out.println("Erro: informe um valor maior que zero.");
            return;
        }

        System.out.print("Informe a nova categoria: ");
        String novaCategoria = entrada.nextLine().trim();

        if (novaCategoria.isEmpty()) {
            System.out.println("Erro: informe uma categoria.");
            return;
        }

        novaCategoria = novaCategoria.substring(0, 1).toUpperCase()
                + novaCategoria.substring(1).toLowerCase();

        // Recupera o saldo inicial da conta.
        double saldoInicial = conta.consultarSaldo();

        for (Transacao item : historico) {

            if (item.getTipo().equals("Receita")) {
                saldoInicial -= item.getValor();

            } else if (item.getTipo().equals("Despesa")) {
                saldoInicial += item.getValor();
            }
        }

        // Simula as transações com o novo valor.
        double saldoSimulado = saldoInicial;

        for (Transacao item : historico) {

            double valor = item == transacao
                    ? novoValor
                    : item.getValor();

            if (item.getTipo().equals("Receita")) {

                saldoSimulado += valor;

            } else if (item.getTipo().equals("Despesa")) {

                if (valor > saldoSimulado) {
                    System.out.println(
                            "Erro: a edição deixaria o saldo negativo."
                    );
                    return;
                }

                saldoSimulado -= valor;
            }
        }

        // Aplica as alterações após validar o saldo.
        transacao.setValor(novoValor);
        transacao.setCategoria(novaCategoria);

        conta.recalcularSaldo(historico);

        // Salva os dados após editar a transação.
        GerenciadorArquivo.salvar(
                conta.consultarSaldoInicial(),
                historico
        );

        System.out.println("Transação editada com sucesso!");
    }

    public static void excluirTransacao(
            Conta conta,
            Scanner entrada,
            ArrayList<Transacao> historico) {

        if (historico.isEmpty()) {
            System.out.println("\nNão existem transações para excluir.");
            return;
        }

        System.out.println("\n=== EXCLUIR TRANSAÇÃO ===");

        for (int i = 0; i < historico.size(); i++) {
            Transacao transacao = historico.get(i);

            System.out.println("\n" + (i + 1) + " - " + transacao.getTipo());
            System.out.println("Categoria: " + transacao.getCategoria());
            System.out.println("Valor: " + formatarMoeda(transacao.getValor()));
        }

        System.out.print("\nDigite o número da transação que deseja excluir: ");
        int indice = entrada.nextInt();
        entrada.nextLine();

        if (indice < 1 || indice > historico.size()) {
            System.out.println("Erro: transação inválida!");
            return;
        }

        Transacao transacao = historico.get(indice - 1);

        System.out.print("Confirma a exclusão? (S/N): ");
        String confirmacao = entrada.nextLine();

        if (!confirmacao.trim().equalsIgnoreCase("S")) {
            System.out.println("Exclusão cancelada.");
            return;
        }

        double saldoInicial = conta.consultarSaldo();

        for (Transacao item : historico) {

            if (item.getTipo().equals("Receita")) {
                saldoInicial -= item.getValor();

            } else if (item.getTipo().equals("Despesa")) {
                saldoInicial += item.getValor();
            }
        }

        double saldoSimulado = saldoInicial;

        for (Transacao item : historico) {

            if (item == transacao) {
                continue;
            }

            if (item.getTipo().equals("Receita")) {
                saldoSimulado += item.getValor();

            } else if (item.getTipo().equals("Despesa")) {

                if (item.getValor() > saldoSimulado) {
                    System.out.println(
                            "Erro: não é possível excluir essa transação, "
                                    + "pois isso deixaria o saldo negativo."
                    );
                    return;
                }

                saldoSimulado -= item.getValor();
            }
        }

        historico.remove(indice - 1);

        conta.recalcularSaldo(historico);

        // Salva os dados após excluir a transação.
        GerenciadorArquivo.salvar(
                conta.consultarSaldoInicial(),
                historico
        );

        System.out.println("\nTransação excluída com sucesso!");
        System.out.println("Novo saldo: " + formatarMoeda(conta.consultarSaldo()));
    }
}
