package com.kitasehat.app.network;

import com.google.gson.JsonObject;
import com.kitasehat.app.model.*;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {
    // Api Post untuk Login
    @POST("login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @GET Call<JsonObject> get(@Url String path);
    @POST Call<JsonObject> post(@Url String path, @Body JsonObject body);
    @PUT Call<JsonObject> put(@Url String path, @Body JsonObject body);
}