package com.example.app_despesas.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;

import com.example.app_despesas.MainActivity;
import com.example.app_despesas.R;
import com.example.app_despesas.models.ApiResponse;
import com.example.app_despesas.models.User;
import com.example.app_despesas.repository.UserRepository;
import com.example.app_despesas.util.SessionManager;

/**
 * Activity responsável pela autenticação de usuários no aplicativo.
 * Permite que usuários existentes façam login com email e senha.
 * Verifica se há sessão ativa e redireciona automaticamente para a tela principal.
 * Oferece navegação para a tela de cadastro para novos usuários.
 */
public class LoginActivity extends AppCompatActivity {
    private static final String TAG = "LoginActivity";

    /** Campos de entrada para credenciais do usuário */
    private EditText etEmailLogin, etSenhaLogin;

    /** Botão para submeter o formulário de login */
    private Button btnLogin;

    /** Link de texto para navegar à tela de cadastro */
    private TextView tvCadastro;

    /** Repositório para operações de autenticação no backend */
    private UserRepository userRepository;

    /** Gerenciador de sessão para manter usuário logado */
    private SessionManager sessionManager;

    /**
     * Inicializa a activity e seus componentes.
     * Verifica se já existe uma sessão ativa antes de exibir a tela de login.
     * Configura os listeners dos componentes visuais.
     *
     * @param savedInstanceState Estado salvo da activity (se houver)
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Inicializar repositório e gerenciador de sessão
        userRepository = new UserRepository();
        sessionManager = new SessionManager(this);

        // Verificar se usuário já está logado - se sim, pular para tela principal
        if (sessionManager.isLoggedIn()) {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
            return;
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Obter referências dos componentes visuais
        etEmailLogin = findViewById(R.id.etEmailLogin);
        etSenhaLogin = findViewById(R.id.etSenhaLogin);
        btnLogin = findViewById(R.id.btnLogin);
        tvCadastro = findViewById(R.id.tvCadastro);

        // Configurar listeners
        btnLogin.setOnClickListener(v -> fazerLogin());
        tvCadastro.setOnClickListener(v -> irParaCadastro());
    }

    /**
     * Processa a tentativa de login do usuário.
     * Valida os campos de entrada, autentica no servidor e salva a sessão.
     * Exibe feedback visual durante o processo e redireciona em caso de sucesso.
     */
    private void fazerLogin() {
        String email = etEmailLogin.getText().toString().trim();
        String senha = etSenhaLogin.getText().toString().trim();

        // Validar campos obrigatórios
        if (email.isEmpty()) {
            etEmailLogin.setError("Email é obrigatório");
            return;
        }

        if (senha.isEmpty()) {
            etSenhaLogin.setError("Senha é obrigatória");
            return;
        }

        // Validar comprimento mínimo da senha
        if (senha.length() < 6) {
            etSenhaLogin.setError("Senha deve ter no mínimo 6 caracteres");
            return;
        }

        // Desabilitar botão durante requisição para evitar cliques múltiplos
        btnLogin.setEnabled(false);
        btnLogin.setText("Entrando...");

        // Enviar requisição de login e observar resposta
        userRepository.loginUser(email, senha).observe(this, new Observer<ApiResponse<User>>() {
            @Override
            public void onChanged(ApiResponse<User> response) {
                // Reabilitar botão após resposta
                btnLogin.setEnabled(true);
                btnLogin.setText("Entrar");

                if (response.isSuccess() && response.getData() != null) {
                    User user = response.getData();
                    Log.d(TAG, "Login bem-sucedido para: " + user.getEmail());

                    // Criar sessão persistente com dados do usuário
                    sessionManager.createLoginSession(user.getId(), user.getEmail(), user.getNome());

                    // Exibir mensagem de boas-vindas
                    Toast.makeText(LoginActivity.this, "Bem-vindo, " + user.getNome() + "!", Toast.LENGTH_SHORT).show();

                    // Navegar para tela principal e finalizar login activity
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    // Exibir mensagem de erro ao usuário
                    Toast.makeText(LoginActivity.this, response.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Erro no login: " + response.getMessage());
                }
            }
        });
    }

    /**
     * Navega para a tela de cadastro de novos usuários.
     * Chamado quando o usuário clica no link "Cadastre-se".
     */
    private void irParaCadastro() {
        Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
        startActivity(intent);
    }
}
