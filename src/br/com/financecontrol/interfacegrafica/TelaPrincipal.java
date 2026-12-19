
package br.com.financecontrol.interfacegrafica;

import br.com.financecontrol.Conta;
import br.com.financecontrol.Transacao;

import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class TelaPrincipal extends JFrame {

    private JPanel painelPrincipal;
    private CardLayout gerenciadorTelas;



    private JPanel painelCards;
    private JPanel painelVisaoGeral;
    private TelaHistorico telaHistorico;

    private TelaRelatorios telaRelatorios;

    private final Conta conta;
    private final ArrayList<Transacao> historico;

    public TelaPrincipal(Conta conta, ArrayList<Transacao> historico) {
        this.conta = conta;
        this.historico = historico;

        configurarJanela();
        montarInterface();
    }

    private void trocarTela(String nomeTela) {
        gerenciadorTelas.show(painelPrincipal, nomeTela);
    }

    private void configurarJanela() {
        setTitle("FinanceControl");
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(245, 246, 250));
    }

    private void montarInterface() {
        painelPrincipal = new JPanel();
        gerenciadorTelas = new CardLayout();

        painelPrincipal.setLayout(gerenciadorTelas);
        painelPrincipal.setBackground(new Color(245, 246, 250));

        painelVisaoGeral = new JPanel(new BorderLayout());
        painelVisaoGeral.setBackground(new Color(245, 246, 250));

        JLabel titulo = new JLabel("Visão geral");
        titulo.setFont(new Font("Arial", Font.BOLD, 26));
        titulo.setForeground(new Color(31, 41, 55));
        titulo.setBorder(
                BorderFactory.createEmptyBorder(30, 30, 20, 30)
        );

        painelVisaoGeral.add(titulo, BorderLayout.NORTH);

        painelCards = criarPainelCards();
        painelVisaoGeral.add(painelCards, BorderLayout.CENTER);

        painelPrincipal.add(painelVisaoGeral, "visaoGeral");

        painelPrincipal.add(
                new FormularioTransacao(
                        "Receita",
                        conta,
                        historico,
                        this::atualizarDados
                ),
                "receitas"
        );

        painelPrincipal.add(
                new FormularioTransacao(
                        "Despesa",
                        conta,
                        historico,
                        this::atualizarDados
                ),
                "despesas"
        );

        telaHistorico = new TelaHistorico(
                conta,
                historico,
                this::atualizarDados
        );
        telaRelatorios = new TelaRelatorios(
                conta,
                historico
        );
        painelPrincipal.add(telaHistorico, "historico");
        painelPrincipal.add(telaRelatorios, "relatorios");

        add(criarMenuLateral(), BorderLayout.WEST);
        add(painelPrincipal, BorderLayout.CENTER);
    }

    private JPanel criarPainelCards() {
        JPanel painel = new JPanel(new GridLayout(1, 3, 20, 0));
        painel.setBackground(new Color(245, 246, 250));
        painel.setBorder(
                BorderFactory.createEmptyBorder(20, 30, 30, 30)
        );

        double totalReceitas = 0;
        double totalDespesas = 0;

        for (Transacao transacao : historico) {

            if (transacao.getTipo().equals("Receita")) {
                totalReceitas += transacao.getValor();

            } else if (transacao.getTipo().equals("Despesa")) {
                totalDespesas += transacao.getValor();
            }
        }

        painel.add(criarCard(
                "Saldo atual",
                formatarMoeda(conta.consultarSaldo()),
                new Color(37, 99, 235)
        ));

        painel.add(criarCard(
                "Receitas",
                formatarMoeda(totalReceitas),
                new Color(22, 163, 74)
        ));

        painel.add(criarCard(
                "Despesas",
                formatarMoeda(totalDespesas),
                new Color(220, 38, 38)
        ));

        return painel;
    }


    public void atualizarDados() {

        painelVisaoGeral.remove(painelCards);

        painelCards = criarPainelCards();

        painelVisaoGeral.add(painelCards, BorderLayout.CENTER);

        telaHistorico.carregarTransacoes();

        telaRelatorios.carregarDados();

        painelVisaoGeral.revalidate();
        painelVisaoGeral.repaint();

        painelPrincipal.revalidate();
        painelPrincipal.repaint();
    }


    private String formatarMoeda(double valor) {
        NumberFormat formato = NumberFormat.getCurrencyInstance(
                Locale.of("pt", "BR")
        );

        return formato.format(valor);
    }

    private JPanel criarCard(String titulo, String valor, Color cor) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(230, 232, 238)
                ),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel textoTitulo = new JLabel(titulo);
        textoTitulo.setFont(new Font("Arial", Font.PLAIN, 15));
        textoTitulo.setForeground(new Color(107, 114, 128));

        JLabel textoValor = new JLabel(valor);
        textoValor.setFont(new Font("Arial", Font.BOLD, 24));
        textoValor.setForeground(cor);

        card.add(textoTitulo);
        card.add(Box.createVerticalStrut(15));
        card.add(textoValor);

        return card;
    }

    private JPanel criarMenuLateral() {
        JPanel menu = new JPanel();
        menu.setPreferredSize(new Dimension(230, 0));
        menu.setBackground(new Color(24, 32, 48));
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("FinanceControl");
        logo.setFont(new Font("Arial", Font.BOLD, 21));
        logo.setForeground(Color.WHITE);
        logo.setBorder(
                BorderFactory.createEmptyBorder(30, 20, 40, 10)
        );

        menu.add(logo);
        menu.add(criarBotaoMenu("Visão geral"));
        menu.add(criarBotaoMenu("Receitas"));
        menu.add(criarBotaoMenu("Despesas"));
        menu.add(criarBotaoMenu("Histórico"));
        menu.add(criarBotaoMenu("Relatórios"));

        return menu;
    }

    private JButton criarBotaoMenu(String texto) {
        JButton botao = new JButton(texto);

        botao.setFont(new Font("Arial", Font.PLAIN, 15));
        botao.setForeground(new Color(220, 225, 235));
        botao.setBackground(new Color(24, 32, 48));
        botao.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 10)
        );
        botao.setFocusPainted(false);
        botao.setHorizontalAlignment(SwingConstants.LEFT);
        botao.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 50)
        );
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));

        botao.addActionListener(e -> {
            switch (texto) {
                case "Visão geral":
                    trocarTela("visaoGeral");
                    break;

                case "Receitas":
                    trocarTela("receitas");
                    break;

                case "Despesas":
                    trocarTela("despesas");
                    break;

                case "Histórico":
                    trocarTela("historico");
                    break;
                case "Relatórios":
                    trocarTela("relatorios");
                    break;
            }
        });

        return botao;
    }
}
