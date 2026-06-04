package com.example.app_despesas.ui.account;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.app_despesas.R;
import com.example.app_despesas.models.UserUpdateRequest;
import com.example.app_despesas.repository.UserRepository;
import com.example.app_despesas.ui.LoginActivity;
import com.example.app_despesas.util.SessionManager;

/**
 * Classe responsável por gerenciar todas as operações relacionadas à conta do usuário
 * como edição, exclusão e logout.
 */
public class AccountManager {

    private final AppCompatActivity activity;
    private final Context context;
    private final SessionManager sessionManager;
    private final UserRepository userRepository;
    private final AccountUpdateListener updateListener;

    /**
     * Interface para callback quando os dados do usuário são atualizados
     */
    public interface AccountUpdateListener {
        void onAccountUpdated();
    }

    public AccountManager(AppCompatActivity activity, AccountUpdateListener updateListener) {
        this.activity = activity;
        this.context = activity;
        this.sessionManager = new SessionManager(context);
        this.userRepository = new UserRepository();
        this.updateListener = updateListener;
    }

    /**
     * Exibe o diálogo para editar informações da conta
     */
    public void showEditAccountDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.CustomAlertDialog);
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_edit_account, null);

        EditText etEditNome = dialogView.findViewById(R.id.etEditNome);
        EditText etEditEmail = dialogView.findViewById(R.id.etEditEmail);
        EditText etEditSenha = dialogView.findViewById(R.id.etEditSenha);
        Button btnSalvar = dialogView.findViewById(R.id.btnSalvarConta);
        Button btnCancelar = dialogView.findViewById(R.id.btnCancelarConta);

        // Preencher com dados atuais
        etEditNome.setText(sessionManager.getUserNome());
        etEditEmail.setText(sessionManager.getUserEmail());

        builder.setView(dialogView);
        AlertDialog editDialog = builder.create();

        btnCancelar.setOnClickListener(v -> editDialog.dismiss());

        btnSalvar.setOnClickListener(v -> {
            String novoNome = etEditNome.getText().toString().trim();
            String novoEmail = etEditEmail.getText().toString().trim();
            String novaSenha = etEditSenha.getText().toString().trim();

            if (novoNome.isEmpty() || novoEmail.isEmpty()) {
                Toast.makeText(context, "Nome e email são obrigatórios", Toast.LENGTH_SHORT).show();
                return;
            }

            int userId = sessionManager.getUserId();

            // Criar objeto UserUpdateRequest com novos dados
            UserUpdateRequest userAtualizado;

            // Só atualizar senha se foi preenchida
            if (!novaSenha.isEmpty()) {
                userAtualizado = new UserUpdateRequest(novoNome, novoEmail, novaSenha);
            } else {
                userAtualizado = new UserUpdateRequest(novoNome, novoEmail);
            }

            userRepository.updateUser(userId, userAtualizado).observe(activity, response -> {
                if (response.isSuccess()) {
                    Toast.makeText(context, "Conta atualizada com sucesso", Toast.LENGTH_SHORT).show();

                    // Atualizar sessão
                    sessionManager.saveUserSession(userId, novoNome, novoEmail);

                    // Notificar listener para atualizar UI
                    if (updateListener != null) {
                        updateListener.onAccountUpdated();
                    }

                    editDialog.dismiss();
                } else {
                    Toast.makeText(context, "Erro ao atualizar conta: " + response.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        });

        editDialog.show();
    }

    /**
     * Exibe diálogo de confirmação para deletar a conta
     */
    public void showDeleteAccountConfirmation() {
        AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.CustomAlertDialog);
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_transaction_details, null);

        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        TextView tvMessage = dialogView.findViewById(R.id.tvDialogMessage);
        Button btnOk = dialogView.findViewById(R.id.btnDialogOk);
        Button btnDelete = dialogView.findViewById(R.id.btnDialogDelete);
        Button btnEdit = dialogView.findViewById(R.id.btnDialogEdit);

        tvTitle.setText("Deletar Conta");
        tvMessage.setText("ATENÇÃO: Esta ação é IRREVERSÍVEL!\n\nAo deletar sua conta, todos os seus dados serão permanentemente removidos, incluindo:\n\n• Todas as suas transações\n• Histórico de despesas e receitas\n• Informações da conta\n\nTem certeza que deseja continuar?");

        btnDelete.setText("Sim, Deletar Conta");
        btnOk.setText("Cancelar");

        // Esconder botão de editar neste contexto
        btnEdit.setVisibility(View.GONE);

        builder.setView(dialogView);
        AlertDialog confirmDialog = builder.create();

        btnOk.setOnClickListener(v -> confirmDialog.dismiss());

        btnDelete.setOnClickListener(v -> {
            confirmDialog.dismiss();
            deleteUserAccount();
        });

        confirmDialog.show();
    }

    /**
     * Exibe diálogo de confirmação para logout
     */
    public void showLogoutConfirmation() {
        AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.CustomAlertDialog);
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_transaction_details, null);

        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        TextView tvMessage = dialogView.findViewById(R.id.tvDialogMessage);
        Button btnOk = dialogView.findViewById(R.id.btnDialogOk);
        Button btnDelete = dialogView.findViewById(R.id.btnDialogDelete);
        Button btnEdit = dialogView.findViewById(R.id.btnDialogEdit);

        tvTitle.setText("Sair da Conta");
        tvMessage.setText("Tem certeza que deseja sair da sua conta?");

        btnDelete.setText("Sim, Sair");
        btnOk.setText("Cancelar");

        // Esconder botão de editar
        btnEdit.setVisibility(View.GONE);

        builder.setView(dialogView);
        AlertDialog logoutDialog = builder.create();

        btnOk.setOnClickListener(v -> logoutDialog.dismiss());

        btnDelete.setOnClickListener(v -> {
            logoutDialog.dismiss();
            performLogout();
        });

        logoutDialog.show();
    }

    /**
     * Deleta a conta do usuário
     */
    private void deleteUserAccount() {
        int userId = sessionManager.getUserId();

        if (userId == -1) {
            Toast.makeText(context, "Erro: usuário não encontrado", Toast.LENGTH_SHORT).show();
            return;
        }

        userRepository.deleteUser(userId).observe(activity, response -> {
            if (response.isSuccess()) {
                Toast.makeText(context, "Conta deletada com sucesso", Toast.LENGTH_SHORT).show();
                performLogout();
            } else {
                Toast.makeText(context, "Erro ao deletar conta: " + response.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Realiza o logout e redireciona para a tela de login
     */
    private void performLogout() {
        sessionManager.logout();
        Intent intent = new Intent(context, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }

    /**
     * Atualiza as informações do usuário nos TextViews fornecidos
     * @param tvUserName TextView para o nome do usuário
     * @param tvUserEmail TextView para o email do usuário
     */
    public void updateUserInfo(TextView tvUserName, TextView tvUserEmail) {
        String nome = sessionManager.getUserNome();
        String email = sessionManager.getUserEmail();

        if (tvUserName != null && nome != null && !nome.isEmpty()) {
            tvUserName.setText(nome);
        }

        if (tvUserEmail != null && email != null && !email.isEmpty()) {
            tvUserEmail.setText(email);
        }
    }
}
