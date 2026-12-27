package com.kitasehat.app.model;

import com.google.gson.annotations.SerializedName;

public class RegisterRequest {
    private final String name;
    private final String nik;
    private final String email;
    private final String password;

    @SerializedName("password_confirmation")
    private final String passwordConfirmation;

    public RegisterRequest(String name, String nik, String email,
            String password, String passwordConfirmation) {
        this.name = name;
        this.nik = nik;
        this.email = email;
        this.password = password;
        this.passwordConfirmation = passwordConfirmation;
    }
}