package com.example.app_despesas.ui.home;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.app_despesas.R;
import com.example.app_despesas.models.Valor;
import com.example.app_despesas.repository.ValorRepository;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * Gerenciador responsável por criar e controlar diálogos relacionados a transações.
 * Oferece funcionalidades para visualizar detalhes, editar e excluir transações.
 * Centraliza a lógica de diálogos para reutilização em diferentes fragments.
 */
public class TransactionDialogManager {

    /** Contexto da aplicação para criar diálogos */
    private final Context context;

    /** Repositório para operações de CRUD de transações */
    private final ValorRepository valorRepository;

    /** ID do usuário logado */
    private final int userId;

    /** Listener para notificar mudanças nas transações */
    private final OnTransactionChangedListener listener;

    /**
     * Interface de callback para notificar quando uma transação é alterada ou excluída.
     * Permite que fragments atualizem suas listas após operações.
     */
    public interface OnTransactionChangedListener {
        /**
         * Chamado quando uma transação é modificada (editada ou deletada).
         */
        void onTransactionChanged();
    }

    /**
     * Construtor do gerenciador de diálogos.
     *
     * @param context Contexto da aplicação
     * @param valorRepository Repositório para operações de transações
     * @param userId ID do usuário logado
     * @param listener Callback para notificar mudanças
     */
    public TransactionDialogManager(Context context, ValorRepository valorRepository,
                                    int userId, OnTransactionChangedListener listener) {
        this.context = context;
        this.valorRepository = valorRepository;
        this.userId = userId;
        this.listener = listener;
    }

