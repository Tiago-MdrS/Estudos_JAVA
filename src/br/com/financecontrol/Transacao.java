
package br.com.financecontrol;

import java.time.LocalDateTime;

public class Transacao {

    private LocalDateTime dataHora;
    private String tipo;
    private double valor;
    private double saldoAposTransacao;
    private String categoria;

    public Transacao(
            String tipo,
            String categoria,
            double valor,
            double saldoAposTransacao) {
        this.tipo = tipo;
        this.categoria = categoria;
        this.valor = valor;
        this.dataHora = LocalDateTime.now();
        this.saldoAposTransacao = saldoAposTransacao;
    }

    public String getTipo() {
        return tipo;
    }

    public double getValor() {
        return valor;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public double getSaldoAposTransacao() {
        return saldoAposTransacao;
    }
    public String getCategoria() {
        return categoria;
    }
}
