
package br.com.financecontrol;

import java.time.LocalDateTime;

public class Transacao {

    private LocalDateTime dataHora;
    private String tipo;
    private double valor;
    private double saldoAposTransacao;
    private String categoria;
    private String descricao;

    public Transacao(
            String tipo,
            String categoria,
            double valor,
            double saldoAposTransacao
    ) {
        this.tipo = tipo;
        this.categoria = categoria;
        this.valor = valor;
        this.dataHora = LocalDateTime.now();
        this.saldoAposTransacao = saldoAposTransacao;
    }

    public String getDescricao() {
        return descricao;
    }
    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public double getSaldoAposTransacao() {
        return saldoAposTransacao;
    }

    public void setSaldoAposTransacao(double saldoAposTransacao) {
        this.saldoAposTransacao = saldoAposTransacao;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }
}
