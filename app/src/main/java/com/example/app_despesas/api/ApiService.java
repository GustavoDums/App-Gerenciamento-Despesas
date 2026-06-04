package com.example.app_despesas.api;

import com.example.app_despesas.models.User;
import com.example.app_despesas.models.UserUpdateRequest;
import com.example.app_despesas.models.Valor;
import com.example.app_despesas.models.ApiResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // ============ USERS ============

    @POST("users/register")
    Call<ApiResponse<User>> registerUser(@Body User user);

    @POST("users/login")
    Call<ApiResponse<User>> loginUser(@Body User user);

    @GET("users/{id}")
    Call<ApiResponse<User>> getUser(@Path("id") int userId);

    @PUT("users/{id}")
    Call<ApiResponse<User>> updateUser(@Path("id") int userId, @Body UserUpdateRequest user);

    @DELETE("users/{id}")
    Call<ApiResponse<Void>> deleteUser(@Path("id") int userId);

    // ============ VALORES ============

    @POST("valores")
    Call<ApiResponse<Valor>> createValor(@Body Valor valor);

    @GET("valores/user/{userId}")
    Call<ApiResponse<List<Valor>>> getValoresByUser(@Path("userId") int userId);

    @GET("valores/user/{userId}/mes")
    Call<ApiResponse<List<Valor>>> getValoresByMonth(
            @Path("userId") int userId,
            @Query("period") String period
    );

    @GET("valores/{id}")
    Call<ApiResponse<Valor>> getValor(@Path("id") int valorId);

    @PUT("valores/{id}")
    Call<ApiResponse<Valor>> updateValor(@Path("id") int valorId, @Body Valor valor);

    @DELETE("valores/{id}")
    Call<ApiResponse<Void>> deleteValor(@Path("id") int valorId);

    @GET("valores/user/{userId}/categoria")
    Call<ApiResponse<List<Valor>>> getValoresByCategory(
            @Path("userId") int userId,
            @Query("categoria") String categoria
    );
}
