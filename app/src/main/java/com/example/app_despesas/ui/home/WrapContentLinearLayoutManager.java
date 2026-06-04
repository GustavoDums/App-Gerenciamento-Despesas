package com.example.app_despesas.ui.home;

import android.content.Context;
import androidx.recyclerview.widget.LinearLayoutManager;

/**
 * LinearLayoutManager customizado que desabilita scroll próprio
 * para funcionar dentro de um ScrollView.
 */
public class WrapContentLinearLayoutManager extends LinearLayoutManager {

    public WrapContentLinearLayoutManager(Context context) {
        super(context);
    }

    @Override
    public boolean canScrollVertically() {
        // Desabilitar scroll vertical pois está dentro de um ScrollView
        return false;
    }
}
