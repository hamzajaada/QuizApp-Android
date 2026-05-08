package com.example.quizapp_hamza.model;

import java.util.List;

public class ScoreRequest {
    private String userId;
    private String theme;
    private String difficulty;
    private int score;
    private int total;
    private List<Answer> answers;

    public ScoreRequest(String userId, String theme, String difficulty, int score, int total, List<Answer> answers) {
        this.userId = userId;
        this.theme = theme;
        this.difficulty = difficulty;
        this.score = score;
        this.total = total;
        this.answers = answers;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    /**
     * Représente la réponse d'un utilisateur à une question.
     */
    public static class Answer {
        private String questionId;
        private String selectedAnswer;
        private String correctAnswer;
        private boolean isCorrect;

        public Answer(String questionId, String selectedAnswer, String correctAnswer, boolean isCorrect) {
            this.questionId = questionId;
            this.selectedAnswer = selectedAnswer;
            this.correctAnswer = correctAnswer;
            this.isCorrect = isCorrect;
        }
    }
}
