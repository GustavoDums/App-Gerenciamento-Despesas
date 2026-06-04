package com.example.app_despesas.repository;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.app_despesas.api.ApiService;
import com.example.app_despesas.api.RetrofitClient;
import com.example.app_despesas.models.Valor;
import com.example.app_despesas.models.ApiResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repositório responsável por gerenciar as operações relacionadas aos valores (receitas e despesas).
 * Atua como intermediário entre a camada de UI e a API REST.
 * Implementa CRUD completo e filtros por usuário, mês e categoria.
 */
public class ValorRepository {
    private static final String TAG = "ValorRepository";
    private final ApiService apiService;

    public ValorRepository() {
        this.apiService = RetrofitClient.getApiService();
    }

    /**
     * Cria um novo valor (receita ou despesa) no sistema.
     *
     * @param valor Objeto Valor contendo todos os dados da transação
     * @return LiveData contendo a resposta da API com o valor criado
     */
    public LiveData<ApiResponse<Valor>> createValor(Valor valor) {
        MutableLiveData<ApiResponse<Valor>> liveData = new MutableLiveData<>();

        // Envia requisição POST para criar novo valor
        apiService.createValor(valor).enqueue(new Callback<ApiResponse<Valor>>() {
            @Override
            public void onResponse(Call<ApiResponse<Valor>> call, Response<ApiResponse<Valor>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "Valor criado com sucesso");
                    liveData.setValue(response.body());
                } else {
                    // Tenta extrair mensagem de erro detalhada do corpo da resposta
                    String errorMsg = "Erro ao criar valor: " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            String errorBody = response.errorBody().string();
                            Log.e(TAG, "Erro body: " + errorBody);

                            // Tentar fazer parse do JSON de erro para obter mensagem específica
                            try {
                                ApiResponse<Valor> errorResponse = new com.google.gson.Gson()
                                        .fromJson(errorBody, ApiResponse.class);
                                if (errorResponse != null && errorResponse.getMessage() != null) {
                                    errorMsg = errorResponse.getMessage();
                                }
                            } catch (Exception parseError) {
                                // Se não conseguir fazer parse, usar o texto bruto
                                errorMsg = errorBody.substring(0, Math.min(200, errorBody.length()));
                            }
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Erro ao processar error body", e);
                    }
                    Log.e(TAG, "Erro: " + errorMsg);
                    liveData.setValue(new ApiResponse<>(false, errorMsg, null));
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Valor>> call, Throwable t) {
                String errorMsg = "Erro de conexão: " + t.getMessage();
                Log.e(TAG, errorMsg, t);

                // Identifica o tipo específico de erro de rede para mensagem mais clara
                if (t instanceof java.net.ProtocolException) {
                    errorMsg = "Erro de protocolo - a API pode estar retornando dados inválidos";
                    Log.e(TAG, "ProtocolException - a API pode estar com problemas", t);
                } else if (t instanceof java.net.ConnectException) {
                    errorMsg = "Não foi possível conectar ao servidor";
                } else if (t instanceof java.net.SocketTimeoutException) {
                    errorMsg = "Tempo limite da conexão excedido";
                } else if (t instanceof com.google.gson.JsonSyntaxException) {
                    errorMsg = "A API retornou uma resposta inválida (não é JSON válido)";
                    Log.e(TAG, "JsonSyntaxException - resposta inválida da API", t);
                }

                liveData.setValue(new ApiResponse<>(false, errorMsg, null));
            }
        });

        return liveData;
    }

    /**
     * Busca todos os valores (receitas e despesas) de um usuário específico.
     *
     * @param userId ID do usuário
     * @return LiveData contendo lista de valores do usuário
     */
    public LiveData<ApiResponse<List<Valor>>> getValoresByUser(int userId) {
        MutableLiveData<ApiResponse<List<Valor>>> liveData = new MutableLiveData<>();

        Log.d(TAG, "Buscando valores para userId: " + userId);
        // Envia requisição GET para buscar todos os valores do usuário
        apiService.getValoresByUser(userId).enqueue(new Callback<ApiResponse<List<Valor>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Valor>>> call, Response<ApiResponse<List<Valor>>> response) {
                Log.d(TAG, "Response code: " + response.code());
                Log.d(TAG, "Response successful: " + response.isSuccessful());

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<Valor>> apiResponse = response.body();
                    Log.d(TAG, "ApiResponse success: " + apiResponse.isSuccess());
                    Log.d(TAG, "ApiResponse message: " + apiResponse.getMessage());
                    if (apiResponse.getData() != null) {
                        Log.d(TAG, "Número de valores retornados: " + apiResponse.getData().size());
                    } else {
                        Log.w(TAG, "ApiResponse data é null!");
                    }
                    liveData.setValue(apiResponse);
                } else {
                    String errorMsg = "Erro ao obter valores: " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            String errorBody = response.errorBody().string();
                            Log.e(TAG, "Error body: " + errorBody);
                            errorMsg = errorBody;
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Erro ao ler error body", e);
                    }
                    Log.e(TAG, errorMsg);
                    liveData.setValue(new ApiResponse<>(false, errorMsg, null));
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Valor>>> call, Throwable t) {
                Log.e(TAG, "Falha ao conectar à API", t);
                Log.e(TAG, "Erro detalhado: " + t.getMessage());
                liveData.setValue(new ApiResponse<>(false, "Erro de conexão: " + t.getMessage(), null));
            }
        });

        return liveData;
    }

    /**
     * Busca valores de um usuário filtrados por mês e ano específicos.
     *
     * @param userId ID do usuário
     * @param mes Mês no formato "1" a "12"
     * @param ano Ano no formato "YYYY"
     * @return LiveData contendo lista de valores do período especificado
     */
    public LiveData<ApiResponse<List<Valor>>> getValoresByMonth(int userId, String mes, String ano) {
        MutableLiveData<ApiResponse<List<Valor>>> liveData = new MutableLiveData<>();

        // Formata o período no padrão esperado pela API (YYYY-MM)
        String period = ano + "-" + String.format("%02d", Integer.parseInt(mes));

        apiService.getValoresByMonth(userId, period).enqueue(new Callback<ApiResponse<List<Valor>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Valor>>> call, Response<ApiResponse<List<Valor>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                } else {
                    liveData.setValue(new ApiResponse<>(false, "Erro ao obter valores do mês", null));
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Valor>>> call, Throwable t) {
                Log.e(TAG, "Falha ao conectar à API", t);
                liveData.setValue(new ApiResponse<>(false, "Erro de conexão", null));
            }
        });

        return liveData;
    }

    /**
     * Busca os dados completos de um valor específico.
     *
     * @param valorId ID do valor a ser buscado
     * @return LiveData contendo os dados do valor
     */
    public LiveData<ApiResponse<Valor>> getValor(int valorId) {
        MutableLiveData<ApiResponse<Valor>> liveData = new MutableLiveData<>();

        // Envia requisição GET para buscar valor específico por ID
        apiService.getValor(valorId).enqueue(new Callback<ApiResponse<Valor>>() {
            @Override
            public void onResponse(Call<ApiResponse<Valor>> call, Response<ApiResponse<Valor>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                } else {
                    liveData.setValue(new ApiResponse<>(false, "Erro ao obter valor", null));
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Valor>> call, Throwable t) {
                Log.e(TAG, "Falha ao conectar à API", t);
                liveData.setValue(new ApiResponse<>(false, "Erro de conexão", null));
            }
        });

        return liveData;
    }

    /**
     * Atualiza os dados de um valor existente.
     *
     * @param valorId ID do valor a ser atualizado
     * @param valor Objeto contendo os novos dados do valor
     * @return LiveData contendo a resposta da API com os dados atualizados
     */
    public LiveData<ApiResponse<Valor>> updateValor(int valorId, Valor valor) {
        MutableLiveData<ApiResponse<Valor>> liveData = new MutableLiveData<>();

        // Envia requisição PUT para atualizar o valor
        apiService.updateValor(valorId, valor).enqueue(new Callback<ApiResponse<Valor>>() {
            @Override
            public void onResponse(Call<ApiResponse<Valor>> call, Response<ApiResponse<Valor>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                } else {
                    liveData.setValue(new ApiResponse<>(false, "Erro ao atualizar valor", null));
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Valor>> call, Throwable t) {
                Log.e(TAG, "Falha ao conectar à API", t);
                liveData.setValue(new ApiResponse<>(false, "Erro de conexão", null));
            }
        });

        return liveData;
    }

    /**
     * Deleta um valor do sistema.
     *
     * @param valorId ID do valor a ser deletado
     * @return LiveData contendo a resposta da API indicando sucesso ou falha
     */
    public LiveData<ApiResponse<Void>> deleteValor(int valorId) {
        MutableLiveData<ApiResponse<Void>> liveData = new MutableLiveData<>();

        // Envia requisição DELETE para remover o valor
        apiService.deleteValor(valorId).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful()) {
                    liveData.setValue(new ApiResponse<>(true, "Valor deletado com sucesso", null));
                } else {
                    liveData.setValue(new ApiResponse<>(false, "Erro ao deletar valor", null));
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

    /**
     * Busca valores de um usuário filtrados por categoria específica.
     *
     * @param userId ID do usuário
     * @param categoria Nome da categoria a filtrar (ex: "Alimentação", "Transporte")
     * @return LiveData contendo lista de valores da categoria especificada
     */
    public LiveData<ApiResponse<List<Valor>>> getValoresByCategory(int userId, String categoria) {
        MutableLiveData<ApiResponse<List<Valor>>> liveData = new MutableLiveData<>();

        // Envia requisição GET para buscar valores filtrados por categoria
        apiService.getValoresByCategory(userId, categoria).enqueue(new Callback<ApiResponse<List<Valor>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Valor>>> call, Response<ApiResponse<List<Valor>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                } else {
                    liveData.setValue(new ApiResponse<>(false, "Erro ao obter valores por categoria", null));
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Valor>>> call, Throwable t) {
                Log.e(TAG, "Falha ao conectar à API", t);
                liveData.setValue(new ApiResponse<>(false, "Erro de conexão", null));
            }
        });

        return liveData;
    }
}