    /**
     * Exibe um diálogo com os detalhes completos de uma transação.
     * Oferece opções para editar ou excluir a transação.
     *
     * @param transaction Transação cujos detalhes serão exibidos
     */
    public void showTransactionDetails(Transaction transaction) {
        String tipoText = "RECEITA".equals(transaction.tipo) ? "Receita" : "Despesa";
        String observacaoText = (transaction.observacao != null && !transaction.observacao.isEmpty())
                ? transaction.observacao
                : "Sem descrição";

        AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.CustomAlertDialog);
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_transaction_details, null);
        builder.setView(dialogView);

        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        TextView tvMessage = dialogView.findViewById(R.id.tvDialogMessage);
        Button btnOk = dialogView.findViewById(R.id.btnDialogOk);
        Button btnEdit = dialogView.findViewById(R.id.btnDialogEdit);
        Button btnDelete = dialogView.findViewById(R.id.btnDialogDelete);

        tvTitle.setText("Detalhes");
        tvMessage.setText("Categoria: " + transaction.title + "\n" +
                "Valor: " + transaction.value + "\n" +
                "Tipo: " + tipoText + "\n" +
                "Data: " + transaction.data + "\n" +
                "Descrição: " + observacaoText);

        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        // Botão para fechar o diálogo
        btnOk.setOnClickListener(v -> dialog.dismiss());

        // Botão para editar a transação
        btnEdit.setOnClickListener(v -> {
            dialog.dismiss();
            showEditTransactionDialog(transaction);
        });

        // Botão para excluir a transação
        btnDelete.setOnClickListener(v -> {
            dialog.dismiss();
            showDeleteConfirmation(transaction);
        });

        dialog.show();
    }

    /**
     * Exibe um diálogo para editar uma transação existente.
     * Permite modificar valor, categoria, tipo, data e observação.
     * As categorias disponíveis mudam dinamicamente baseadas no tipo selecionado.
     *
     * @param transaction Transação a ser editada
     */
    public void showEditTransactionDialog(Transaction transaction) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.CustomAlertDialog);
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_edit_transaction, null);

        EditText etEditValor = dialogView.findViewById(R.id.etEditValor);
        Spinner spinnerEditCategoria = dialogView.findViewById(R.id.spinnerEditCategoria);
        RadioGroup rgEditTipo = dialogView.findViewById(R.id.rgEditTipoTransacao);
        RadioButton rbEditReceita = dialogView.findViewById(R.id.rbEditReceita);
        RadioButton rbEditDespesa = dialogView.findViewById(R.id.rbEditDespesa);
        EditText etEditData = dialogView.findViewById(R.id.etEditData);
        EditText etEditObservacao = dialogView.findViewById(R.id.etEditObservacao);
        Button btnSalvar = dialogView.findViewById(R.id.btnEditSalvar);
        Button btnCancelar = dialogView.findViewById(R.id.btnEditCancelar);

        // Configurar spinner de categorias
        String[] categories = new String[]{
                "Alimentação", "Transporte", "Saúde", "Educação", "Lazer", "Eletrônicos",
                "Esportes", "Roupas", "Viagens", "Investimentos", "Casa", "Comida e bebida", "Contas e serviços",
                "Impostos", "Supermercado", "Taxas", "Receitas", "Outros"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(context, R.layout.spinner_item, categories);
        spinnerAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinnerEditCategoria.setAdapter(spinnerAdapter);

        // Preencher campo valor com dados atuais (converter de formato exibição para edição)
        String valorStr = transaction.value.replace("R$ ", "").replace(".", "#").replace(",", ".").replace("#", ",");
        etEditValor.setText(valorStr);

        // Adicionar TextWatcher para prevenir múltiplos pontos decimais
        etEditValor.addTextChangedListener(new TextWatcher() {
            private boolean isUpdating = false;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (isUpdating) return;

                isUpdating = true;
                String text = s.toString().replace(".", "");
                s.replace(0, s.length(), text);
                isUpdating = false;
            }
        });

        // Selecionar categoria atual no spinner
        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equals(transaction.title)) {
                spinnerEditCategoria.setSelection(i);
                break;
            }
        }

        // Marcar o tipo atual (receita ou despesa)
        if ("RECEITA".equals(transaction.tipo)) {
            rbEditReceita.setChecked(true);
        } else {
            rbEditDespesa.setChecked(true);
        }

        // Data
        etEditData.setText(transaction.data);

        // Observação
        if (transaction.observacao != null && !transaction.observacao.isEmpty()) {
            etEditObservacao.setText(transaction.observacao);
        }

        // Configurar seletor de data
        Calendar calendar = Calendar.getInstance();
        etEditData.setOnClickListener(v -> {
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    context,
                    R.style.CustomDatePickerDialog,
                    (view, year, month, dayOfMonth) -> {
                        calendar.set(year, month, dayOfMonth);
                        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                        etEditData.setText(sdf.format(calendar.getTime()));
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );
            datePickerDialog.show();
        });

        // Atualizar lista de categorias dinamicamente ao mudar entre receita/despesa
        rgEditTipo.setOnCheckedChangeListener((group, checkedId) -> {
            ArrayAdapter<String> newAdapter;
            String[] newCategories;
            if (checkedId == R.id.rbEditDespesa) {
                newCategories = new String[]{
                        "Alimentação", "Transporte", "Saúde", "Educação", "Lazer", "Eletrônicos",
                        "Esportes", "Roupas", "Viagens", "Casa", "Comida e bebida", "Contas e serviços",
                        "Impostos", "Supermercado", "Taxas", "Receitas", "Outros"};
            } else {
                newCategories = new String[]{
                        "Salário", "Freelance", "Investimentos", "Vendas", "Prêmios",
                        "Receitas", "Outros"};
            }
            newAdapter = new ArrayAdapter<>(context, R.layout.spinner_item, newCategories);
            newAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
            spinnerEditCategoria.setAdapter(newAdapter);
        });

        builder.setView(dialogView);
        AlertDialog editDialog = builder.create();

        btnCancelar.setOnClickListener(v -> editDialog.dismiss());

        btnSalvar.setOnClickListener(v -> {
            String novoValorStr = etEditValor.getText().toString().trim();
            String novaCategoria = spinnerEditCategoria.getSelectedItem().toString();
            String novaData = etEditData.getText().toString().trim();
            String novaObservacao = etEditObservacao.getText().toString().trim();
            String novoTipo = rbEditReceita.isChecked() ? "RECEITA" : "DESPESA";

            // Validar campo valor
            if (novoValorStr.isEmpty()) {
                Toast.makeText(context, "Digite um valor", Toast.LENGTH_SHORT).show();
                return;
            }

            // Converter formato de data de dd/MM/yyyy (exibição) para yyyy-MM-dd (API)
            String dataFormatadaParaAPI = transaction.data;
            try {
                if (novaData.contains("/")) {
                    String[] partes = novaData.split("/");
                    if (partes.length == 3) {
                        dataFormatadaParaAPI = partes[2] + "-" + partes[1] + "-" + partes[0];
                    }
                }
            } catch (Exception e) {
                dataFormatadaParaAPI = transaction.data;
            }

            // Converter valor para double (remover separador de milhar e converter vírgula para ponto)
            double novoValor;
            try {
                String valorLimpo = novoValorStr.replace(".", "").replace(",", ".");
                novoValor = Double.parseDouble(valorLimpo);
            } catch (NumberFormatException e) {
                Toast.makeText(context, "Valor inválido", Toast.LENGTH_SHORT).show();
                return;
            }

            // Criar objeto Valor com os dados atualizados
            Valor valorAtualizado = new Valor(userId, novoValor, novaCategoria, novoTipo, dataFormatadaParaAPI, novaObservacao);

            // Enviar atualização para o backend
            valorRepository.updateValor(transaction.idValores, valorAtualizado).observeForever(response -> {
                if (response.isSuccess()) {
                    Toast.makeText(context, "Transação atualizada com sucesso", Toast.LENGTH_SHORT).show();
                    editDialog.dismiss();
                    listener.onTransactionChanged();
                } else {
                    Toast.makeText(context, "Erro ao atualizar: " + response.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        editDialog.show();
    }

    /**
     * Exibe um diálogo de confirmação para excluir uma transação.
     * Mostra os dados da transação que será deletada e solicita confirmação.
     *
     * @param transaction Transação a ser excluída
     */
    public void showDeleteConfirmation(Transaction transaction) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.CustomAlertDialog);
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_transaction_details, null);

        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        TextView tvMessage = dialogView.findViewById(R.id.tvDialogMessage);
        Button btnOk = dialogView.findViewById(R.id.btnDialogOk);
        Button btnDelete = dialogView.findViewById(R.id.btnDialogDelete);

        tvTitle.setText("Confirmar Exclusão");
        tvMessage.setText("Tem certeza que deseja deletar esta transação?\n\nCategoria: " + transaction.title + "\nValor: " + transaction.value);

        btnDelete.setText("Sim, Deletar");
        btnOk.setText("Cancelar");

        builder.setView(dialogView);
        AlertDialog confirmDialog = builder.create();

        // Botão para cancelar a exclusão
        btnOk.setOnClickListener(v -> confirmDialog.dismiss());

        // Botão para confirmar e executar a exclusão
        btnDelete.setOnClickListener(v -> {
            confirmDialog.dismiss();
            deleteTransaction(transaction.idValores);
        });

        confirmDialog.show();
    }

    /**
     * Executa a exclusão de uma transação no backend.
     * Exibe mensagem de sucesso ou erro e notifica o listener para atualizar a interface.
     *
     * @param idValores ID da transação a ser excluída
     */
    private void deleteTransaction(int idValores) {
        // Enviar requisição de exclusão para o backend
        valorRepository.deleteValor(idValores).observeForever(response -> {
            if (response != null && response.isSuccess()) {
                Toast.makeText(context, "Transação excluída com sucesso!", Toast.LENGTH_SHORT).show();
                // Notificar listener para atualizar listas
                listener.onTransactionChanged();
            } else {
                // Exibir mensagem de erro
                String errorMsg = (response != null && response.getMessage() != null)
                        ? response.getMessage()
                        : "Erro ao excluir transação";
                Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
