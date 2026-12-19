package br.com.financecontrol.interfacegrafica;

import br.com.financecontrol.Conta;
import br.com.financecontrol.Transacao;

import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;


public class TelaRelatorios extends JPanel {

    private final Conta conta;
    private final ArrayList<Transacao> historico;
    private JPanel painelIndicadores;
    private JPanel painelListaCategorias;


    private final NumberFormat formatoMoeda =
            NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));

    public TelaRelatorios(Conta conta, ArrayList<Transacao> historico) {
        this.conta = conta;
        this.historico = historico;

        montarInterface();
        carregarDados();
    }

    private void montarInterface() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 246, 250));

        JLabel titulo = new JLabel("Relatórios financeiros");
        titulo.setFont(new Font("Arial", Font.BOLD, 26));
        titulo.setBorder(BorderFactory.createEmptyBorder(25, 25, 20, 25));

        JPanel painelConteudo = new JPanel(new BorderLayout());
        painelConteudo.setOpaque(false);


        painelIndicadores = new JPanel(new GridLayout(2, 2, 15, 15));
        painelIndicadores.setOpaque(false);
        painelIndicadores.setBorder(
                BorderFactory.createEmptyBorder(10, 25, 25, 25)
        );


        painelConteudo.add(painelIndicadores, BorderLayout.NORTH);

        JPanel painelCategorias = new JPanel(new BorderLayout());
        painelCategorias.setBackground(Color.WHITE);
        painelCategorias.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 228, 235)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel tituloCategorias = new JLabel("Despesas por categoria");
        tituloCategorias.setFont(new Font("Arial", Font.BOLD, 18));

        painelCategorias.add(tituloCategorias, BorderLayout.NORTH);

        painelListaCategorias = new JPanel();
        painelListaCategorias.setLayout(new BoxLayout(
                painelListaCategorias,
                BoxLayout.Y_AXIS
        ));
        painelListaCategorias.setBackground(Color.WHITE);

        painelCategorias.add(
                painelListaCategorias,
                BorderLayout.CENTER
        );

        painelConteudo.add(painelCategorias, BorderLayout.CENTER);

        add(titulo, BorderLayout.NORTH);
        add(painelConteudo, BorderLayout.CENTER);
    }

    private JPanel criarCard(String titulo, String valor, Color cor){

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 228, 235)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel textoTitulo = new JLabel(titulo);
        textoTitulo.setFont(new Font("Arial", Font.PLAIN, 14));
        textoTitulo.setForeground(new Color(100, 100, 100));

        JLabel textoValor = new JLabel(valor);
        textoValor.setFont(new Font("Arial", Font.BOLD, 23));
        textoValor.setForeground(cor);

        card.add(textoTitulo, BorderLayout.NORTH);
        card.add(textoValor, BorderLayout.CENTER);


        return card;
    }

    public void carregarDados() {


        double totalReceitas = 0;
        double totalDespesas = 0;

        LinkedHashMap<String, Double> despesasPorCategoria =
                new LinkedHashMap<>();

        for (Transacao transacao : historico) {

            if (transacao.getTipo().equals("Receita")) {
                totalReceitas += transacao.getValor();

            } else if (transacao.getTipo().equals("Despesa")) {
            totalDespesas += transacao.getValor();

            String categoria = transacao.getCategoria();

            despesasPorCategoria.put(
                    categoria,
                    despesasPorCategoria.getOrDefault(categoria, 0.0)
                            + transacao.getValor()
            );
        }
        }

        double saldoAtual = conta.consultarSaldo();
        double resultadoFinanceiro = totalReceitas - totalDespesas;

        painelIndicadores.removeAll();

        painelIndicadores.add(criarCard(
                "Saldo atual",
                formatoMoeda.format(saldoAtual),
                new Color(37, 99, 235)
        ));

        painelIndicadores.add(criarCard(
                "Total de receitas",
                formatoMoeda.format(totalReceitas),
                new Color(22, 163, 74)
        ));

        painelIndicadores.add(criarCard(
                "Total de despesas",
                formatoMoeda.format(totalDespesas),
                new Color(220, 38, 38)
        ));

        painelIndicadores.add(criarCard(
                "Resultado financeiro",
                formatoMoeda.format(resultadoFinanceiro),
                resultadoFinanceiro >= 0
                        ? new Color(22, 163, 74)
                        : new Color(220, 38, 38)
        ));

        painelIndicadores.revalidate();
        painelIndicadores.repaint();


        painelListaCategorias.removeAll();

        if (despesasPorCategoria.isEmpty()) {

            JLabel mensagem = new JLabel("Nenhuma despesa registrada.");
            mensagem.setFont(new Font("Arial", Font.PLAIN, 14));
            mensagem.setForeground(new Color(120, 120, 120));

            painelListaCategorias.add(mensagem);

        } else {

            for (String categoria : despesasPorCategoria.keySet()) {

                double valor = despesasPorCategoria.get(categoria);

                JPanel linha = new JPanel(new BorderLayout());
                linha.setBackground(Color.WHITE);
                linha.setBorder(BorderFactory.createEmptyBorder(12, 5, 12, 5));

                JLabel nomeCategoria = new JLabel(categoria);
                nomeCategoria.setFont(new Font("Arial", Font.PLAIN, 15));

                JLabel valorCategoria = new JLabel(
                        formatoMoeda.format(valor)
                );
                valorCategoria.setFont(new Font("Arial", Font.BOLD, 15));
                valorCategoria.setForeground(new Color(220, 38, 38));

                linha.add(nomeCategoria, BorderLayout.WEST);
                linha.add(valorCategoria, BorderLayout.EAST);

                painelListaCategorias.add(linha);
            }
        }

        painelListaCategorias.revalidate();
        painelListaCategorias.repaint();



    }
}
