package com.example.app_despesas.ui.home;

import com.example.app_despesas.models.Valor;

import java.text.DecimalFormat;
import java.util.List;


public class BalanceManager {

    private final DecimalFormat decimalFormat;

    public BalanceManager() {
        decimalFormat = new DecimalFormat("#,##0.00");
    }


    // Calcula o saldo, receitas e despesas
    public BalanceData calculateBalance(List<Valor> valorList) {
        double totalReceitas = 0;
        double totalDespesas = 0;

        for (Valor valor : valorList) {
            if ("RECEITA".equals(valor.getTipo())) {
                totalReceitas += valor.getValor();
            } else if ("DESPESA".equals(valor.getTipo())) {
                totalDespesas += valor.getValor();
            }
        }

        double saldo = totalReceitas - totalDespesas;

        return new BalanceData(
                decimalFormat.format(totalReceitas),
                decimalFormat.format(totalDespesas),
                decimalFormat.format(saldo),
                saldo
        );
    }



    public static class BalanceData {
        private final String totalReceitas;
        private final String totalDespesas;
        private final String saldo;
        private final double saldoNumerico;

        public BalanceData(String totalReceitas, String totalDespesas, String saldo, double saldoNumerico) {
            this.totalReceitas = totalReceitas;
            this.totalDespesas = totalDespesas;
            this.saldo = saldo;
            this.saldoNumerico = saldoNumerico;
        }

        public String getTotalReceitas() {
            return totalReceitas;
        }

        public String getTotalDespesas() {
            return totalDespesas;
        }

        public String getSaldo() {
            return saldo;
        }

        public double getSaldoNumerico() {
            return saldoNumerico;
        }
    }
}
