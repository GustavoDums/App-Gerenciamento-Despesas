package com.example.app_despesas.models;

import com.google.gson.annotations.SerializedName;


/*
 * Classe que representa um valor.
 */
public class Valor {
    @SerializedName("id_valores")
    private int idValores;

    @SerializedName(value = "user_id", alternate = {"id_user"})
    private int idUser;

    @SerializedName("valor")
    private double valor;

    @SerializedName("categoria")
    private String categoria;

    @SerializedName("tipo")
    private String tipo;

    @SerializedName("data")
    private String data;

    @SerializedName("observacao")
    private String observacao;

    @SerializedName("data_criacao")
    private String dataCriacao;

    public Valor() {
    }

    public Valor(int idUser, double valor, String categoria, String tipo, String data, String observacao) {
        this.idUser = idUser;
        this.valor = valor;
        this.categoria = categoria;
        // Garantir que tipo está em MAIÚSCULAS
        if (tipo != null) {
            this.tipo = tipo.toUpperCase().trim();
        } else {
            this.tipo = "DESPESA";
        }
        this.data = data;
        this.observacao = observacao != null ? observacao : "";

        // Log para debug
        android.util.Log.d("Valor", "Criando Valor: idUser=" + idUser + ", valor=" + valor +
                ", categoria=" + categoria + ", tipo=" + this.tipo + ", data=" + data);
    }

    // Getters e Setters
    public int getIdValores() {
        return idValores;
    }

    public void setIdValores(int idValores) {
        this.idValores = idValores;
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo.toUpperCase();
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public String getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(String dataCriacao) {
        this.dataCriacao = dataCriacao;
    }
}

