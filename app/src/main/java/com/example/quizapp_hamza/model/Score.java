package com.example.quizapp_hamza.model;

/**
 * Modèle pour l'historique des scores.
 * L'API retourne theme comme un objet imbriqué :
 * { "theme": {"_id":"...", "name":"Science"}, ... }
 */
public class Score {
    private String _id;
    private int score;
    private int total;
    private ThemeInfo theme;
    private String difficulty;
    private String createdAt;

    public String getId() { return _id; }
    public int getScore() { return score; }
    public int getTotal() { return total; }
    public String getDifficulty() { return difficulty; }
    public String getCreatedAt() { return createdAt; }

    // Getter qui retourne le nom du thème depuis l'objet imbriqué
    public String getThemeName() {
        return theme != null ? theme.name : "";
    }

    /** Objet imbriqué "theme" */
    public static class ThemeInfo {
        private String _id;
        private String name;
    }
}
