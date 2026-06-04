package com.example.app_despesas.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import android.widget.ImageView;
import android.app.DatePickerDialog;
import java.util.Calendar;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.app_despesas.databinding.FragmentHomeBinding;
import com.example.app_despesas.R;
import com.example.app_despesas.models.Valor;
import com.example.app_despesas.repository.ValorRepository;
import com.example.app_despesas.util.SessionManager;

/*
 * Fragment responsável por exibir o resumo mensal de transações do usuário.
 * Mostra saldo total, receitas e despesas do mês atual, além de todas as transações
 * agrupadas por data em ordem cronológica reversa (mais recentes primeiro).
 */

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private boolean isPanelOpen = false;

    // Lista de valores
    private List<Valor> valorList = new ArrayList<>();
    private List<Transaction> transactionList = new ArrayList<>();
    private TransactionAdapter transactionAdapter;

    // Repository e Session
    private ValorRepository valorRepository;
    private SessionManager sessionManager;

    // Managers
    private TransactionDialogManager dialogManager;
    private ChartManager chartManager;
    private BalanceManager balanceManager;
    private MonthFilterManager monthFilterManager;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        HomeViewModel homeViewModel =
                new ViewModelProvider(this).get(HomeViewModel.class);

        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // Inicializar repositório e session
        valorRepository = new ValorRepository();
        sessionManager = new SessionManager(getContext());

        // Inicializar managers
        dialogManager = new TransactionDialogManager(
                getContext(),
                valorRepository,
                sessionManager.getUserId(),
                this::loadUserData
        );
        chartManager = new ChartManager(binding.pieChart);
        balanceManager = new BalanceManager();
        monthFilterManager = new MonthFilterManager(getContext(), binding.spinnerMes, this::updateUI);

        final TextView textView = binding.headerMenu;
        homeViewModel.getText().observe(getViewLifecycleOwner(), textView::setText);

        // Configurar categorias pré-definidas no Spinner
        setupSpinner();

        // Configurar listeners do painel
        setupFabButton();

        // Carregar dados do usuário e exibir
        loadUserData();

        // Configurar mensagem de boas-vindas
        String userName = sessionManager.getUserNome();
        binding.tvWelcome.setText("Bem vindo, " + userName);

        // Configurar clique no avatar para abrir menu lateral
        binding.avatarButton.setOnClickListener(v -> {
            androidx.drawerlayout.widget.DrawerLayout drawerLayout = getActivity().findViewById(R.id.drawer_layout);
            if (drawerLayout != null) {
                drawerLayout.openDrawer(androidx.core.view.GravityCompat.START);
            }
        });

        // Configurar ScrollView para garantir que funcione corretamente
        setupCategoriesScrollView();

        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Atualizar nome do usuário quando o fragment voltar ao foco
        String userName = sessionManager.getUserNome();
        if (binding != null && binding.tvWelcome != null) {
            binding.tvWelcome.setText("Bem vindo, " + userName);
        }
    }


    // Configurar Spinner com categorias pré-definidas
    private void setupSpinner() {
        if (binding.spinnerCategoria != null) {
            String[] categories = new String[]{
                    "Alimentação", "Transporte", "Saúde", "Educação", "Lazer", "Eletrônicos",
                    "Esportes", "Roupas", "Viagens", "Investimentos", "Casa", "Comida e bebida", "Contas e serviços",
                    "Impostos", "Supermercado", "Taxas", "Receitas","Outros"};
            ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(getContext(), R.layout.spinner_item, categories);
            spinnerAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
            binding.spinnerCategoria.setAdapter(spinnerAdapter);
        }
    }

    private void setupCategoriesScrollView() {
        if (binding.categoriesScrollView != null) {
            // Desabilitar as scrollbars para evitar o bug do Android
            binding.categoriesScrollView.setVerticalScrollBarEnabled(false);
            binding.categoriesScrollView.setHorizontalScrollBarEnabled(false);

            // Permitir que o ScrollView intercepte eventos de toque
            binding.categoriesScrollView.requestDisallowInterceptTouchEvent(false);

            // Garantir que o ScrollView está habilitado
            binding.categoriesScrollView.setEnabled(true);

            // Adicionar listener para interceptar toques no ScrollView
            binding.categoriesScrollView.setOnTouchListener((v, event) -> {
                // Impedir que o pai intercepte os eventos de toque
                v.getParent().requestDisallowInterceptTouchEvent(true);
                return false;
            });
        }
    }


    // Carregar dados do usuário
    private void loadUserData() {
        int userId = sessionManager.getUserId();
        android.util.Log.d("HomeFragment", "Loading data for userId: " + userId);
        if (userId != -1) {
            valorRepository.getValoresByUser(userId).observe(getViewLifecycleOwner(), response -> {
                android.util.Log.d("HomeFragment", "Response received - Success: " + response.isSuccess());
                if (response.isSuccess() && response.getData() != null) {
                    valorList = response.getData();
                    android.util.Log.d("HomeFragment", "Valores carregados: " + valorList.size());
                    for (Valor v : valorList) {
                        android.util.Log.d("HomeFragment", "Valor: " + v.getCategoria() + " - R$ " + v.getValor() + " - Tipo: " + v.getTipo());
                    }
                    updateUI();
                } else {
                    android.util.Log.e("HomeFragment", "Erro ao carregar valores: " + response.getMessage());
                    android.util.Log.e("HomeFragment", "Response data is null: " + (response.getData() == null));
                    Toast.makeText(getContext(), "Erro: " + response.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        } else {
            android.util.Log.e("HomeFragment", "UserId inválido: " + userId);
        }
    }



    private void updateUI() {
        android.util.Log.d("HomeFragment", "updateUI() chamado - valorList size: " + valorList.size());
        List<Valor> filteredList = monthFilterManager.filterByMonth(valorList);
        android.util.Log.d("HomeFragment", "filteredList size: " + filteredList.size());
        updateBalanceDisplay(filteredList);
        updatePieChart(filteredList);
        updateTransactionList(filteredList);
        updateCategoryList(filteredList);
    }

    private void updateBalanceDisplay(List<Valor> list) {
        BalanceManager.BalanceData balanceData = balanceManager.calculateBalance(list);

        binding.tvSaldo.setText("R$ " + balanceData.getSaldo());
        binding.tvRecebimentos.setText("R$ " + balanceData.getTotalReceitas());
        binding.tvDespesas.setText("R$ " + balanceData.getTotalDespesas());
    }

    private void updatePieChart(List<Valor> list) {
        chartManager.updateChart(list);
    }

    private void updateTransactionList(List<Valor> list) {
        if (binding.transactionsContainer == null) return;

        // Limpar container
        binding.transactionsContainer.removeAllViews();

        // Ordenar list por data (mais recentes primeiro)
        List<Valor> sortedList = new ArrayList<>(list);
        sortedList.sort((v1, v2) -> {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                Date date1 = sdf.parse(v1.getData());
                Date date2 = sdf.parse(v2.getData());
                return date2.compareTo(date1); // Ordem decrescente (mais recente primeiro)
            } catch (Exception e) {
                return 0;
            }
        });

        // Agrupar transações por data
        Map<String, List<Transaction>> groupedByDate = new java.util.LinkedHashMap<>();

        for (Valor valor : sortedList) {
            String date = valor.getData();

            String title = valor.getCategoria();
            DecimalFormat df = new DecimalFormat("#,##0.00");
            String valueText = "R$ " + df.format(valor.getValor());

            int dotDrawable = "DESPESA".equals(valor.getTipo())
                    ? R.drawable.circle_orange
                    : R.drawable.circle_green;

            String observacao = valor.getObservacao();
            int idValores = valor.getIdValores();

            Transaction transaction = new Transaction(title, valueText, dotDrawable, valor.getTipo(), date, observacao, idValores);

            if (!groupedByDate.containsKey(date)) {
                groupedByDate.put(date, new ArrayList<>());
            }
            groupedByDate.get(date).add(transaction);
        }

        // Criar um único card para todas as transações
        View mainCard = LayoutInflater.from(getContext()).inflate(R.layout.item_date_group, binding.transactionsContainer, false);
        LinearLayout cardContent = (LinearLayout) mainCard;

        // Remover o RecyclerView padrão do card
        cardContent.removeAllViews();

        // Adicionar header de data e transações para cada grupo
        for (Map.Entry<String, List<Transaction>> entry : groupedByDate.entrySet()) {
            String date = entry.getKey();
            List<Transaction> transactions = entry.getValue();

            // Criar header de data
            TextView dateHeader = new TextView(getContext());
            dateHeader.setText(formatDate(date));
            dateHeader.setTextColor(getResources().getColor(R.color.white, null));
            dateHeader.setTextSize(14);
            LinearLayout.LayoutParams headerParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            headerParams.setMargins(0, 0, 0, (int)(12 * getResources().getDisplayMetrics().density));
            dateHeader.setLayoutParams(headerParams);
            cardContent.addView(dateHeader);

            // Adicionar cada transação diretamente
            for (Transaction transaction : transactions) {
                View transactionView = LayoutInflater.from(getContext()).inflate(R.layout.item_transaction, cardContent, false);

                ImageView ivDot = transactionView.findViewById(R.id.ivDot);
                TextView tvTitle = transactionView.findViewById(R.id.tvTransactionTitle);
                TextView tvValue = transactionView.findViewById(R.id.tvTransactionValue);

                // Usar drawable circle_category e colorir com a cor da categoria
                ivDot.setImageResource(R.drawable.circle_category);
                ivDot.setColorFilter(transaction.categoryColor, android.graphics.PorterDuff.Mode.SRC_IN);

                tvTitle.setText(transaction.title);
                tvValue.setText(transaction.value);

                // Aplicar cor baseada no tipo
                int color = "RECEITA".equals(transaction.tipo)
                        ? getResources().getColor(R.color.recebimentos_green, null)
                        : getResources().getColor(R.color.despesas_red, null);
                tvValue.setTextColor(color);

                // Adicionar listener de clique
                transactionView.setOnClickListener(v -> showTransactionDetails(transaction));

                cardContent.addView(transactionView);
            }
        }

        // Adicionar o card único ao container
        binding.transactionsContainer.addView(mainCard);

        android.util.Log.d("HomeFragment", "Total de grupos de data: " + groupedByDate.size());
    }

    private void showTransactionDetails(Transaction transaction) {
        dialogManager.showTransactionDetails(transaction);
    }



    private String formatDate(String dateStr) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("EEEE, dd 'de' MMMM 'de' yyyy", new Locale("pt", "BR"));
            Date date = inputFormat.parse(dateStr);
            return outputFormat.format(date);
        } catch (Exception e) {
            return dateStr;
        }
    }

    private String formatDateShort(String dateStr) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date date = inputFormat.parse(dateStr);
            return outputFormat.format(date);
        } catch (Exception e) {
            return dateStr;
        }
    }

    private void updateCategoryList(List<Valor> list) {
        // Limpar o container de categorias
        if (binding.categoriesContainer == null) return;
        binding.categoriesContainer.removeAllViews();

        // Agrupar despesas por categoria
        Map<String, Double> categoryTotals = new HashMap<>();

        for (Valor valor : list) {
            if ("DESPESA".equals(valor.getTipo())) {
                String categoria = valor.getCategoria();
                categoryTotals.put(categoria,
                        categoryTotals.getOrDefault(categoria, 0.0) + valor.getValor());
            }
        }

        // Criar lista de categorias com dados e ordenar por valor (maior primeiro)
        List<CategoryData> categoryList = new ArrayList<>();
        DecimalFormat df = new DecimalFormat("#,##0.00");

        for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
            String categoryName = entry.getKey();
            String categoryValue = "R$ " + df.format(entry.getValue());
            // Usar a cor específica da categoria
            int dotColor = CategoryColorManager.getColorForCategory(categoryName);

            categoryList.add(new CategoryData(categoryName, categoryValue, dotColor, entry.getValue()));
        }

        // Ordenar por valor (maior primeiro)
        categoryList.sort((c1, c2) -> Double.compare(c2.getRawValue(), c1.getRawValue()));

        // Adicionar todas as categorias dinamicamente no container
        for (CategoryData category : categoryList) {
            View categoryView = LayoutInflater.from(getContext()).inflate(R.layout.item_category, binding.categoriesContainer, false);

            ImageView dot = categoryView.findViewById(R.id.dot);
            TextView tvCategoryName = categoryView.findViewById(R.id.tvCategoryName);
            TextView tvCategoryValue = categoryView.findViewById(R.id.tvCategoryValue);

            // Configurar os dados
            tvCategoryName.setText(category.getName());
            tvCategoryValue.setText(category.getValue());
            dot.setColorFilter(category.getColor(), android.graphics.PorterDuff.Mode.SRC_IN);

            // Adicionar ao container
            binding.categoriesContainer.addView(categoryView);

            // Adicionar espaçamento entre itens (exceto no último)
            if (categoryList.indexOf(category) < categoryList.size() - 1) {
                View spacer = new View(getContext());
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        (int) (8 * getResources().getDisplayMetrics().density)
                );
                spacer.setLayoutParams(params);
                binding.categoriesContainer.addView(spacer);
            }
        }
    }

    private void setupFabButton() {
        binding.fabButton.setOnClickListener(v -> togglePanel());
        binding.btnVoltar.setOnClickListener(v -> closePanel());
        binding.btnAdicionar.setOnClickListener(v -> adicionarValor());
        binding.overlayView.setOnClickListener(v -> closePanel());

        // Configurar formatação do campo de valor
        setupValorField();

        // Configurar DatePicker para o campo de data
        binding.etData.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    getContext(),
                    R.style.CustomDatePickerDialog,
                    (view, year, month, dayOfMonth) -> {
                        String selectedDate = String.format(Locale.getDefault(), "%02d/%02d/%d", dayOfMonth, month + 1, year);
                        binding.etData.setText(selectedDate);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );
            datePickerDialog.show();
        });
    }

    private void setupValorField() {
        // Substituir ponto por vírgula automaticamente
        binding.etValor.addTextChangedListener(new android.text.TextWatcher() {
            private boolean isUpdating = false;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isUpdating) return;

                String str = s.toString();

                // Substituir ponto por vírgula
                if (str.contains(".")) {
                    isUpdating = true;
                    str = str.replace(".", ",");
                    binding.etValor.setText(str);
                    binding.etValor.setSelection(str.length());
                    isUpdating = false;
                }
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void adicionarValor() {
        // Validar campos
        String valorStr = binding.etValor.getText().toString().trim();
        String categoria = binding.spinnerCategoria.getSelectedItem().toString();
        String data = binding.etData.getText().toString().trim();
        String observacao = binding.etObservacao.getText().toString().trim();

        if (valorStr.isEmpty()) {
            Toast.makeText(getContext(), "Digite um valor", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validar e converter data para formato yyyy-MM-dd
        if (data.isEmpty()) {
            // Se não informar data, usar a data de hoje
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            data = sdf.format(new Date());
        } else {
            // Converter data de dd/MM/yyyy para yyyy-MM-dd ou manter se já estiver correta
            try {
                if (data.contains("/")) {
                    String[] partes = data.split("/");
                    if (partes.length == 3) {
                        // Assumindo formato dd/MM/yyyy
                        data = partes[2] + "-" + partes[1] + "-" + partes[0];
                    }
                }
            } catch (Exception e) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                data = sdf.format(new Date());
            }
        }

        // Determinar tipo (receita ou despesa)
        String tipo = binding.rbReceita.isChecked() ? "RECEITA" : "DESPESA";

        // Converter valor para double
        double valor;
        try {
            // Substituir vírgula por ponto para conversão
            String valorParseado = valorStr.replace(",", ".");
            valor = Double.parseDouble(valorParseado);
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Valor inválido", Toast.LENGTH_SHORT).show();
            return;
        }

        // Criar objeto Valor
        int userId = sessionManager.getUserId();
        if (userId == -1) {
            Toast.makeText(getContext(), "Usuário não identificado", Toast.LENGTH_SHORT).show();
            return;
        }

        Valor novoValor = new Valor(userId, valor, categoria, tipo, data, observacao);

        // Enviar para API
        valorRepository.createValor(novoValor).observe(getViewLifecycleOwner(), response -> {
            if (response.isSuccess()) {
                Toast.makeText(getContext(), "Valor adicionado com sucesso!", Toast.LENGTH_SHORT).show();

                // Limpar campos
                limparCampos();

                // Fechar painel
                closePanel();

                // Recarregar todos os valores da API para atualizar a interface
                loadUserData();
            } else {
                String errorMsg = response.getMessage() != null ? response.getMessage() : "Erro desconhecido";
                Toast.makeText(getContext(), "Erro: " + errorMsg, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void limparCampos() {
        binding.etValor.setText("");
        binding.etData.setText("");
        binding.etObservacao.setText("");
        binding.rbDespesa.setChecked(true);
        binding.spinnerCategoria.setSelection(0);
    }

    private void togglePanel() {
        if (isPanelOpen) {
            closePanel();
        } else {
            openPanel();
        }
    }

    private void openPanel() {
        if (isPanelOpen) return;

        isPanelOpen = true;
        binding.panelContainer.setVisibility(View.VISIBLE);
        binding.panelAddTransaction.setVisibility(View.VISIBLE);
        binding.overlayView.setVisibility(View.VISIBLE);

        // Animar o painel para cima
        binding.panelAddTransaction.startAnimation(
                AnimationUtils.loadAnimation(getContext(), R.anim.slide_up)
        );

        // Animar o overlay (fade in)
        binding.overlayView.startAnimation(
                AnimationUtils.loadAnimation(getContext(), R.anim.fade_in)
        );
    }

    private void closePanel() {
        if (!isPanelOpen) return;

        isPanelOpen = false;

        // Animar o painel para baixo
        binding.panelAddTransaction.startAnimation(
                AnimationUtils.loadAnimation(getContext(), R.anim.slide_down)
        );

        // Animar o overlay (fade out)
        binding.overlayView.startAnimation(
                AnimationUtils.loadAnimation(getContext(), R.anim.fade_out)
        );

        // Após a animação, esconder
        binding.panelAddTransaction.postDelayed(() -> {
            binding.panelContainer.setVisibility(View.GONE);
            binding.panelAddTransaction.setVisibility(View.GONE);
            binding.overlayView.setVisibility(View.GONE);
        }, 500);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}