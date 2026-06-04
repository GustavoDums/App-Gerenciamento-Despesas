package com.example.app_despesas.repository;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.app_despesas.api.ApiService;
import com.example.app_despesas.api.RetrofitClient;
import com.example.app_despesas.models.User;
import com.example.app_despesas.models.UserUpdateRequest;
import com.example.app_despesas.models.ApiResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repositório responsável por gerenciar as operações relacionadas aos usuários.
 * Atua como intermediário entre a camada de UI e a API REST.
 * Utiliza LiveData para observação reativa dos dados.
 */
public class UserRepository {
    private static final String TAG = "UserRepository";
    private final ApiService apiService;

    /**
     * Construtor que inicializa o serviço da API através do RetrofitClient.
     */
    public UserRepository() {
        this.apiService = RetrofitClient.getApiService();
    }

    /**
     * Registra um novo usuário no sistema.
     *
     * @param nome Nome completo do usuário
     * @param email Email do usuário (usado para login)
     * @param senha Senha do usuário
     * @return LiveData contendo a resposta da API com os dados do usuário registrado
     */
    public LiveData<ApiResponse<User>> registerUser(String nome, String email, String senha) {
        // Cria um MutableLiveData para armazenar a resposta
        MutableLiveData<ApiResponse<User>> liveData = new MutableLiveData<>();

        // Cria o objeto User com os dados fornecidos
        User user = new User(nome, email, senha);

        // Envia requisição POST para a API de forma assíncrona
        apiService.registerUser(user).enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                // Verifica se a resposta foi bem-sucedida e contém dados
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "Registro bem-sucedido: " + response.body().getMessage());
                    liveData.setValue(response.body());
                } else {
                    // Loga o erro e retorna uma resposta de erro
                    Log.e(TAG, "Erro ao registrar: " + response.code());
                    liveData.setValue(new ApiResponse<>(false, "Erro ao registrar usuário", null));
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                // Trata falhas de conexão (sem internet, timeout, etc)
                Log.e(TAG, "Falha ao conectar à API", t);
                liveData.setValue(new ApiResponse<>(false, "Erro de conexão: " + t.getMessage(), null));
            }
        });

        return liveData;
    }

    /**
     * Realiza o login de um usuário no sistema.
     *
     * @param email Email do usuário
     * @param senha Senha do usuário
     * @return LiveData contendo a resposta da API com os dados do usuário autenticado
     */
    public LiveData<ApiResponse<User>> loginUser(String email, String senha) {
        MutableLiveData<ApiResponse<User>> liveData = new MutableLiveData<>();

        // Cria objeto User apenas com email e senha para autenticação
        User user = new User();
        user.setEmail(email);
        user.setSenha(senha);

        // Envia requisição POST para endpoint de login
        apiService.loginUser(user).enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "Login bem-sucedido: " + response.body().getMessage());
                    liveData.setValue(response.body());
                } else {
                    Log.e(TAG, "Erro ao fazer login: " + response.code());
                    liveData.setValue(new ApiResponse<>(false, "Email ou senha incorretos", null));
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                Log.e(TAG, "Falha ao conectar à API", t);
                liveData.setValue(new ApiResponse<>(false, "Erro de conexão: " + t.getMessage(), null));
            }
        });

        return liveData;
    }

    /**
     * Busca os dados completos de um usuário específico.
     *
     * @param userId ID do usuário a ser buscado
     * @return LiveData contendo a resposta da API com os dados do usuário
     */
    public LiveData<ApiResponse<User>> getUser(int userId) {
        MutableLiveData<ApiResponse<User>> liveData = new MutableLiveData<>();

        // Envia requisição GET para obter dados do usuário
        apiService.getUser(userId).enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                } else {
                    liveData.setValue(new ApiResponse<>(false, "Erro ao obter usuário", null));
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                Log.e(TAG, "Falha ao conectar à API", t);
                liveData.setValue(new ApiResponse<>(false, "Erro de conexão", null));
            }
        });

        return liveData;
    }

    /**
     * Atualiza os dados de um usuário existente.
     *
     * @param userId ID do usuário a ser atualizado
     * @param user Objeto contendo os novos dados do usuário
     * @return LiveData contendo a resposta da API com os dados atualizados
     */
    public LiveData<ApiResponse<User>> updateUser(int userId, UserUpdateRequest user) {
        MutableLiveData<ApiResponse<User>> liveData = new MutableLiveData<>();

        // Envia requisição PUT/PATCH para atualizar dados do usuário
        apiService.updateUser(userId, user).enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                } else {
                    // Tentar extrair mensagem de erro do corpo da resposta
                    String errorMessage = "Erro ao atualizar usuário";
                    if (response.errorBody() != null) {
                        try {
                            String errorBody = response.errorBody().string();
                            Log.e(TAG, "Erro na resposta: " + errorBody);

                            // Tentar extrair a mensagem do JSON de erro
                            com.google.gson.JsonParser parser = new com.google.gson.JsonParser();
                            com.google.gson.JsonObject jsonError = parser.parse(errorBody).getAsJsonObject();

                            if (jsonError.has("message")) {
                                errorMessage = jsonError.get("message").getAsString();

                                // Verificar se é erro de email duplicado
                                if (errorMessage.contains("Duplicate entry") && errorMessage.contains("email")) {
                                    errorMessage = "Este email já está em uso. Por favor, escolha outro email.";
                                }
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "Erro ao parsear erro", e);
                        }
                    }
                    liveData.setValue(new ApiResponse<>(false, errorMessage, null));
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                Log.e(TAG, "Falha ao conectar à API", t);
                liveData.setValue(new ApiResponse<>(false, "Erro de conexão", null));
            }
        });

        return liveData;
    }

    /**
     * Deleta um usuário do sistema.
     *
     * @param userId ID do usuário a ser deletado
     * @return LiveData contendo a resposta da API indicando sucesso ou falha
     */
    public LiveData<ApiResponse<Void>> deleteUser(int userId) {
        MutableLiveData<ApiResponse<Void>> liveData = new MutableLiveData<>();

        // Envia requisição DELETE para remover o usuário
        apiService.deleteUser(userId).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful()) {
                    liveData.setValue(new ApiResponse<>(true, "Usuário deletado com sucesso", null));
                } else {
                    liveData.setValue(new ApiResponse<>(false, "Erro ao deletar usuário", null));
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                Log.e(TAG, "Falha ao conectar à API", t);
                liveData.setValue(new ApiResponse<>(false, "Erro de conexão", null));
            }
        });

        return liveData;
    }
}
