package com.example.quizapp_hamza;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quizapp_hamza.model.AuthResponse;
import com.example.quizapp_hamza.model.RegisterRequest;
import com.example.quizapp_hamza.network.ApiClient;
import com.example.quizapp_hamza.utils.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Register : Gère la création de nouveaux comptes utilisateurs via l'API.
 */
public class Register extends AppCompatActivity {

    private EditText etUserName, etEmail, etPassword;
    private Button bRegister;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register); // Lie le code au fichier design XML

        sessionManager = new SessionManager(this);

        // Liaison des variables aux champs du XML
        etUserName = findViewById(R.id.etName);
        etEmail    = findViewById(R.id.etMail);
        etPassword = findViewById(R.id.etPassword);
        bRegister  = findViewById(R.id.bRegister);

        // Listener : Action au clic sur le bouton "Register"
        bRegister.setOnClickListener(view -> attemptRegister());
    }

    private void attemptRegister() {
        // Lecture des saisies
        String username = etUserName.getText().toString().trim();
        String email    = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // VALIDATION LOCALE : On vérifie que tous les champs sont remplis
        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        // Création de l'objet de requête (formulaire d'inscription)
        RegisterRequest request = new RegisterRequest(username, email, password);

        // APPEL API ASYNCHRONE : On demande au serveur de créer l'utilisateur
        ApiClient.getApiService().register(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                // Si le serveur répond avec un succès (Code 201 - Created)
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse body = response.body();
                    
                    // SAUVEGARDE : On stocke les infos de session immédiatement
                    sessionManager.saveToken(body.getToken());
                    sessionManager.saveUsername(body.getUsername());
                    sessionManager.saveUserId(body.getId());

                    Toast.makeText(Register.this, "Inscription réussie !", Toast.LENGTH_SHORT).show();
                    
                    // NAVIGATION : Redirection vers le menu principal
                    Intent intent = new Intent(Register.this, MainActivity.class);
                    // On vide l'historique pour empêcher le retour en arrière vers l'inscription
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    // Erreur 400 (Utilisateur existe déjà par exemple)
                    Toast.makeText(Register.this, "Erreur lors de l'inscription", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                // Erreur technique (Pas d'internet ou serveur éteint)
                Toast.makeText(Register.this, "Erreur réseau : " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
