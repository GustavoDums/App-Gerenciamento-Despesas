package com.example.app_despesas.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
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
 * Activity responsável pelo cadastro de novos usuários no aplicativo.
 * Permite que usuários criem uma conta fornecendo nome, email e senha.
 * Realiza validações completas dos campos e cria sessão automaticamente após cadastro bem-sucedido.
 * Oferece navegação de retorno para a tela de login.
 */
public class RegisterActivity extends AppCompatActivity {
    private static final String TAG = "RegisterActivity";

    /** Campos de entrada para dados do novo usuário */
    private EditText etNomeRegister, etEmailRegister, etSenhaRegister, etConfirmSenhaRegister;

    /** Botão para submeter o formulário de cadastro */
    private Button btnCadastrar;

    /** Botão de navegação para voltar à tela anterior */
    private ImageView btnBackRegister;

    /** Link de texto para retornar à tela de login */
    private TextView tvVoltarLogin;

    /** Repositório para operações de cadastro no backend */
    private UserRepository userRepository;

    /** Gerenciador de sessão para criar sessão após cadastro */
    private SessionManager sessionManager;

    /**
     * Inicializa a activity e seus componentes.
     * Configura os repositórios e os listeners dos componentes visuais.
     *
     * @param savedInstanceState Estado salvo da activity (se houver)
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Inicializar repositório e gerenciador de sessão
        userRepository = new UserRepository();
        sessionManager = new SessionManager(this);

        // Obter referências dos componentes visuais
        etNomeRegister = findViewById(R.id.etNomeRegister);
        etEmailRegister = findViewById(R.id.etEmailRegister);
        etSenhaRegister = findViewById(R.id.etSenhaRegister);
        etConfirmSenhaRegister = findViewById(R.id.etConfirmSenhaRegister);
        btnCadastrar = findViewById(R.id.btnCadastrar);
        btnBackRegister = findViewById(R.id.btnBackRegister);
        tvVoltarLogin = findViewById(R.id.tvVoltarLogin);

        // Configurar listeners
        btnCadastrar.setOnClickListener(v -> registrarConta());
        btnBackRegister.setOnClickListener(v -> voltar());
        tvVoltarLogin.setOnClickListener(v -> voltar());
    }

    /**
     * Processa o registro de uma nova conta de usuário.
     * Valida todos os campos, verifica conformidade de email e senha,
     * envia dados ao servidor e cria sessão automaticamente em caso de sucesso.
     */
    private void registrarConta() {
        String nome = etNomeRegister.getText().toString().trim();
        String email = etEmailRegister.getText().toString().trim();
        String senha = etSenhaRegister.getText().toString().trim();
        String confirmSenha = etConfirmSenhaRegister.getText().toString().trim();

        // Validar campo nome
        if (nome.isEmpty()) {
            etNomeRegister.setError("Nome é obrigatório");
            return;
        }

        // Validar campo email
        if (email.isEmpty()) {
            etEmailRegister.setError("Email é obrigatório");
            return;
        }

        // Validar formato do email usando padrão Android
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmailRegister.setError("Email inválido");
            return;
        }

        // Validar campo senha
        if (senha.isEmpty()) {
            etSenhaRegister.setError("Senha é obrigatória");
            return;
        }

        // Validar comprimento mínimo da senha
        if (senha.length() < 6) {
            etSenhaRegister.setError("Senha deve ter no mínimo 6 caracteres");
            return;
        }

        // Validar confirmação de senha
        if (!senha.equals(confirmSenha)) {
            etConfirmSenhaRegister.setError("Senhas não coincidem");
            return;
        }

        // Desabilitar botão durante requisição para evitar cliques múltiplos
        btnCadastrar.setEnabled(false);
        btnCadastrar.setText("Registrando...");

        // Enviar requisição de registro e observar resposta
        userRepository.registerUser(nome, email, senha).observe(this, new Observer<ApiResponse<User>>() {
            @Override
            public void onChanged(ApiResponse<User> response) {
                // Reabilitar botão após resposta
                btnCadastrar.setEnabled(true);
                btnCadastrar.setText("Cadastrar");

                if (response.isSuccess() && response.getData() != null) {
                    User user = response.getData();
                    Log.d(TAG, "Registro bem-sucedido - ID: " + user.getId());

                    // Obter dados do formulário (API retorna apenas ID do usuário criado)
                    String nomeUsuario = etNomeRegister.getText().toString().trim();
                    String emailUsuario = etEmailRegister.getText().toString().trim();

                    // Criar sessão persistente com dados do novo usuário
                    sessionManager.createLoginSession(user.getId(), emailUsuario, nomeUsuario);

                    // Log para confirmar salvamento da sessão
                    Log.d(TAG, "Dados salvos - Nome: " + sessionManager.getUserNome() + ", Email: " + sessionManager.getUserEmail());

                    // Exibir mensagem de boas-vindas
                    Toast.makeText(RegisterActivity.this, "Conta criada com sucesso! Bem-vindo, " + nomeUsuario + "!", Toast.LENGTH_SHORT).show();

                    // Navegar para tela principal limpando pilha de navegação
                    Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    // Exibir mensagem de erro ao usuário
                    Toast.makeText(RegisterActivity.this, response.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Erro no registro: " + response.getMessage());
                }
            }
        });
    }

    /**
     * Retorna à tela de login.
     * Chamado quando o usuário clica no botão de voltar ou no link "Já tem conta? Faça login".
     */
    private void voltar() {
        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}
