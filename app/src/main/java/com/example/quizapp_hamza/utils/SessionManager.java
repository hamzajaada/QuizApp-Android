package com.example.quizapp_hamza.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * SessionManager : Utilise SharedPreferences pour stocker des données simples (Token, Username)
 * de manière permanente dans le téléphone, même si on ferme l'application.
 */
public class SessionManager {

    private static final String PREF_NAME  = "QuizAppSession"; // Nom du fichier de stockage interne XML
    private static final String KEY_TOKEN    = "token";       // Clé pour stocker le Token JWT
    private static final String KEY_USERNAME = "username";    // Clé pour stocker le nom de l'utilisateur
    private static final String KEY_USER_ID  = "userId";     // Clé pour stocker l'ID de l'utilisateur

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        // Initialisation du fichier de préférences en mode privé (seule cette app peut lire)
        prefs  = context.getApplicationContext()
                        .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    // Sauvegarde le Token reçu du serveur après login/register réussi
    public void saveToken(String token) {
        editor.putString(KEY_TOKEN, token);
        editor.apply(); // Sauvegarde asynchrone (ne bloque pas l'écran)
    }

    // Récupère le Token pour les futurs appels API (Milestone 2)
    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    // Sauvegarde le nom pour l'afficher sur le message de bienvenue du menu
    public void saveUsername(String username) {
        editor.putString(KEY_USERNAME, username);
        editor.apply();
    }

    public String getUsername() {
        return prefs.getString(KEY_USERNAME, null);
    }

    // Sauvegarde l'ID de l'utilisateur connecté
    public void saveUserId(String userId) {
        editor.putString(KEY_USER_ID, userId);
        editor.apply();
    }

    // Récupère l'ID de l'utilisateur connecté
    public String getUserId() {
        return prefs.getString(KEY_USER_ID, null);
    }

    /**
     * isLoggedIn() : Retourne true si un token existe (utilisateur déjà connecté).
     * Utilisé pour sauter l'écran de Login au démarrage.
     */
    public boolean isLoggedIn() {
        String token = getToken();
        return token != null && !token.isEmpty();
    }

    /**
     * logout() : Supprime toutes les données sauvegardées (Token, Username).
     * Appelé quand on clique sur le bouton "Déconnexion".
     */
    public void logout() {
        editor.clear();
        editor.apply();
    }
}
