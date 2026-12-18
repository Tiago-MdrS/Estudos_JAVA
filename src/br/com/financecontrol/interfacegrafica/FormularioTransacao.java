
package br.com.financecontrol.interfacegrafica;

import br.com.financecontrol.Conta;
import br.com.financecontrol.GerenciadorArquivo;
import br.com.financecontrol.Transacao;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class FormularioTransacao extends JPanel {

    private final Conta conta;
    private final ArrayList<Transacao> historico;
    private final Runnable aoRegistrar;

    public FormularioTransacao(
            String tipo,
            Conta conta,
            ArrayList<Transacao> historico,
            Runnable aoRegistrar) {

        this.conta = conta;
        this.historico = historico;
        this.aoRegistrar = aoRegistrar;

        montarFormulario(tipo);
    }

    private void montarFormulario(String tipo) {

        setLayout(new BorderLayout(10, 20));
        setBackground(new Color(245, 246, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JLabel titulo = new JLabel("Registrar " + tipo.toLowerCase());
        titulo.setFont(new Font("Arial", Font.BOLD, 24));
        titulo.setForeground(new Color(31, 41, 55));

        JPanel formulario = new JPanel();
        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
        formulario.setBackground(Color.WHITE);
        formulario.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel labelValor = new JLabel("Valor (R$)");
        JTextField campoValor = new JTextField();

        JLabel labelCategoria = new JLabel("Categoria");

        String[] categorias = tipo.equals("Receita")
                ? new String[]{"Salário", "Freelance", "Investimentos", "Outros"}
                : new String[]{"Alimentação", "Moradia", "Transporte", "Saúde", "Lazer", "Outros"};

        JComboBox<String> campoCategoria = new JComboBox<>(categorias);

        JLabel labelDescricao = new JLabel("Descrição");
        JTextField campoDescricao = new JTextField();

        JButton botaoRegistrar = new JButton("Registrar " + tipo.toLowerCase());
        JButton botaoLimpar = new JButton("Limpar");

        campoValor.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        campoCategoria.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        campoDescricao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        formulario.add(labelValor);
        formulario.add(Box.createVerticalStrut(8));
        formulario.add(campoValor);
        formulario.add(Box.createVerticalStrut(20));

        formulario.add(labelCategoria);
        formulario.add(Box.createVerticalStrut(8));
        formulario.add(campoCategoria);
        formulario.add(Box.createVerticalStrut(20));

        formulario.add(labelDescricao);
        formulario.add(Box.createVerticalStrut(8));
        formulario.add(campoDescricao);
        formulario.add(Box.createVerticalStrut(25));

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelBotoes.setBackground(Color.WHITE);

        painelBotoes.add(botaoRegistrar);
        painelBotoes.add(botaoLimpar);

        formulario.add(painelBotoes);

        botaoRegistrar.addActionListener(e -> {

            String valorTexto = campoValor.getText()
                    .trim()
                    .replace(",", ".");

            try {

                double valor = Double.parseDouble(valorTexto);

                if (!Double.isFinite(valor) || valor <= 0) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Informe um valor maior que zero.",
                            "Valor inválido",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                String categoria = (String) campoCategoria.getSelectedItem();

                if (categoria == null || categoria.isBlank()) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Selecione uma categoria.",
                            "Categoria inválida",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                // Atualiza o saldo conforme o tipo de transação.
                boolean operacaoValida;

                if (tipo.equals("Receita")) {
                    operacaoValida = conta.registrarReceita(valor);

                } else {
                    operacaoValida = conta.registrarDespesa(valor);
                }

                if (!operacaoValida) {

                    JOptionPane.showMessageDialog(
                            this,
                            tipo.equals("Despesa")
                                    ? "Saldo insuficiente para realizar esta despesa."
                                    : "Não foi possível registrar a receita.",
                            "Operação não realizada",
                            JOptionPane.WARNING_MESSAGE
                    );

                    return;
                }

                // Cria a transação com o saldo atualizado.
                Transacao transacao = new Transacao(
                        tipo,
                        categoria,
                        valor,
                        conta.consultarSaldo()
                );

                transacao.setDescricao(campoDescricao.getText().trim());

                // Adiciona a transação ao histórico.
                historico.add(transacao);

                // Salva os dados financeiros.
                boolean salvou = GerenciadorArquivo.salvar(
                        conta.consultarSaldoInicial(),
                        historico
                );

                if (!salvou) {

                    // Reverte a operação caso o salvamento falhe.
                    historico.remove(transacao);
                    conta.recalcularSaldo(historico);

                    JOptionPane.showMessageDialog(
                            this,
                            "Não foi possível salvar a transação.\n"
                                    + "A operação foi desfeita na memória.\n"
                                    + "Verifique o arquivo financeiro antes de tentar novamente.",
                            "Erro ao salvar",
                            JOptionPane.ERROR_MESSAGE
                    );

                    return;
                }

                // Atualiza os cards e o histórico na interface.
                aoRegistrar.run();

                // Limpa os campos após o registro bem-sucedido.
                campoValor.setText("");
                campoCategoria.setSelectedIndex(0);
                campoDescricao.setText("");

                JOptionPane.showMessageDialog(
                        this,
                        tipo + " registrada com sucesso!",
                        "Sucesso",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Informe um valor numérico válido.",
                        "Valor inválido",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        });

        botaoLimpar.addActionListener(e -> {
            campoValor.setText("");
            campoCategoria.setSelectedIndex(0);
            campoDescricao.setText("");
        });

        add(titulo, BorderLayout.NORTH);
        add(formulario, BorderLayout.CENTER);
    }
}
