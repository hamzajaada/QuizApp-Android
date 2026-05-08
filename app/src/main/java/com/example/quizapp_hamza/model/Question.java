package com.example.quizapp_hamza.model;

import java.util.List;

public class Question {
    private String _id;
    private String text;
    private List<String> options;
    private String correct_answer;
    private String theme;
    private String difficulty;

    public String getId() { return _id; }
    public String getText() { return text; }
    public List<String> getOptions() { return options; }
    public String getCorrectAnswer() { return correct_answer; }
    public String getTheme() { return theme; }
    public String getDifficulty() { return difficulty; }
}
