package com.example.app_despesas.ui.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.app_despesas.models.Valor;
import com.example.app_despesas.repository.ValorRepository;

import java.util.List;

/*
 * ViewModel responsável pela lógica de negócios da tela HomeFragment.
 */
public class HomeViewModel extends ViewModel {

    private final MutableLiveData<String> mText;
    private final MutableLiveData<List<Valor>> valorList = new MutableLiveData<>();
    private final MutableLiveData<Double> saldoTotal = new MutableLiveData<>();
    private final MutableLiveData<Double> totalReceitas = new MutableLiveData<>();
    private final MutableLiveData<Double> totalDespesas = new MutableLiveData<>();

    private final ValorRepository valorRepository;

    public HomeViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("This is home fragment");
        valorRepository = new ValorRepository();
    }

    public LiveData<String> getText() {
        return mText;
    }

    public LiveData<List<Valor>> getValorList() {
        return valorList;
    }

    public LiveData<Double> getSaldoTotal() {
        return saldoTotal;
    }

    public LiveData<Double> getTotalReceitas() {
        return totalReceitas;
    }

    public LiveData<Double> getTotalDespesas() {
        return totalDespesas;
    }

    public void loadValoresByUser(int userId) {
        valorRepository.getValoresByUser(userId).observeForever(response -> {
            if (response.isSuccess() && response.getData() != null) {
                valorList.setValue(response.getData());
                calcularTotais(response.getData());
            }
        });
    }

    private void calcularTotais(List<Valor> valores) {
        double receitas = 0;
        double despesas = 0;

        for (Valor valor : valores) {
            if ("receita".equalsIgnoreCase(valor.getTipo())) {
                receitas += valor.getValor();
            } else if ("despesa".equalsIgnoreCase(valor.getTipo())) {
                despesas += valor.getValor();
            }
        }

        totalReceitas.setValue(receitas);
        totalDespesas.setValue(despesas);
        saldoTotal.setValue(receitas - despesas);
    }
}