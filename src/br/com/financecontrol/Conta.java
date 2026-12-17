
package br.com.financecontrol;

import java.util.ArrayList;

public class Conta {

    private double saldo;
    private double saldoInicial;

    public Conta(double saldoInicial) {
        if (!Double.isFinite(saldoInicial) || saldoInicial < 0) {
            throw new IllegalArgumentException("Saldo inicial inválido.");
        }

        this.saldoInicial = saldoInicial;
        this.saldo = saldoInicial;
    }

    public double consultarSaldo() {
        return saldo;
    }

    public double consultarSaldoInicial() {
        return saldoInicial;
    }

    public boolean registrarReceita(double valor) {
        if (!Double.isFinite(valor) || valor <= 0) {
            return false;
        }

        double novoSaldo = saldo + valor;

        if (!Double.isFinite(novoSaldo)) {
            return false;
        }

        saldo = novoSaldo;
        return true;
    }

    public boolean registrarDespesa(double valor) {
        if (!Double.isFinite(valor) || valor <= 0 || valor > saldo) {
            return false;
        }

        saldo -= valor;
        return true;
    }

    public boolean possuiSaldoSuficiente(double valor) {
        return Double.isFinite(valor)
                && valor >= 0
                && saldo >= valor;
    }

    public void recalcularSaldo(ArrayList<Transacao> historico) {
        saldo = saldoInicial;

        for (Transacao transacao : historico) {

            if (transacao.getTipo().equals("Receita")) {

                saldo += transacao.getValor();

            } else if (transacao.getTipo().equals("Despesa")) {

                saldo -= transacao.getValor();
            }

            transacao.setSaldoAposTransacao(saldo);
        }
    }
}
