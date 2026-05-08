package com.example.quizapp_hamza;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quizapp_hamza.model.AuthResponse;
import com.example.quizapp_hamza.model.LoginRequest;
import com.example.quizapp_hamza.network.ApiClient;
import com.example.quizapp_hamza.utils.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * LoginActivity : Gère l'authentification des utilisateurs existants.
 */
public class LoginActivity extends AppCompatActivity {

    private EditText etLoginEmail, etLoginPassword;
    private Button   bLogin;
    private TextView tvGoToRegister;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login); // Lie le code au fichier design XML

        sessionManager = new SessionManager(this);

        // AUTO-LOGIN : Si déjà connecté, on saute le formulaire et on va au menu
        if (sessionManager.isLoggedIn()) {
            goToMain();
            return;
        }

        // Récupération des éléments graphiques par leurs IDs définis dans le XML
        etLoginEmail    = findViewById(R.id.etLoginEmail);
        etLoginPassword = findViewById(R.id.etLoginPassword);
        bLogin          = findViewById(R.id.bLogin);
        tvGoToRegister  = findViewById(R.id.tvGoToRegister);

        // Listener : Action au clic sur le bouton "Sign In"
        bLogin.setOnClickListener(v -> attemptLogin());

        // Navigation : Vers l'écran d'inscription
        tvGoToRegister.setOnClickListener(v ->
            startActivity(new Intent(LoginActivity.this, Register.class))
        );
    }

    private void attemptLogin() {
        // Lecture des saisies utilisateur
        String email    = etLoginEmail.getText().toString().trim();
        String password = etLoginPassword.getText().toString().trim();

        // VALIDATION LOCALE : Vérifie que l'utilisateur a rempli les champs
        if (TextUtils.isEmpty(email)) {
            etLoginEmail.setError("Email requis");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            etLoginPassword.setError("Mot de passe requis");
            return;
        }

        // Désactive le bouton pour empêcher les clics multiples pendant l'appel réseau
        bLogin.setEnabled(false);

        // Création de l'objet de requête (formulaire JSON)
        LoginRequest request = new LoginRequest(email, password);

        // APPEL API : On demande à Retrofit d'appeler le endpoint 'login'
        ApiClient.getApiService().login(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                bLogin.setEnabled(true); // Réactive le bouton
       
                // Vérifie si le serveur a renvoyé un succès (Code 200)
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse body = response.body();

                    // Debug : Affiche les infos dans Logcat (onglet en bas d'Android Studio)
                    Log.d("LOGIN_SUCCESS", "Token: " + body.getToken());
                    Log.d("LOGIN_SUCCESS", "Username: " + body.getUsername());

                    // SAUVEGARDE : Stocke le token, le nom et l'ID dans les SharedPreferences via SessionManager
                    sessionManager.saveToken(body.getToken());
                    sessionManager.saveUsername(body.getUsername());
                    sessionManager.saveUserId(body.getId());

                    Toast.makeText(LoginActivity.this, "Connexion réussie !", Toast.LENGTH_SHORT).show();
                    goToMain(); // Navigue vers le menu principal
                } else {
                    // Erreur 401 ou 404 (Mauvais identifiants)
                    Toast.makeText(LoginActivity.this, "Email ou mot de passe incorrect", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                bLogin.setEnabled(true);
                // Erreur technique (Serveur éteint, pas d'internet, mauvaise IP)
                Toast.makeText(LoginActivity.this, "Erreur réseau : " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * goToMain() : Change d'écran vers MainActivity.
     * Utilise des "Flags" pour vider l'historique et empêcher le retour au login.
     */
    private void goToMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        // Efface l'historique : L'utilisateur ne peut pas faire "Retour" pour revenir au Login
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish(); // Ferme définitivement cette activité
    }
}
