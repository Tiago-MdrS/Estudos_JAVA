
package br.com.financecontrol;

public class Conta {

    private double saldo;

    public Conta(double saldoInicial) {
        this.saldo = saldoInicial;
    }

    public double consultarSaldo() {
        return saldo;
    }

    public boolean registrarReceita(double valor) {
        if (valor > 0) {
            saldo += valor;
            return true;
        }

        return false;
    }

    public boolean registrarDespesa(double valor) {
        if (valor > 0 && valor <= saldo) {
            saldo -= valor;
            return true;
        }

        return false;
    }

    public boolean possuiSaldoSuficiente(double valor) {
        return saldo >= valor;
    }
}
