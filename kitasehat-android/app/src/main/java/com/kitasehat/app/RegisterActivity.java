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
import com.kitasehat.app.model.LoginResponse;
import com.kitasehat.app.model.RegisterRequest;
import com.kitasehat.app.network.ApiClient;
import com.kitasehat.app.util.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilName, tilNIK, tilEmail, tilPassword, tilConfirm;
    private TextInputEditText etName, etNIK, etEmail, etPassword, etConfirm;
    private MaterialButton btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.register_activity);

        tilName = findViewById(R.id.tilName);
        tilNIK = findViewById(R.id.tilNIK);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirm = findViewById(R.id.tilConfirm);
        etName = findViewById(R.id.etName);
        etNIK = findViewById(R.id.etNIK);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);
        btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> attemptRegister());
        findViewById(R.id.tvLogin).setOnClickListener(v -> finish());
    }

    private String text(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString();
    }

    private void attemptRegister() {
        tilName.setError(null);
        tilNIK.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirm.setError(null);

        String name = text(etName).trim();
        String nik = text(etNIK).trim();
        String email = text(etEmail).trim();
        String password = text(etPassword);
        String confirm = text(etConfirm);

        boolean valid = true;
        if (name.length() < 3) {
            tilName.setError("Nama minimal 3 karakter");
            valid = false;
        }
        if (!nik.matches("\\d{16}")) {
            tilNIK.setError("NIK harus 16 digit angka");
            valid = false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Email tidak valid");
            valid = false;
        }
        if (password.length() < 6) {
            tilPassword.setError("Minimal 6 karakter");
            valid = false;
        }
        if (!password.equals(confirm)) {
            tilConfirm.setError("Kata sandi tidak sama");
            valid = false;
        }
        if (!valid)
            return;

        btnRegister.setEnabled(false);
        ApiClient.getService(this)
                .register(new RegisterRequest(name, nik, email, password, confirm))
                .enqueue(new Callback<LoginResponse>() {
                    @Override
                    public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                        btnRegister.setEnabled(true);

                        if (response.isSuccessful() && response.body() != null
                                && response.body().getToken() != null) {
                            LoginResponse body = response.body();
                            LoginResponse.User u = body.getUser();
                            new SessionManager(RegisterActivity.this).saveSession(
                                    body.getToken(),
                                    u != null ? u.getPeran() : null,
                                    u != null ? u.getIdPosyandu() : null);

                            Intent i = new Intent(RegisterActivity.this, HomeActivity.class);
                            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(i);
                            return;
                        }

                        String msg = "Pendaftaran gagal (" + response.code() + ")";
                        try {
                            if (response.errorBody() != null) {
                                ErrorResponse err = new Gson().fromJson(
                                        response.errorBody().string(), ErrorResponse.class);
                                if (err != null) {
                                    if (err.getMessage() != null)
                                        msg = err.getMessage();
                                    showFieldError(tilName, err.getFirstError("name"));
                                    showFieldError(tilNIK, err.getFirstError("nik"));
                                    showFieldError(tilEmail, err.getFirstError("email"));
                                    showFieldError(tilPassword, err.getFirstError("password"));
                                }
                            }
                        } catch (Exception ignored) {
                        }
                        Toast.makeText(RegisterActivity.this, msg, Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onFailure(Call<LoginResponse> call, Throwable t) {
                        btnRegister.setEnabled(true);
                        Log.e("KitaSehat", "Register gagal", t);
                        Toast.makeText(RegisterActivity.this,
                                "Tidak bisa terhubung ke server", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void showFieldError(TextInputLayout til, String error) {
        if (error != null)
            til.setError(error);
    }
}