package br.com.financecontrol.interfacegrafica;

import br.com.financecontrol.Conta;
import br.com.financecontrol.Transacao;

import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;

public class TelaRelatorios extends JPanel {

    private final Conta conta;
    private final ArrayList<Transacao> historico;

    private JPanel painelIndicadores;
    private JPanel painelListaCategorias;

    private JComboBox<String> filtroPeriodo;

    private final NumberFormat formatoMoeda =
            NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));

    public TelaRelatorios(Conta conta, ArrayList<Transacao> historico) {

        this.conta = conta;
        this.historico = historico;

        montarInterface();
        carregarDados();
    }

    private void montarInterface() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 246, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titulo = new JLabel("Relatórios financeiros");
        titulo.setFont(new Font("Arial", Font.BOLD, 24));

        JPanel painelConteudo = new JPanel(new BorderLayout(15, 15));
        painelConteudo.setOpaque(false);

        painelIndicadores = new JPanel(new GridLayout(2, 2, 15, 15));
        painelIndicadores.setOpaque(false);
        painelIndicadores.setBorder(
                BorderFactory.createEmptyBorder(0, 0, 10, 0)
        );

        filtroPeriodo = new JComboBox<>(new String[]{
                "Todo o período",
                "Mês atual",
                "Últimos 30 dias"
        });

        filtroPeriodo.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel painelFiltros = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );
        painelFiltros.setOpaque(false);

        painelFiltros.add(new JLabel("Período:"));
        painelFiltros.add(filtroPeriodo);

        JPanel painelSuperior = new JPanel(new BorderLayout(10, 10));
        painelSuperior.setOpaque(false);

        painelSuperior.add(painelFiltros, BorderLayout.NORTH);
        painelSuperior.add(painelIndicadores, BorderLayout.CENTER);

        painelConteudo.add(painelSuperior, BorderLayout.NORTH);
        filtroPeriodo.addActionListener(e -> carregarDados());

        JPanel painelCategorias = new JPanel(new BorderLayout(10, 10));
        painelCategorias.setBackground(Color.WHITE);
        painelCategorias.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(225, 228, 235)),
                        BorderFactory.createEmptyBorder(15, 15, 15, 15)
                )
        );

        JLabel tituloCategorias = new JLabel("Despesas por categoria");
        tituloCategorias.setFont(new Font("Arial", Font.BOLD, 18));

        painelCategorias.add(tituloCategorias, BorderLayout.NORTH);

        painelListaCategorias = new JPanel();
        painelListaCategorias.setLayout(
                new BoxLayout(painelListaCategorias, BoxLayout.Y_AXIS)
        );
        painelListaCategorias.setBackground(Color.WHITE);

        painelCategorias.add(painelListaCategorias, BorderLayout.CENTER);

        painelConteudo.add(painelCategorias, BorderLayout.CENTER);

        add(titulo, BorderLayout.NORTH);
        add(painelConteudo, BorderLayout.CENTER);
    }

    private JPanel criarCard(String titulo, String valor, Color cor) {

        JPanel card = new JPanel(new BorderLayout(5, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(225, 228, 235)),
                        BorderFactory.createEmptyBorder(15, 15, 15, 15)
                )
        );

        JLabel labelTitulo = new JLabel(titulo);
        labelTitulo.setFont(new Font("Arial", Font.PLAIN, 14));
        labelTitulo.setForeground(new Color(100, 100, 100));

        JLabel labelValor = new JLabel(valor);
        labelValor.setFont(new Font("Arial", Font.BOLD, 22));
        labelValor.setForeground(cor);

        card.add(labelTitulo, BorderLayout.NORTH);
        card.add(labelValor, BorderLayout.CENTER);

        return card;
    }

    public void carregarDados() {

        double totalReceitas = 0;
        double totalDespesas = 0;

        LinkedHashMap<String, Double> despesasPorCategoria =
                new LinkedHashMap<>();

        LocalDate hoje = LocalDate.now();

        String periodoSelecionado =
                (String) filtroPeriodo.getSelectedItem();

        LocalDate inicioPeriodo = null;

        if ("Mês atual".equals(periodoSelecionado)) {

            inicioPeriodo = hoje.withDayOfMonth(1);

        } else if ("Últimos 30 dias".equals(periodoSelecionado)) {

            inicioPeriodo = hoje.minusDays(29);
        }

        for (Transacao transacao : historico) {

            LocalDate dataTransacao =
                    transacao.getDataHora().toLocalDate();

            if (inicioPeriodo != null
                    && dataTransacao.isBefore(inicioPeriodo)) {
                continue;
            }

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

            double maiorDespesa = 0;

            for (double valor : despesasPorCategoria.values()) {
                maiorDespesa = Math.max(maiorDespesa, valor);
            }

            for (String categoria : despesasPorCategoria.keySet()) {

                double valor = despesasPorCategoria.get(categoria);

                JPanel linha = new JPanel(new BorderLayout(10, 8));
                linha.setBackground(Color.WHITE);
                linha.setBorder(
                        BorderFactory.createEmptyBorder(12, 5, 12, 5)
                );

                JPanel painelInformacoes =
                        new JPanel(new BorderLayout());

                painelInformacoes.setOpaque(false);

                JLabel nomeCategoria = new JLabel(categoria);
                nomeCategoria.setFont(
                        new Font("Arial", Font.PLAIN, 15)
                );

                JLabel valorCategoria = new JLabel(
                        formatoMoeda.format(valor)
                );

                valorCategoria.setFont(
                        new Font("Arial", Font.BOLD, 15)
                );

                valorCategoria.setForeground(new Color(220, 38, 38));

                painelInformacoes.add(
                        nomeCategoria,
                        BorderLayout.WEST
                );

                painelInformacoes.add(
                        valorCategoria,
                        BorderLayout.EAST
                );

                int percentual = maiorDespesa > 0
                        ? (int) Math.round((valor / maiorDespesa) * 100)
                        : 0;

                JProgressBar barra = new JProgressBar(0, 100);

                barra.setValue(percentual);
                barra.setStringPainted(false);
                barra.setForeground(new Color(37, 99, 235));
                barra.setBackground(new Color(230, 235, 243));
                barra.setBorderPainted(false);
                barra.setPreferredSize(new Dimension(100, 10));
                barra.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));

                linha.add(
                        painelInformacoes,
                        BorderLayout.NORTH
                );

                linha.add(
                        barra,
                        BorderLayout.CENTER
                );

                painelListaCategorias.add(linha);
            }
        }

        painelListaCategorias.revalidate();
        painelListaCategorias.repaint();
    }
}
