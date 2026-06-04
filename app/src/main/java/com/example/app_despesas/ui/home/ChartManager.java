package com.example.app_despesas.ui.home;

import android.graphics.Color;

import com.example.app_despesas.models.Valor;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * Classe que gerencia a exibição do gráfico de pizza no HomeFragment.
 */
public class ChartManager {

    private final PieChart pieChart;

    public ChartManager(PieChart pieChart) {
        this.pieChart = pieChart;
        setupPieChart();
    }

    private void setupPieChart() {
        pieChart.getDescription().setEnabled(false);
        pieChart.setUsePercentValues(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleRadius(65f);
        pieChart.setTransparentCircleRadius(70f);
        pieChart.setCenterText("");
        pieChart.setDrawEntryLabels(false);
        pieChart.getLegend().setEnabled(false);
    }

    public void updateChart(List<Valor> valorList) {
        // Calcular totais por categoria (apenas despesas)
        Map<String, Double> categoryTotals = new HashMap<>();

        for (Valor valor : valorList) {
            if ("DESPESA".equals(valor.getTipo())) {
                String categoria = valor.getCategoria();
                categoryTotals.put(categoria,
                        categoryTotals.getOrDefault(categoria, 0.0) + valor.getValor());
            }
        }

        if (categoryTotals.isEmpty()) {
            pieChart.clear();
            pieChart.invalidate();
            return;
        }

        // Criar entradas do gráfico
        List<PieEntry> entries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();

        for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
            entries.add(new PieEntry(entry.getValue().floatValue(), entry.getKey()));
            // Adicionar a cor específica da categoria
            colors.add(CategoryColorManager.getColorForCategory(entry.getKey()));
        }

        // Configurar dataset
        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(colors);
        dataSet.setSliceSpace(2f);
        dataSet.setSelectionShift(5f);

        PieData data = new PieData(dataSet);
        data.setValueTextSize(11f);
        data.setValueTextColor(Color.WHITE);

        pieChart.setData(data);
        pieChart.setDrawEntryLabels(false);
        pieChart.getLegend().setEnabled(false);
        pieChart.invalidate();
    }
}
