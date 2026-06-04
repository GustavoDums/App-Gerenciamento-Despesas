package com.example.app_despesas.ui.yearly;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.app_despesas.R;
import com.example.app_despesas.databinding.FragmentYearlyBinding;
import com.example.app_despesas.models.Valor;
import com.example.app_despesas.repository.ValorRepository;
import com.example.app_despesas.ui.home.BalanceManager;
import com.example.app_despesas.ui.home.Transaction;
import com.example.app_despesas.ui.home.TransactionDialogManager;
import com.example.app_despesas.util.SessionManager;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Fragment responsável por exibir o resumo anual de transações do usuário.
 * Mostra saldo total, receitas e despesas do ano atual, além de todas as transações
 * agrupadas por data em ordem cronológica reversa (mais recentes primeiro).
 */
public class YearlyFragment extends Fragment {

    /** Binding para acessar os componentes visuais do layout */
    private FragmentYearlyBinding binding;

    /** Repositório para operações de valores no backend */
    private ValorRepository valorRepository;

    /** Gerenciador de sessão para obter dados do usuário logado */
    private SessionManager sessionManager;

    /** Gerenciador de diálogos para exibir/editar transações */
    private TransactionDialogManager dialogManager;

    /** Gerenciador de cálculos de saldo, receitas e despesas */
    private BalanceManager balanceManager;

    /**
     * Cria e inicializa a view do fragment.
     * Configura os repositórios, gerenciadores e carrega os dados anuais do usuário.
     *
     * @param inflater Inflater para criar a view a partir do XML
     * @param container Container pai onde a view será inserida
     * @param savedInstanceState Estado salvo anteriormente (se houver)
     * @return View raiz do fragment
     */
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentYearlyBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // Inicializar repositórios e gerenciadores
        valorRepository = new ValorRepository();
        sessionManager = new SessionManager(getContext());
        balanceManager = new BalanceManager();

        // Configurar gerenciador de diálogos com callback para recarregar dados após edições
        dialogManager = new TransactionDialogManager(
                getContext(),
                valorRepository,
                sessionManager.getUserId(),
                this::loadYearlyData
        );

        // Carregar dados do ano atual
        loadYearlyData();

        // Configurar clique no avatar para abrir o menu de navegação lateral
        binding.avatarButtonYearly.setOnClickListener(v -> {
            androidx.drawerlayout.widget.DrawerLayout drawerLayout = getActivity().findViewById(R.id.drawer_layout);
            if (drawerLayout != null) {
                drawerLayout.openDrawer(androidx.core.view.GravityCompat.START);
            }
        });

