package com.kitasehat.app.network;

import android.content.Context;

import com.kitasehat.app.util.SessionManager;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    public static final String BASE_URL = "http://localhost:8000/api/";

    private static Retrofit retrofit;

    public static ApiService getService(Context context) {
        if (retrofit == null) {
            Context app = context.getApplicationContext();
            SessionManager session = new SessionManager(app);

            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(chain -> {
                        Request.Builder rb = chain.request().newBuilder()
                                .header("Accept", "application/json");
                        String token = session.getToken();
                        if (token != null) {
                            rb.header("Authorization", "Bearer " + token);
                        }
                        return chain.proceed(rb.build());
                    })
                    .addInterceptor(logging)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(ApiService.class);
    }
}