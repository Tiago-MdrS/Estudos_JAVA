
package br.com.financecontrol.interfacegrafica;

import br.com.financecontrol.Transacao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class TelaHistorico extends JPanel {

    private final ArrayList<Transacao> historico;

    private JTable tabela;
    private DefaultTableModel modeloTabela;

    private final DateTimeFormatter formatoData =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public TelaHistorico(ArrayList<Transacao> historico) {
        this.historico = historico;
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

        add(titulo, BorderLayout.NORTH);
        add(rolagem, BorderLayout.CENTER);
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
}
