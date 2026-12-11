
package br.com.financecontrol;

public class Conta {

    private double saldo;

    public Conta(double saldoInicial) {
        this.saldo = saldoInicial;
    }

    public double consultarSaldo() {
        return saldo;
    }

    public void registrarReceita(double valor) {
        if (valor > 0) {
            saldo += valor;
            System.out.println("Receita registrada!");
        } else {
            System.out.println("Erro: informe um valor maior que zero.");
        }
    }

    public void registrarDespesa(double valor) {
        if (valor > 0) {
            saldo -= valor;
            System.out.println("Despesa registrada!");
        } else {
            System.out.println("Erro: informe um valor maior que zero.");
        }
    }
}
