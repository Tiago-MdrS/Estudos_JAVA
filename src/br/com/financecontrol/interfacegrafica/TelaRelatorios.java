
package br.com.financecontrol.interfacegrafica;

import br.com.financecontrol.Conta;
import br.com.financecontrol.Transacao;

import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;

public class TelaRelatorios extends JPanel {

    private final Conta conta;
    private final ArrayList<Transacao> historico;

    private JPanel painelIndicadores;

    private GraficoFinanceiro graficoReceitasDespesas;
    private GraficoFinanceiro graficoDespesasCategorias;

    private JComboBox<String> filtroPeriodo;
    private JButton botaoExportar;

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

        botaoExportar = new JButton("Exportar CSV");
        botaoExportar.setFont(new Font("Arial", Font.BOLD, 13));
        botaoExportar.setBackground(new Color(37, 99, 235));
        botaoExportar.setForeground(Color.WHITE);
        botaoExportar.setFocusPainted(false);
        botaoExportar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        painelFiltros.add(botaoExportar);
        botaoExportar.addActionListener(e -> exportarCSV());

        JPanel painelSuperior = new JPanel(new BorderLayout(10, 10));
        painelSuperior.setOpaque(false);

        painelSuperior.add(painelFiltros, BorderLayout.NORTH);
        painelSuperior.add(painelIndicadores, BorderLayout.CENTER);

        painelConteudo.add(painelSuperior, BorderLayout.NORTH);

        filtroPeriodo.addActionListener(e -> carregarDados());

        JPanel painelGraficos = new JPanel(
                new GridLayout(2, 1, 15, 15)
        );
        painelGraficos.setOpaque(false);

        graficoReceitasDespesas = new GraficoFinanceiro(
                "Receitas x Despesas por mês",
                new String[]{"Receitas", "Despesas"},
                new Color[]{
                        new Color(22, 163, 74),
                        new Color(220, 38, 38)
                }
        );

        graficoDespesasCategorias = new GraficoFinanceiro(
                "Despesas por categoria",
                new String[]{"Despesas"},
                new Color[]{
                        new Color(37, 99, 235)
                }
        );

        painelGraficos.add(graficoReceitasDespesas);
        painelGraficos.add(graficoDespesasCategorias);

        JScrollPane rolagem = new JScrollPane(painelGraficos);
        rolagem.setBorder(null);
        rolagem.setOpaque(false);
        rolagem.getViewport().setOpaque(false);
        rolagem.getVerticalScrollBar().setUnitIncrement(16);

        painelConteudo.add(rolagem, BorderLayout.CENTER);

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

        LinkedHashMap<String, double[]> dadosMensais =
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

            String mes = transacao.getDataHora()
                    .format(DateTimeFormatter.ofPattern("MM/yyyy"));

            double[] valoresMes = dadosMensais.getOrDefault(
                    mes,
                    new double[]{0, 0}
            );

            if (transacao.getTipo().equals("Receita")) {

                totalReceitas += transacao.getValor();

                valoresMes[0] += transacao.getValor();
                dadosMensais.put(mes, valoresMes);

            } else if (transacao.getTipo().equals("Despesa")) {

                totalDespesas += transacao.getValor();

                valoresMes[1] += transacao.getValor();
                dadosMensais.put(mes, valoresMes);

                String categoria = transacao.getCategoria();

                despesasPorCategoria.put(
                        categoria,
                        despesasPorCategoria.getOrDefault(categoria, 0.0)
                                + transacao.getValor()
                );
            }
        }

        // Atualizar gráfico mensal
        graficoReceitasDespesas.atualizarDados(dadosMensais);

        // Preparar dados do gráfico por categoria
        LinkedHashMap<String, double[]> dadosCategorias =
                new LinkedHashMap<>();

        for (String categoria : despesasPorCategoria.keySet()) {

            dadosCategorias.put(
                    categoria,
                    new double[]{
                            despesasPorCategoria.get(categoria)
                    }
            );
        }

        // Atualizar gráfico por categoria
        graficoDespesasCategorias.atualizarDados(dadosCategorias);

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
    }

    private void exportarCSV() {

        JFileChooser seletorArquivo = new JFileChooser(
                new File(System.getProperty("user.dir"))
        );

        seletorArquivo.setDialogTitle("Salvar relatório financeiro");
        seletorArquivo.setSelectedFile(
                new File("relatorio_financeiro.csv")
        );

        int resultado = seletorArquivo.showSaveDialog(this);

        if (resultado != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File arquivo = seletorArquivo.getSelectedFile();

        if (!arquivo.getName().toLowerCase().endsWith(".csv")) {
            arquivo = new File(arquivo.getAbsolutePath() + ".csv");
        }

        if (arquivo.exists()) {

            int confirmacao = JOptionPane.showConfirmDialog(
                    this,
                    "Esse arquivo já existe. Deseja substituí-lo?",
                    "Confirmar substituição",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirmacao != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {

            salvarCSV(arquivo);

            JOptionPane.showMessageDialog(
                    this,
                    "Relatório exportado com sucesso!\nLocal: "
                            + arquivo.getAbsolutePath(),
                    "Exportação concluída",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException erro) {

            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível exportar o relatório:\n"
                            + erro.getMessage(),
                    "Erro na exportação",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void salvarCSV(File arquivo) throws IOException {

        LocalDate hoje = LocalDate.now();

        String periodoSelecionado =
                (String) filtroPeriodo.getSelectedItem();

        LocalDate inicioPeriodo = null;

        if ("Mês atual".equals(periodoSelecionado)) {

            inicioPeriodo = hoje.withDayOfMonth(1);

        } else if ("Últimos 30 dias".equals(periodoSelecionado)) {

            inicioPeriodo = hoje.minusDays(29);
        }

        DateTimeFormatter formatoData =
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

        try (BufferedWriter escritor = new BufferedWriter(
                new OutputStreamWriter(
                        new FileOutputStream(arquivo),
                        StandardCharsets.UTF_8
                ))) {

            escritor.write(0xFEFF);
            escritor.write("Tipo;Categoria;Descrição;Valor;Data");
            escritor.newLine();

            for (Transacao transacao : historico) {

                LocalDate dataTransacao =
                        transacao.getDataHora().toLocalDate();

                if (inicioPeriodo != null
                        && dataTransacao.isBefore(inicioPeriodo)) {

                    continue;
                }

                escritor.write(
                        transacao.getTipo() + ";"
                                + transacao.getCategoria() + ";"
                                + transacao.getDescricao() + ";"
                                + String.format(
                                Locale.US,
                                "%.2f",
                                transacao.getValor()
                        ) + ";"
                                + transacao.getDataHora().format(formatoData)
                );

                escritor.newLine();
            }
        }
    }
}
