package com.example.app_despesas.api;

import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import okhttp3.Interceptor;
import okhttp3.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.concurrent.TimeUnit;


/*
 * Classe que gerencia a conexão com a API.
 */
public class RetrofitClient {
    private static final String TAG = "RetrofitClient";
    private static Retrofit retrofit = null;

    private static final String BASE_URL = "http://10.0.2.2/app_despesas_api/";

    public static Retrofit getRetrofitInstance() {
        if (retrofit == null) {
            // Configurar logging para debug
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor(message ->
                    Log.d(TAG, message)
            );
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

            // Interceptor customizado para melhorar tratamento de erros
            Interceptor errorInterceptor = chain -> {
                okhttp3.Request request = chain.request();
                Log.d(TAG, "Enviando request para: " + request.url());
                Log.d(TAG, "Método: " + request.method());

                Response response = null;
                try {
                    response = chain.proceed(request);
                } catch (Exception e) {
                    Log.e(TAG, "Exceção na requisição: " + e.getClass().getSimpleName());
                    Log.e(TAG, "Mensagem: " + e.getMessage());
                    throw e;
                }

                // Log da resposta
                Log.d(TAG, "Response code: " + response.code());
                Log.d(TAG, "Response message: " + response.message());
                Log.d(TAG, "Content-Length: " + response.header("Content-Length"));

                if (!response.isSuccessful()) {
                    String bodyString = "";
                    try {
                        bodyString = response.peekBody(Long.MAX_VALUE).string();
                        Log.e(TAG, "Response error body: " + bodyString);
                    } catch (Exception e) {
                        Log.e(TAG, "Erro ao ler response body", e);
                    }
                }

                return response;
            };

            OkHttpClient httpClient = new OkHttpClient.Builder()
                    .addInterceptor(loggingInterceptor)
                    .addInterceptor(errorInterceptor)
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .retryOnConnectionFailure(true)
                    .build();

            Gson gson = new GsonBuilder()
                    .setLenient()
                    .serializeNulls()
                    .create();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create(gson))
                    .client(httpClient)
                    .build();

            Log.d(TAG, "Retrofit instance criada com BASE_URL: " + BASE_URL);
        }
        return retrofit;
    }

    public static ApiService getApiService() {
        return getRetrofitInstance().create(ApiService.class);
    }
}
