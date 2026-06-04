package com.example.app_despesas.ui.home;

public class Transaction {
    public String title;
    public String value;
    public int dotDrawableRes;
    public String tipo; // receita or despesa
    public String data;
    public String observacao; // descrição/observação
    public int idValores; // ID do valor
    public String categoria; // categoria da transação
    public int categoryColor; // cor específica da categoria

    public Transaction(String title, String value, int dotDrawableRes) {
        this.title = title;
        this.value = value;
        this.dotDrawableRes = dotDrawableRes;
        this.categoria = title;
        this.categoryColor = CategoryColorManager.getColorForCategory(title);
    }

    public Transaction(String title, String value, int dotDrawableRes, String tipo, String data) {
        this.title = title;
        this.value = value;
        this.dotDrawableRes = dotDrawableRes;
        this.tipo = tipo;
        this.data = data;
        this.categoria = title;
        this.categoryColor = CategoryColorManager.getColorForCategory(title);
    }

    public Transaction(String title, String value, int dotDrawableRes, String tipo, String data, String observacao, int idValores) {
        this.title = title;
        this.value = value;
        this.dotDrawableRes = dotDrawableRes;
        this.tipo = tipo;
        this.data = data;
        this.observacao = observacao;
        this.idValores = idValores;
        this.categoria = title;
        this.categoryColor = CategoryColorManager.getColorForCategory(title);
    }
}
