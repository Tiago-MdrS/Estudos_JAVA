
package br.com.financecontrol.interfacegrafica;
import br.com.financecontrol.GerenciadorArquivo;

import br.com.financecontrol.Transacao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import br.com.financecontrol.Conta;

public class TelaHistorico extends JPanel {

    private final ArrayList<Transacao> historico;

    private final Conta conta;
    private final Runnable aoAtualizarDados;

    private JTable tabela;
    private DefaultTableModel modeloTabela;

    private final DateTimeFormatter formatoData =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public TelaHistorico(
            Conta conta,
            ArrayList<Transacao> historico,
            Runnable aoAtualizarDados
    ) {
        this.conta = conta;
        this.historico = historico;
        this.aoAtualizarDados = aoAtualizarDados;

        montarInterface();
        carregarTransacoes();
    }

    private void montarInterface() {

        setLayout(new BorderLayout(10, 20));
        setBackground(new Color(245, 246, 250));

        setBorder(
                BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        JLabel titulo = new JLabel("Histórico de transações");

        titulo.setFont(new Font("Arial", Font.BOLD, 26));
        titulo.setForeground(new Color(31, 41, 55));

        String[] colunas = {
                "Tipo",
                "Categoria",
                "Descrição",
                "Valor",
                "Data"
        };

        modeloTabela = new DefaultTableModel(colunas, 0) {

            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };

        tabela = new JTable(modeloTabela);

        tabela.setFont(new Font("Arial", Font.PLAIN, 14));
        tabela.setRowHeight(35);
        tabela.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        tabela.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        tabela.getTableHeader().setBackground(
                new Color(230, 232, 238)
        );

        tabela.setBackground(Color.WHITE);

        JScrollPane rolagem = new JScrollPane(tabela);

        rolagem.setBorder(
                BorderFactory.createLineBorder(
                        new Color(230, 232, 238)
                )
        );

        JButton botaoEditar = new JButton("Editar transação");

        botaoEditar.setFont(new Font("Arial", Font.BOLD, 14));
        botaoEditar.setForeground(Color.WHITE);
        botaoEditar.setBackground(new Color(37, 99, 235));
        botaoEditar.setFocusPainted(false);
        botaoEditar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botaoEditar.setPreferredSize(new Dimension(180, 40));

        botaoEditar.addActionListener(e -> editarTransacao());

        JButton botaoExcluir = new JButton("Excluir transação");

        botaoExcluir.setFont(new Font("Arial", Font.BOLD, 14));
        botaoExcluir.setForeground(Color.WHITE);
        botaoExcluir.setBackground(new Color(220, 38, 38));
        botaoExcluir.setFocusPainted(false);
        botaoExcluir.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botaoExcluir.setPreferredSize(new Dimension(190, 40));

        botaoExcluir.addActionListener(e -> excluirTransacao());
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        painelBotoes.setBackground(new Color(245, 246, 250));

        painelBotoes.add(botaoEditar);
        painelBotoes.add(botaoExcluir);


        add(titulo, BorderLayout.NORTH);
        add(rolagem, BorderLayout.CENTER);
        add(painelBotoes, BorderLayout.SOUTH);

    }

    public void carregarTransacoes() {

        modeloTabela.setRowCount(0);

        for (Transacao transacao : historico) {

            String descricao = transacao.getDescricao() == null
                    || transacao.getDescricao().isBlank()
                    ? "-"
                    : transacao.getDescricao();

            String valor = String.format(
                    java.util.Locale.of("pt", "BR"),
                    "R$ %.2f",
                    transacao.getValor()
            );

            String data = transacao.getDataHora()
                    .format(formatoData);

            modeloTabela.addRow(new Object[]{
                    transacao.getTipo(),
                    transacao.getCategoria(),
                    descricao,
                    valor,
                    data
            });
        }

    }
    private void editarTransacao() {

        int linhaSelecionada = tabela.getSelectedRow();

        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Selecione uma transação para editar.",
                    "Atenção",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Transacao transacao = historico.get(linhaSelecionada);

        abrirFormularioEdicao(transacao);
    }

    private void excluirTransacao() {
        int linhaSelecionada = tabela.getSelectedRow();

        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Selecione uma transação para excluir.",
                    "Atenção",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        int confirmacao = JOptionPane.showConfirmDialog(
                this,
                "Tem certeza de que deseja excluir esta transação?",
                "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE


        );
        if (confirmacao != JOptionPane.YES_OPTION) {
            return;
        }

        int indice = tabela.convertRowIndexToModel(linhaSelecionada);

        Transacao transacao = historico.get(indice);
        historico.remove(indice);
        conta.recalcularSaldo(historico);

        boolean salvo = GerenciadorArquivo.salvar(
                conta.consultarSaldoInicial(),
                historico
        );

        if (!salvo) {
            historico.add(indice, transacao);
            conta.recalcularSaldo(historico);

            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível salvar a exclusão. A transação foi restaurada.",
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        aoAtualizarDados.run();

        JOptionPane.showMessageDialog(
                this,
                "Transação excluída com sucesso!",
                "Sucesso",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void abrirFormularioEdicao(Transacao transacao) {

        JPanel formulario = new JPanel(new GridLayout(0, 1, 5, 5));

        JComboBox<String> campoTipo = new JComboBox<>(
                new String[]{"Receita", "Despesa"}
        );

        campoTipo.setSelectedItem(transacao.getTipo());

        String[] categoriasReceita = {
                "Salário", "Freelance", "Investimentos", "Outros"
        };

        String[] categoriasDespesa = {
                "Alimentação", "Moradia", "Transporte",
                "Saúde", "Lazer", "Outros"
        };

        JComboBox<String> campoCategoria = new JComboBox<>();

        Runnable atualizarCategorias = () -> {

            String categoriaAtual = (String) campoCategoria.getSelectedItem();

            campoCategoria.removeAllItems();

            String[] categorias = campoTipo.getSelectedItem().equals("Receita")
                    ? categoriasReceita
                    : categoriasDespesa;

            for (String categoria : categorias) {
                campoCategoria.addItem(categoria);
            }

            // Preserva a categoria antiga caso ela não esteja na lista.
            if (transacao.getTipo().equals(campoTipo.getSelectedItem())
                    && !java.util.Arrays.asList(categorias)
                    .contains(transacao.getCategoria())) {

                campoCategoria.addItem(transacao.getCategoria());
            }

            campoCategoria.setSelectedItem(
                    categoriaAtual != null
                            ? categoriaAtual
                            : transacao.getCategoria()
            );
        };

        campoTipo.addActionListener(e -> atualizarCategorias.run());

        atualizarCategorias.run();

        JTextField campoDescricao = new JTextField(
                transacao.getDescricao() == null
                        ? ""
                        : transacao.getDescricao()
        );

        JTextField campoValor = new JTextField(
                String.valueOf(transacao.getValor()).replace(".", ",")
        );

        formulario.add(new JLabel("Tipo"));
        formulario.add(campoTipo);

        formulario.add(new JLabel("Categoria"));
        formulario.add(campoCategoria);

        formulario.add(new JLabel("Descrição"));
        formulario.add(campoDescricao);

        formulario.add(new JLabel("Valor (R$)"));
        formulario.add(campoValor);

        int resultado = JOptionPane.showConfirmDialog(
                this,
                formulario,
                "Editar transação",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (resultado == JOptionPane.OK_OPTION) {

            try {

                String textoValor = campoValor.getText()
                        .trim()
                        .replace(",", ".");

                double novoValor = Double.parseDouble(textoValor);

                if (!Double.isFinite(novoValor) || novoValor <= 0) {
                    throw new IllegalArgumentException();
                }

                String novoTipo = (String) campoTipo.getSelectedItem();
                String novaCategoria = (String) campoCategoria.getSelectedItem();
                String novaDescricao = campoDescricao.getText().trim();

                if (novoTipo == null || novaCategoria == null) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Selecione o tipo e a categoria.",
                            "Erro",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }

                int indice = historico.indexOf(transacao);

                if (indice == -1 || !saldoPermaneceValido(
                        indice,
                        novoTipo,
                        novoValor
                )) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Essa alteração deixaria o saldo inválido.",
                            "Erro",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }

                String tipoAntigo = transacao.getTipo();
                String categoriaAntiga = transacao.getCategoria();
                String descricaoAntiga = transacao.getDescricao();
                double valorAntigo = transacao.getValor();

                transacao.setTipo(novoTipo);
                transacao.setCategoria(novaCategoria);
                transacao.setDescricao(novaDescricao);
                transacao.setValor(novoValor);

                conta.recalcularSaldo(historico);

                boolean salvo = GerenciadorArquivo.salvar(
                        conta.consultarSaldoInicial(),
                        historico
                );

                if (!salvo) {

                    transacao.setTipo(tipoAntigo);
                    transacao.setCategoria(categoriaAntiga);
                    transacao.setDescricao(descricaoAntiga);
                    transacao.setValor(valorAntigo);

                    conta.recalcularSaldo(historico);

                    JOptionPane.showMessageDialog(
                            this,
                            "Não foi possível salvar a alteração.",
                            "Erro",
                            JOptionPane.ERROR_MESSAGE
                    );

                    return;
                }

                aoAtualizarDados.run();

                JOptionPane.showMessageDialog(
                        this,
                        "Transação atualizada com sucesso!",
                        "Sucesso",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } catch (IllegalArgumentException erro) {

                JOptionPane.showMessageDialog(
                        this,
                        "Informe um valor válido e maior que zero.",
                        "Erro",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }
    private boolean saldoPermaneceValido(
            int indice,
            String novoTipo,
            double novoValor
    ) {

        double saldoSimulado = conta.consultarSaldoInicial();

        for (int i = 0; i < historico.size(); i++) {

            Transacao transacao = historico.get(i);

            String tipo = i == indice
                    ? novoTipo
                    : transacao.getTipo();

            double valor = i == indice
                    ? novoValor
                    : transacao.getValor();

            if (!Double.isFinite(valor) || valor <= 0) {
                return false;
            }

            if (tipo.equals("Receita")) {

                saldoSimulado += valor;

            } else if (tipo.equals("Despesa")) {

                if (valor > saldoSimulado) {
                    return false;
                }

                saldoSimulado -= valor;

            } else {
                return false;
            }

            if (!Double.isFinite(saldoSimulado)) {
                return false;
            }
        }

        return true;
    }
}
