package com.example.app_despesas.ui.revenues;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.app_despesas.R;
import com.example.app_despesas.databinding.FragmentSlideshowBinding;
import com.example.app_despesas.models.Valor;
import com.example.app_despesas.repository.ValorRepository;
import com.example.app_despesas.ui.home.Transaction;
import com.example.app_despesas.ui.home.TransactionDialogManager;
import com.example.app_despesas.util.SessionManager;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Fragment responsável por exibir a lista completa de receitas do usuário.
 * Mostra todas as receitas agrupadas por data em ordem cronológica reversa (mais recentes primeiro).
 * Permite visualizar detalhes e editar/excluir receitas através de diálogos.
 */
public class SlideshowFragment extends Fragment {

    /** Binding para acessar os componentes visuais do layout */
    private FragmentSlideshowBinding binding;

    /** Repositório para operações de valores no backend */
    private ValorRepository valorRepository;

    /** Gerenciador de sessão para obter dados do usuário logado */
    private SessionManager sessionManager;

    /** Gerenciador de diálogos para exibir/editar transações */
    private TransactionDialogManager dialogManager;

    /**
     * Cria e inicializa a view do fragment.
     * Configura os repositórios, gerenciadores e carrega as receitas do usuário.
     *
     * @param inflater Inflater para criar a view a partir do XML
     * @param container Container pai onde a view será inserida
     * @param savedInstanceState Estado salvo anteriormente (se houver)
     * @return View raiz do fragment
     */
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentSlideshowBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // Inicializar repositórios e gerenciadores
        valorRepository = new ValorRepository();
        sessionManager = new SessionManager(getContext());

        // Configurar gerenciador de diálogos com callback para recarregar receitas após edições
        dialogManager = new TransactionDialogManager(
                getContext(),
                valorRepository,
                sessionManager.getUserId(),
                this::loadReceitas
        );

        // Carregar receitas iniciais
        loadReceitas();

        // Configurar clique no avatar para abrir o menu de navegação lateral
        binding.avatarButtonSlideshow.setOnClickListener(v -> {
            androidx.drawerlayout.widget.DrawerLayout drawerLayout = getActivity().findViewById(R.id.drawer_layout);
            if (drawerLayout != null) {
                drawerLayout.openDrawer(androidx.core.view.GravityCompat.START);
            }
        });

