package com.example.app_despesas.ui.home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_despesas.R;

import java.util.List;

/**
 * Adapter do RecyclerView responsável por exibir a lista de categorias de gastos.
 * Mostra para cada categoria: nome, valor total e indicador colorido.
 * Limita a exibição às 3 principais categorias por questões de espaço visual.
 */
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    /** Lista de dados das categorias a serem exibidas */
    private final List<CategoryData> categories;

    /**
     * Construtor do adapter.
     *
     * @param categories Lista de categorias com seus dados (nome, valor, cor)
     */
    public CategoryAdapter(List<CategoryData> categories) {
        this.categories = categories;
    }

    /**
     * Cria uma nova ViewHolder inflando o layout do item de categoria.
     *
     * @param parent ViewGroup pai onde o item será inserido
     * @param viewType Tipo da view (não utilizado neste adapter)
     * @return Nova instância de ViewHolder com a view inflada
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new ViewHolder(view);
    }

    /**
     * Vincula os dados de uma categoria à ViewHolder na posição especificada.
     * Define o nome, valor formatado e cor do indicador visual da categoria.
     *
     * @param holder ViewHolder a ser preenchida com dados
     * @param position Posição do item na lista
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategoryData category = categories.get(position);
        holder.categoryName.setText(category.getName());
        holder.categoryValue.setText(category.getValue());
        // Aplicar cor específica da categoria ao indicador visual
        holder.dot.setColorFilter(category.getColor(), android.graphics.PorterDuff.Mode.SRC_IN);
    }

    /**
     * Retorna o número de itens a serem exibidos.
     * Limita a exibição a no máximo 3 categorias para manter o layout compacto.
     *
     * @return Número de categorias a exibir (máximo 3)
     */
    @Override
    public int getItemCount() {
        return Math.min(categories.size(), 3); // Mostrar apenas 3 primeiras categorias
    }

    /**
     * ViewHolder que mantém as referências dos componentes visuais de cada item de categoria.
     * Armazena o indicador colorido, nome e valor da categoria.
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        /** Indicador visual colorido da categoria */
        ImageView dot;

        /** TextView para exibir o nome da categoria */
        TextView categoryName;

        /** TextView para exibir o valor total da categoria */
        TextView categoryValue;

        /**
         * Construtor que inicializa as referências dos componentes visuais.
         *
         * @param itemView View raiz do item de categoria
         */
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            dot = itemView.findViewById(R.id.dot);
            categoryName = itemView.findViewById(R.id.tvCategoryName);
            categoryValue = itemView.findViewById(R.id.tvCategoryValue);
        }
    }
}
