package com.example.app_despesas.models;

import com.google.gson.annotations.SerializedName;


/*
 * Classe que representa um usuário para atualização do mesmo.
 */
public class UserUpdateRequest {
    @SerializedName("nome")
    private String nome;

    @SerializedName("email")
    private String email;

    @SerializedName("senha")
    private String senha;

    public UserUpdateRequest(String nome, String email) {
        this.nome = nome;
        this.email = email;
    }

    public UserUpdateRequest(String nome, String email, String senha) {
        this.nome = nome;
        this.email = email;
        this.senha = senha;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }
}
