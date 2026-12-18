
package br.com.financecontrol.interfacegrafica;

import br.com.financecontrol.Conta;
import br.com.financecontrol.GerenciadorArquivo;
import br.com.financecontrol.Transacao;

import javax.swing.*;
import java.util.ArrayList;

public class InicializadorGUI {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            // Verifica se o arquivo financeiro existe.
            if (!GerenciadorArquivo.arquivoExiste()) {

                JOptionPane.showMessageDialog(
                        null,
                        "Arquivo financeiro não encontrado.\n"
                                + "Nenhum dado foi criado ou alterado.",
                        "Erro ao iniciar",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            // Prepara o histórico.
            ArrayList<Transacao> historico = new ArrayList<>();

            // Carrega os dados existentes.
            Conta conta = GerenciadorArquivo.carregar(historico);

            // Impede a abertura caso o carregamento falhe.
            if (conta == null) {

                JOptionPane.showMessageDialog(
                        null,
                        "Não foi possível carregar os dados financeiros.\n"
                                + "O arquivo original foi preservado.",
                        "Erro ao carregar dados",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            // Abre a interface com os dados carregados.
            TelaPrincipal tela = new TelaPrincipal(conta, historico);
            tela.setVisible(true);
        });
    }
}