        return root;
    }

    /**
     * Carrega todas as receitas do usuário logado a partir do repositório.
     * Observa mudanças nos dados e atualiza a interface automaticamente.
     */
    private void loadReceitas() {
        int userId = sessionManager.getUserId();

        // Observar dados do repositório e atualizar UI quando houver mudanças
        valorRepository.getValoresByUser(userId).observe(getViewLifecycleOwner(), apiResponse -> {
            if (apiResponse != null && apiResponse.isSuccess() && apiResponse.getData() != null) {
                updateReceitasList(apiResponse.getData());
            }
        });
    }

    /**
     * Atualiza a lista visual de receitas na interface.
     * Filtra apenas receitas (ignorando despesas), calcula o total,
     * ordena por data e agrupa transações por dia.
     *
     * @param valorList Lista completa de valores (receitas e despesas) do usuário
     */
    private void updateReceitasList(List<Valor> valorList) {
        if (binding.receitasContainer == null) return;

        // Limpar container para reconstruir a lista
        binding.receitasContainer.removeAllViews();

        // Filtrar apenas receitas e calcular total
        List<Valor> receitasList = new ArrayList<>();
        double totalReceitas = 0;
        for (Valor valor : valorList) {
            if ("RECEITA".equals(valor.getTipo())) {
                receitasList.add(valor);
                totalReceitas += valor.getValor();
            }
        }

        // Exibir total de receitas formatado
        DecimalFormat dfTotal = new DecimalFormat("#,##0.00");
        binding.tvTotalReceitas.setText("R$ " + dfTotal.format(totalReceitas));

        // Ordenar receitas por data em ordem decrescente (mais recentes no topo)
        receitasList.sort((v1, v2) -> {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                Date date1 = sdf.parse(v1.getData());
                Date date2 = sdf.parse(v2.getData());
                return date2.compareTo(date1);
            } catch (Exception e) {
                return 0;
            }
        });

        // Agrupar transações por data usando LinkedHashMap para preservar ordem de inserção
        Map<String, List<Transaction>> groupedByDate = new LinkedHashMap<>();

        // Converter cada Valor em Transaction e agrupar por data
        for (Valor valor : receitasList) {
            String date = valor.getData();
            String title = valor.getCategoria();
            DecimalFormat df = new DecimalFormat("#,##0.00");
            String valueText = "R$ " + df.format(valor.getValor());
            int dotDrawable = R.drawable.circle_green;
            String observacao = valor.getObservacao();
            int idValores = valor.getIdValores();

            Transaction transaction = new Transaction(title, valueText, dotDrawable, valor.getTipo(), date, observacao, idValores);

            if (!groupedByDate.containsKey(date)) {
                groupedByDate.put(date, new ArrayList<>());
            }
            groupedByDate.get(date).add(transaction);
        }

        // Criar um único card que conterá todas as receitas organizadas por data
        View mainCard = LayoutInflater.from(getContext()).inflate(R.layout.item_date_group, binding.receitasContainer, false);
        LinearLayout cardContent = (LinearLayout) mainCard;
        cardContent.removeAllViews();

        // Iterar sobre cada data e suas transações para construir a interface
        for (Map.Entry<String, List<Transaction>> entry : groupedByDate.entrySet()) {
            String date = entry.getKey();
            List<Transaction> transactions = entry.getValue();

            // Header de data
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

            // Adicionar cada transação do dia
            for (Transaction transaction : transactions) {
                View transactionView = LayoutInflater.from(getContext()).inflate(R.layout.item_transaction, cardContent, false);

                // Obter referências dos componentes visuais
                ImageView ivDot = transactionView.findViewById(R.id.ivDot);
                TextView tvTitle = transactionView.findViewById(R.id.tvTransactionTitle);
                TextView tvValue = transactionView.findViewById(R.id.tvTransactionValue);

                // Aplicar cor específica da categoria ao indicador visual
                ivDot.setImageResource(com.example.app_despesas.R.drawable.circle_category);
                ivDot.setColorFilter(transaction.categoryColor, android.graphics.PorterDuff.Mode.SRC_IN);

                tvTitle.setText(transaction.title);
                tvValue.setText(transaction.value);
                tvValue.setTextColor(getResources().getColor(R.color.recebimentos_green, null));

                // Adicionar listener de clique
                transactionView.setOnClickListener(v -> showTransactionDetails(transaction));

                cardContent.addView(transactionView);
            }
        }

        binding.receitasContainer.addView(mainCard);
    }

    /**
     * Exibe um diálogo com os detalhes completos de uma transação.
     * Permite editar ou excluir a receita através do TransactionDialogManager.
     *
     * @param transaction Transação a ser exibida
     */
    private void showTransactionDetails(Transaction transaction) {
        dialogManager.showTransactionDetails(transaction);
    }

    /**
     * Formata uma data do formato ISO (yyyy-MM-dd) para formato extenso em português.
     * Exemplo: "2025-12-02" → "segunda-feira, 02 de dezembro de 2025"
     *
     * @param dateStr Data no formato yyyy-MM-dd
     * @return Data formatada por extenso ou string original em caso de erro
     */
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

    /**
     * Formata uma data do formato ISO (yyyy-MM-dd) para formato curto brasileiro.
     * Exemplo: "2025-12-02" → "02/12/2025"
     *
     * @param dateStr Data no formato yyyy-MM-dd
     * @return Data formatada em dd/MM/yyyy ou string original em caso de erro
     */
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

    /**
     * Limpa o binding quando a view é destruída para evitar memory leaks.
     * Chamado automaticamente pelo ciclo de vida do Fragment.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}