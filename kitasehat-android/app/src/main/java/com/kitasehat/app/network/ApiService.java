package com.kitasehat.app.network;

import com.kitasehat.app.model.LoginRequest;
import com.kitasehat.app.model.LoginResponse;
import com.kitasehat.app.model.RegisterRequest;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ApiService {
    // Api Post untuk Login
    @POST("login")
    Call<LoginResponse> login(@Body LoginRequest request);

    // Api Post untuk Register
    @POST("register")
    Call<LoginResponse> register(@Body RegisterRequest request);
}