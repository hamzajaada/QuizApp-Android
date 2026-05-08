package com.example.quizapp_hamza.model;

/**
 * Modèle pour une entrée du classement.
 * L'API retourne user et theme comme des objets imbriqués :
 * { "user": {"_id":"...", "username":"admin"}, "theme": {"_id":"...", "name":"Science"}, ... }
 */
public class LeaderboardEntry {
    private UserInfo user;
    private ThemeInfo theme;
    private String difficulty;
    private int score;
    private int total;

    // Getter qui retourne le username depuis l'objet imbriqué
    public String getUsername() {
        return user != null ? user.username : "Joueur";
    }

    // Getter qui retourne le nom du thème depuis l'objet imbriqué
    public String getThemeName() {
        return theme != null ? theme.name : "";
    }

    public String getDifficulty() { return difficulty; }
    public int getScore() { return score; }
    public int getTotal() { return total; }

    /** Objet imbriqué "user" */
    public static class UserInfo {
        private String _id;
        private String username;
    }

    /** Objet imbriqué "theme" */
    public static class ThemeInfo {
        private String _id;
        private String name;
    }
}