        return root;
    }

    /**
     * Carrega todos os dados anuais do usuário.
     * Filtra transações do ano atual, calcula saldos e exibe as transações agrupadas.
     * Observa mudanças nos dados e atualiza a interface automaticamente.
     */
    private void loadYearlyData() {
        int userId = sessionManager.getUserId();

        // Observar dados do repositório e atualizar UI quando houver mudanças
        valorRepository.getValoresByUser(userId).observe(getViewLifecycleOwner(), response -> {
            if (response != null && response.isSuccess() && response.getData() != null) {
                List<Valor> allValues = response.getData();

                // Filtrar apenas valores do ano atual
                List<Valor> yearValues = filterCurrentYear(allValues);

                // Calcular e exibir saldo, receitas e despesas totais do ano
                BalanceManager.BalanceData balanceData = balanceManager.calculateBalance(yearValues);
                binding.tvSaldoTotal.setText("R$ " + balanceData.getSaldo());
                binding.tvReceitasTotal.setText("R$ " + balanceData.getTotalReceitas());
                binding.tvDespesasTotal.setText("R$ " + balanceData.getTotalDespesas());

                // Aplicar cor ao saldo: verde se positivo, vermelho se negativo
                if (balanceData.getSaldoNumerico() >= 0) {
                    binding.tvSaldoTotal.setTextColor(ContextCompat.getColor(getContext(), R.color.recebimentos_green));
                } else {
                    binding.tvSaldoTotal.setTextColor(ContextCompat.getColor(getContext(), R.color.despesas_red));
                }

                // Exibir lista de transações organizadas por data
                displayTransactions(yearValues);
            }
        });
    }

    /**
     * Filtra uma lista de valores mantendo apenas os do ano atual.
     * Compara o ano de cada transação com o ano corrente do sistema.
     *
     * @param values Lista completa de valores a serem filtrados
     * @return Lista contendo apenas valores do ano atual
     */
    private List<Valor> filterCurrentYear(List<Valor> values) {
        List<Valor> filtered = new ArrayList<>();
        Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);

        // Iterar e verificar o ano de cada valor
        for (Valor valor : values) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                Date date = sdf.parse(valor.getData());
                calendar.setTime(date);
                int valorYear = calendar.get(Calendar.YEAR);

                if (valorYear == currentYear) {
                    filtered.add(valor);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return filtered;
    }

    /**
     * Exibe todas as transações agrupadas por data na interface.
     * Ordena as transações por data (mais recentes primeiro) e as agrupa.
     * Mostra mensagem apropriada caso não haja transações.
     *
     * @param valores Lista de valores a serem exibidos
     */
    private void displayTransactions(List<Valor> valores) {
        // Limpar container para reconstruir a lista
        binding.transacoesContainer.removeAllViews();

        // Exibir mensagem se não houver transações
        if (valores.isEmpty()) {
            TextView emptyView = new TextView(getContext());
            emptyView.setText("Nenhuma transação no ano atual");
            emptyView.setTextColor(ContextCompat.getColor(getContext(), R.color.text_gray));
            emptyView.setTextSize(16);
            emptyView.setPadding(0, 32, 0, 32);
            emptyView.setGravity(android.view.Gravity.CENTER);
            binding.transacoesContainer.addView(emptyView);
            return;
        }

        // Criar cópia e ordenar valores por data em ordem decrescente
        List<Valor> sortedValues = new ArrayList<>(valores);
        sortedValues.sort((v1, v2) -> {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                Date date1 = sdf.parse(v1.getData());
                Date date2 = sdf.parse(v2.getData());
                return date2.compareTo(date1);
            } catch (Exception e) {
                return 0;
            }
        });

        // Agrupar transações por data usando LinkedHashMap para preservar ordem
        Map<String, List<Transaction>> groupedByDate = new LinkedHashMap<>();

        // Converter cada Valor em Transaction e agrupar
        for (Valor valor : sortedValues) {
            String formattedValue = formatCurrency(valor.getValor());
            int dotDrawable = "DESPESA".equals(valor.getTipo())
                    ? R.drawable.circle_orange
                    : R.drawable.circle_green;

            Transaction transaction = new Transaction(
                    valor.getCategoria(),
                    "R$ " + formattedValue,
                    dotDrawable,
                    valor.getTipo(),
                    valor.getData(),
                    valor.getObservacao(),
                    valor.getIdValores()
            );

            if (!groupedByDate.containsKey(valor.getData())) {
                groupedByDate.put(valor.getData(), new ArrayList<>());
            }
            groupedByDate.get(valor.getData()).add(transaction);
        }

        // Obter lista de datas já ordenadas devido ao sort anterior
        List<String> sortedDates = new ArrayList<>(groupedByDate.keySet());

        // Criar um único card que conterá todas as transações organizadas por data
        View mainCard = LayoutInflater.from(getContext()).inflate(R.layout.item_date_group, binding.transacoesContainer, false);
        LinearLayout cardContent = (LinearLayout) mainCard;
        cardContent.removeAllViews();

        // Iterar sobre cada data e suas transações para construir a interface
        for (String date : sortedDates) {
            List<Transaction> transactions = groupedByDate.get(date);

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

                // Aplicar cor ao valor: verde para receitas, vermelho para despesas
                int color = "RECEITA".equals(transaction.tipo)
                        ? getResources().getColor(R.color.recebimentos_green, null)
                        : getResources().getColor(R.color.despesas_red, null);
                tvValue.setTextColor(color);

                // Configurar clique para exibir detalhes da transação
                transactionView.setOnClickListener(v -> dialogManager.showTransactionDetails(transaction));

                cardContent.addView(transactionView);
            }
        }

        binding.transacoesContainer.addView(mainCard);
    }

    /**
     * Formata um valor numérico para o padrão monetário brasileiro.
     * Exemplo: 1234.56 → "1.234,56"
     *
     * @param value Valor numérico a ser formatado
     * @return String formatada no padrão brasileiro (pontos para milhares, vírgula para decimal)
     */
    private String formatCurrency(double value) {
        DecimalFormat df = new DecimalFormat("#,##0.00");
        return df.format(value).replace(",", "X").replace(".", ",").replace("X", ".");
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
     * Limpa o binding quando a view é destruída para evitar memory leaks.
     * Chamado automaticamente pelo ciclo de vida do Fragment.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
