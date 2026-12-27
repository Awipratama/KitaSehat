package com.kitasehat.app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.kitasehat.app.model.ErrorResponse;
import com.kitasehat.app.model.LoginRequest;
import com.kitasehat.app.model.LoginResponse;
import com.kitasehat.app.network.ApiClient;
import com.kitasehat.app.util.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_activity);

        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> attemptLogin());

        findViewById(R.id.tvRegister).setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        tilEmail.setError(null);
        tilPassword.setError(null);

        String email = etEmail.getText() == null ? "" : etEmail.getText().toString().trim();
        String password = etPassword.getText() == null ? "" : etPassword.getText().toString();

        boolean valid = true;
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Email tidak valid");
            valid = false;
        }
        if (password.length() < 6) {
            tilPassword.setError("Minimal 6 karakter");
            valid = false;
        }
        if (!valid) return;

        btnLogin.setEnabled(false);
        
        ApiClient.getService(this)
                .login(new LoginRequest(email, password))
                .enqueue(new Callback<LoginResponse>() {
                    @Override
                    public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                        btnLogin.setEnabled(true);

                        if (response.isSuccessful() && response.body() != null
                                && response.body().getToken() != null) {
                            LoginResponse body = response.body();
                            String peran = body.getUser() != null ? body.getUser().getPeran() : null;
                            Integer idPosyandu = body.getUser() != null ? body.getUser().getIdPosyandu() : null;
                            new SessionManager(LoginActivity.this)
                                    .saveSession(body.getToken(), peran, idPosyandu);

                            Intent i = new Intent(LoginActivity.this, HomeActivity.class);
                            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(i);
                            return;
                        }

                        String msg = "Login gagal (" + response.code() + ")";
                        try {
                            if (response.errorBody() != null) {
                                ErrorResponse err = new Gson().fromJson(
                                        response.errorBody().string(), ErrorResponse.class);
                                if (err != null && err.getMessage() != null) msg = err.getMessage();
                            }
                        } catch (Exception ignored) { }
                        Toast.makeText(LoginActivity.this, msg, Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onFailure(Call<LoginResponse> call, Throwable t) {
                        btnLogin.setEnabled(true);
                        Log.e("KitaSehat", "Login gagal", t);
                        Toast.makeText(LoginActivity.this,
                                "Tidak bisa terhubung ke server", Toast.LENGTH_LONG).show();
                    }
                });
    }
}