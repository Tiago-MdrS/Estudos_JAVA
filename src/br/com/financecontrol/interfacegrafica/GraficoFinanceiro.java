
package br.com.financecontrol.interfacegrafica;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Locale;

public class GraficoFinanceiro extends JPanel {

    private final String titulo;
    private final String[] nomesSeries;
    private final Color[] coresSeries;

    private LinkedHashMap<String, double[]> dados =
            new LinkedHashMap<>();

    public GraficoFinanceiro(
            String titulo,
            String[] nomesSeries,
            Color[] coresSeries
    ) {

        this.titulo = titulo;
        this.nomesSeries = nomesSeries;
        this.coresSeries = coresSeries;

        setBackground(Color.WHITE);
        setOpaque(true);

        setPreferredSize(new Dimension(500, 300));
    }

    public void atualizarDados(
            LinkedHashMap<String, double[]> novosDados
    ) {

        dados = new LinkedHashMap<>(novosDados);

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setColor(new Color(40, 40, 40));
        g2.setFont(new Font("Arial", Font.BOLD, 18));

        g2.drawString(titulo, 20, 30);

        int larguraGrafico = getWidth() - 60;
        int alturaGrafico = getHeight() - 100;

        int inicioX = 40;
        int inicioY = 55;

        // Linhas horizontais de referência
        g2.setColor(new Color(230, 233, 240));
        g2.setStroke(new BasicStroke(1));

        for (int i = 0; i <= 4; i++) {

            int yLinha = inicioY + (alturaGrafico * i / 4);

            g2.drawLine(
                    inicioX,
                    yLinha,
                    inicioX + larguraGrafico,
                    yLinha
            );
        }

        // Identificar o maior valor
        double maiorValor = 0;

        for (double[] valores : dados.values()) {

            for (double valor : valores) {

                maiorValor = Math.max(maiorValor, valor);
            }
        }

        // Desenhar barras
        if (maiorValor > 0 && !dados.isEmpty()
                && larguraGrafico > 0 && alturaGrafico > 0) {

            int quantidadeCategorias = dados.size();

            int larguraGrupo = larguraGrafico / quantidadeCategorias;

            int larguraBarra = Math.max(
                    5,
                    larguraGrupo / (nomesSeries.length + 2)
            );

            int indiceCategoria = 0;

            for (String categoria : dados.keySet()) {

                double[] valores = dados.get(categoria);

                for (int i = 0;
                     i < valores.length && i < coresSeries.length;
                     i++) {

                    int alturaBarra = (int) (
                            (valores[i] / maiorValor) * alturaGrafico
                    );

                    int x = inicioX
                            + indiceCategoria * larguraGrupo
                            + (i + 1) * larguraBarra;

                    int y = inicioY + alturaGrafico - alturaBarra;

                    // Barra
                    g2.setColor(coresSeries[i]);

                    g2.fillRoundRect(
                            x,
                            y,
                            larguraBarra - 4,
                            alturaBarra,
                            8,
                            8
                    );

                    // Valor acima da barra
                    g2.setColor(new Color(60, 60, 60));
                    g2.setFont(new Font("Arial", Font.PLAIN, 10));

                    String valorFormatado = String.format(
                            Locale.of("pt", "BR"),
                            "%.0f",
                            valores[i]
                    );

                    int larguraValor = g2.getFontMetrics()
                            .stringWidth(valorFormatado);

                    g2.drawString(
                            valorFormatado,
                            x + (larguraBarra - larguraValor) / 2,
                            y - 5
                    );
                }

                indiceCategoria++;

                // Nome da categoria
                g2.setColor(new Color(80, 80, 80));
                g2.setFont(new Font("Arial", Font.PLAIN, 12));

                String nomeExibicao = categoria;

                if (nomeExibicao.length() > 10) {

                    nomeExibicao = nomeExibicao.substring(0, 10) + "...";
                }

                int larguraTexto = g2.getFontMetrics()
                        .stringWidth(nomeExibicao);

                int xTexto = inicioX
                        + (indiceCategoria - 1) * larguraGrupo
                        + (larguraGrupo - larguraTexto) / 2;

                g2.drawString(
                        nomeExibicao,
                        xTexto,
                        inicioY + alturaGrafico + 20
                );
            }
        }

        // Legenda
        int posicaoLegendaX = 20;
        int posicaoLegendaY = getHeight() - 15;

        g2.setFont(new Font("Arial", Font.PLAIN, 12));

        for (int i = 0;
             i < nomesSeries.length && i < coresSeries.length;
             i++) {

            g2.setColor(coresSeries[i]);

            g2.fillRect(
                    posicaoLegendaX,
                    posicaoLegendaY - 10,
                    12,
                    12
            );

            g2.setColor(new Color(70, 70, 70));

            g2.drawString(
                    nomesSeries[i],
                    posicaoLegendaX + 18,
                    posicaoLegendaY
            );

            posicaoLegendaX += 120;
        }


        g2.dispose();
    }
}
