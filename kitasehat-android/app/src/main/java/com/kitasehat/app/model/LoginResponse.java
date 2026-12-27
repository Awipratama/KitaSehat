package com.kitasehat.app.model;

import com.google.gson.annotations.SerializedName;

public class LoginResponse {
    private String token;
    private User user;

    public String getToken() { return token; }
    public User getUser() { return user; }

    public static class User {
        @SerializedName("id_users")
        private int id;
        @SerializedName("nama")
        private String name;
        private String email;
        private String peran;

        @SerializedName("id_posyandu")
        private Integer idPosyandu;

        public int getId() { return id; }
        public String getName() { return name; }
        public String getEmail() { return email; }
        public String getPeran() { return peran; }
        public Integer getIdPosyandu() { return idPosyandu; }
    }
}