package com.example.app_despesas.ui.home;

import android.content.Context;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import com.example.app_despesas.R;
import com.example.app_despesas.models.Valor;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;


/*
 * Classe que gerencia a filtragem de valores por mês.
 * Por enquanto mostra apenas os mesês do ano atual.
 * Pois a lista com os meses ficava muito grande, deixamos assim para simplicar por enquanto
 * é possivil adicionar mais meses no futuro.
 */
public class MonthFilterManager {

    private final Context context;
    private final Spinner spinnerMes;
    private int selectedMonth;
    private int selectedYear;
    private final List<String> monthValues;
    private OnMonthChangedListener listener;

    public interface OnMonthChangedListener {
        void onMonthChanged();
    }

    public MonthFilterManager(Context context, Spinner spinnerMes, OnMonthChangedListener listener) {
        this.context = context;
        this.spinnerMes = spinnerMes;
        this.listener = listener;
        this.monthValues = new ArrayList<>();

        // Inicializar com mês atual
        Calendar calendar = Calendar.getInstance();
        this.selectedMonth = calendar.get(Calendar.MONTH);
        this.selectedYear = calendar.get(Calendar.YEAR);

        setupSpinner();
    }

    private void setupSpinner() {
        // Criar lista apenas com os últimos 12 meses
        List<String> monthOptions = new ArrayList<>();

        Calendar cal = Calendar.getInstance();
        SimpleDateFormat monthFormat = new SimpleDateFormat("MMM/yyyy", new Locale("pt", "BR"));

        // Adicionar últimos 11 meses + mês atual = 12 meses
        cal.add(Calendar.MONTH, -11);
        for (int i = 0; i < 12; i++) {
            monthOptions.add(monthFormat.format(cal.getTime()));
            monthValues.add(cal.get(Calendar.MONTH) + "|" + cal.get(Calendar.YEAR));
            cal.add(Calendar.MONTH, 1);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(context, R.layout.spinner_item, monthOptions);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinnerMes.setAdapter(adapter);

        // Selecionar mês atual (última posição = 11)
        spinnerMes.setSelection(11);

        // Listener para mudança de mês
        spinnerMes.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                String[] parts = monthValues.get(position).split("\\|");
                selectedMonth = Integer.parseInt(parts[0]);
                selectedYear = Integer.parseInt(parts[1]);

                if (listener != null) {
                    listener.onMonthChanged();
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    public List<Valor> filterByMonth(List<Valor> list) {
        List<Valor> filtered = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        android.util.Log.d("MonthFilterManager", "Filtrando valores - Selected Month: " + selectedMonth + ", Selected Year: " + selectedYear);
        android.util.Log.d("MonthFilterManager", "Total de valores para filtrar: " + list.size());

        for (Valor valor : list) {
            try {
                Date date = sdf.parse(valor.getData());
                Calendar cal = Calendar.getInstance();
                cal.setTime(date);

                int valorMonth = cal.get(Calendar.MONTH);
                int valorYear = cal.get(Calendar.YEAR);

                android.util.Log.d("MonthFilterManager", "Valor data: " + valor.getData() + " - Month: " + valorMonth + ", Year: " + valorYear);

                if (valorMonth == selectedMonth && valorYear == selectedYear) {
                    filtered.add(valor);
                    android.util.Log.d("MonthFilterManager", "Valor incluído no filtro");
                } else {
                    android.util.Log.d("MonthFilterManager", "Valor excluído do filtro");
                }
            } catch (Exception e) {
                android.util.Log.e("MonthFilterManager", "Erro ao filtrar data: " + e.getMessage());
            }
        }

        android.util.Log.d("MonthFilterManager", "Total de valores filtrados: " + filtered.size());
        return filtered;
    }

    public int getSelectedMonth() {
        return selectedMonth;
    }

    public int getSelectedYear() {
        return selectedYear;
    }
}
