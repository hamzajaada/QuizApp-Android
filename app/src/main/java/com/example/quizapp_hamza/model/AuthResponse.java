package com.example.quizapp_hamza.model;

import com.google.gson.annotations.SerializedName;

public class AuthResponse {

    // L'API retourne une structure plate :
    // { "_id": "...", "username": "...", "email": "...", "token": "...", "isAdmin": false }

    @SerializedName("token")
    private String token;

    @SerializedName("_id") // ② Le serveur dit "_id" mais Java dit "id"
    private String id;

    @SerializedName("username")
    private String username;

    @SerializedName("email")
    private String email;

    @SerializedName("isAdmin")
    private boolean isAdmin;

    // --- Getters ---
    public String getToken()    { return token; }
    public String getId()       { return id; }
    public String getUsername() { return username; }
    public String getEmail()    { return email; }
    public boolean isAdmin()    { return isAdmin; }
}
