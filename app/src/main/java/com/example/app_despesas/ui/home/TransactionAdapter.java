package com.example.app_despesas.ui.home;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_despesas.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Adapter do RecyclerView responsável por exibir a lista de transações (receitas e despesas).
 * Mostra para cada transação: indicador colorido, título/categoria e valor.
 * Permite visualizar detalhes completos ao clicar em uma transação.
 */
public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    /** Lista de transações a serem exibidas */
    private final List<Transaction> items;

    /**
     * Construtor do adapter.
     *
     * @param items Lista de transações com seus dados completos
     */
    public TransactionAdapter(List<Transaction> items) {
        this.items = items;
    }

    /**
     * Cria uma nova ViewHolder inflando o layout do item de transação.
     *
     * @param parent ViewGroup pai onde o item será inserido
     * @param viewType Tipo da view (não utilizado neste adapter)
     * @return Nova instância de ViewHolder com a view inflada
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    /**
     * Vincula os dados de uma transação à ViewHolder na posição especificada.
     * Define título, valor, indicador visual e cor baseada no tipo (receita/despesa).
     * Configura listener para exibir detalhes ao clicar.
     *
     * @param holder ViewHolder a ser preenchida com dados
     * @param position Posição do item na lista
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction t = items.get(position);
        android.util.Log.d("TransactionAdapter", "onBindViewHolder position " + position + ": " + t.title + " - " + t.value);
        holder.title.setText(t.title);
        holder.value.setText(t.value);
        if (t.dotDrawableRes != 0) {
            holder.dot.setImageResource(t.dotDrawableRes);
        }

        // Aplicar cor ao valor: verde para receitas, vermelho para despesas
        if ("RECEITA".equals(t.tipo)) {
            holder.value.setTextColor(holder.itemView.getContext().getColor(com.example.app_despesas.R.color.recebimentos_green));
        } else {
            holder.value.setTextColor(holder.itemView.getContext().getColor(com.example.app_despesas.R.color.despesas_red));
        }

        // Configurar clique no item para exibir diálogo com detalhes completos
        holder.itemView.setOnClickListener(v -> showTransactionDetails(v, t));
    }

    /**
     * Exibe um diálogo com os detalhes completos de uma transação.
     * Mostra categoria, valor, tipo, data e descrição.
     *
     * @param view View de contexto para criar o diálogo
     * @param transaction Transação cujos detalhes serão exibidos
     */
    private void showTransactionDetails(View view, Transaction transaction) {
        String tipoText = "RECEITA".equals(transaction.tipo) ? "Receita" : "Despesa";
        String dataFormatada = formatDate(transaction.data);
        String observacaoText = (transaction.observacao != null && !transaction.observacao.isEmpty())
                ? transaction.observacao
                : "Sem descrição";

        // Montar mensagem com todos os detalhes da transação
        String mensagem = "Categoria: " + transaction.title + "\n" +
                "Valor: " + transaction.value + "\n" +
                "Tipo: " + tipoText + "\n" +
                "Data: " + dataFormatada + "\n" +
                "Descrição: " + observacaoText;

        // Criar e configurar diálogo customizado
        AlertDialog.Builder builder = new AlertDialog.Builder(view.getContext(), R.style.CustomAlertDialog);
        View dialogView = LayoutInflater.from(view.getContext()).inflate(R.layout.dialog_transaction_details, null);

        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        TextView tvMessage = dialogView.findViewById(R.id.tvDialogMessage);
        android.widget.Button btnOk = dialogView.findViewById(R.id.btnDialogOk);

        tvTitle.setText("Detalhes");
        tvMessage.setText(mensagem);

        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        btnOk.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    /**
     * Formata uma data do formato ISO (yyyy-MM-dd) para o formato brasileiro (dd/MM/yyyy).
     *
     * @param dateStr Data no formato yyyy-MM-dd
     * @return Data formatada em dd/MM/yyyy ou string original em caso de erro
     */
    private String formatDate(String dateStr) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date date = inputFormat.parse(dateStr);
            return outputFormat.format(date);
        } catch (Exception e) {
            return dateStr;
        }
    }

    /**
     * Retorna o número total de transações na lista.
     *
     * @return Número de itens a serem exibidos
     */
    @Override
    public int getItemCount() {
        android.util.Log.d("TransactionAdapter", "getItemCount: " + items.size());
        return items.size();
    }

    /**
     * ViewHolder que mantém as referências dos componentes visuais de cada item de transação.
     * Armazena o indicador colorido, título/categoria e valor da transação.
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        /** Indicador visual colorido da transação */
        ImageView dot;

        /** TextView para exibir o título/categoria da transação */
        TextView title;

        /** TextView para exibir o valor da transação */
        TextView value;

        /**
         * Construtor que inicializa as referências dos componentes visuais.
         *
         * @param itemView View raiz do item de transação
         */
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            dot = itemView.findViewById(R.id.ivDot);
            title = itemView.findViewById(R.id.tvTransactionTitle);
            value = itemView.findViewById(R.id.tvTransactionValue);
        }
    }
}
