package com.example.quizapp_hamza;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quizapp_hamza.model.Question;
import com.example.quizapp_hamza.model.ScoreRequest;
import com.example.quizapp_hamza.model.ScoreResponse;
import com.example.quizapp_hamza.network.ApiClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class QuizActivity extends AppCompatActivity {

    private TextView tvQuestionNum, tvTimer, tvQuestionText, tvScore;
    private Button bOpt1, bOpt2, bOpt3, bOpt4;
    private ProgressBar progressQuiz;


    private List<Question> questions = new ArrayList<>();
    private int currentQuestionIndex = 0;
    private int score = 0;
    private CountDownTimer timer;

    private String themeId, themeName, difficulty;

    // Liste pour stocker chaque réponse de l'utilisateur
    private List<ScoreRequest.Answer> answersList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        tvQuestionNum  = findViewById(R.id.tvQuestionNum);
        tvTimer        = findViewById(R.id.tvTimer);
        tvQuestionText = findViewById(R.id.tvQuestionText);
        tvScore        = findViewById(R.id.tvScore);
        progressQuiz   = findViewById(R.id.progressQuiz);
        bOpt1          = findViewById(R.id.bOpt1);
        bOpt2          = findViewById(R.id.bOpt2);
        bOpt3          = findViewById(R.id.bOpt3);
        bOpt4          = findViewById(R.id.bOpt4);

        themeId    = getIntent().getStringExtra("themeId");
        themeName  = getIntent().getStringExtra("themeName");
        difficulty = getIntent().getStringExtra("difficulty");

        setOptionsEnabled(false);
        tvScore.setText("0");
        fetchQuestions();
    }

    private void fetchQuestions() {
        ApiClient.getApiService().getQuestions(themeId, difficulty)
                .enqueue(new Callback<List<Question>>() {
            @Override
            public void onResponse(Call<List<Question>> call, Response<List<Question>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    questions = response.body();
                    if (questions.isEmpty()) {
                        Toast.makeText(QuizActivity.this,
                                "Aucune question disponible", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        setOptionsEnabled(true);
                        showQuestion();
                    }
                } else {
                    Toast.makeText(QuizActivity.this,
                            "Erreur chargement questions (code " + response.code() + ")",
                            Toast.LENGTH_LONG).show();
                    finish();
                }
            }

            @Override
            public void onFailure(Call<List<Question>> call, Throwable t) {
                Toast.makeText(QuizActivity.this,
                        "Erreur réseau : " + t.getMessage(), Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private void showQuestion() {
        if (currentQuestionIndex >= questions.size()) {
            endQuiz();
            return;
        }

        Question q = questions.get(currentQuestionIndex);

        int progress = (int) (((float)(currentQuestionIndex) / questions.size()) * 100);
        progressQuiz.setProgress(progress);

        tvQuestionNum.setText("Question " + (currentQuestionIndex + 1) + " / " + questions.size());
        tvQuestionText.setText(q.getText());
        tvScore.setText(String.valueOf(score));

        List<String> opts = q.getOptions();
        bOpt1.setText(opts.size() > 0 ? opts.get(0) : "");
        bOpt2.setText(opts.size() > 1 ? opts.get(1) : "");
        bOpt3.setText(opts.size() > 2 ? opts.get(2) : "");
        bOpt4.setText(opts.size() > 3 ? opts.get(3) : "");

        resetOptionButtons();

        bOpt1.setOnClickListener(v -> checkAnswer(bOpt1, q));
        bOpt2.setOnClickListener(v -> checkAnswer(bOpt2, q));
        bOpt3.setOnClickListener(v -> checkAnswer(bOpt3, q));
        bOpt4.setOnClickListener(v -> checkAnswer(bOpt4, q));

        startTimer();
    }

    private void checkAnswer(Button clickedBtn, Question question) {
        if (timer != null) timer.cancel();

        String selected = clickedBtn.getText().toString();
        String correct  = question.getCorrectAnswer();
        boolean isCorrect = selected.equals(correct);

        // Enregistrer la réponse dans la liste
        answersList.add(new ScoreRequest.Answer(
                question.getId(), selected, correct, isCorrect));

        // Feedback visuel
        if (isCorrect) {
            clickedBtn.setBackgroundResource(R.drawable.bg_option_correct);
            score++;
            tvScore.setText(String.valueOf(score));
        } else {
            clickedBtn.setBackgroundResource(R.drawable.bg_option_wrong);
            highlightCorrect(correct);
        }

        setOptionsEnabled(false);

        clickedBtn.postDelayed(() -> {
            currentQuestionIndex++;
            setOptionsEnabled(true);
            showQuestion();
        }, 700);
    }

    /** Quand le timer expire → réponse non donnée (enregistrée comme "Pas de réponse") */
    private void onTimerExpired() {
        Question q = questions.get(currentQuestionIndex);
        answersList.add(new ScoreRequest.Answer(
                q.getId(), "Pas de réponse", q.getCorrectAnswer(), false));
        currentQuestionIndex++;
        showQuestion();
    }

    private void highlightCorrect(String correct) {
        Button[] buttons = {bOpt1, bOpt2, bOpt3, bOpt4};
        for (Button b : buttons) {
            if (b.getText().toString().equals(correct)) {
                b.setBackgroundResource(R.drawable.bg_option_correct);
                break;
            }
        }
    }

    private void resetOptionButtons() {
        bOpt1.setBackgroundResource(R.drawable.bg_option_normal);
        bOpt2.setBackgroundResource(R.drawable.bg_option_normal);
        bOpt3.setBackgroundResource(R.drawable.bg_option_normal);
        bOpt4.setBackgroundResource(R.drawable.bg_option_normal);
    }

    private void startTimer() {
        if (timer != null) timer.cancel();
        tvTimer.setTextColor(getColor(R.color.timer_orange));

        timer = new CountDownTimer(30_000, 1_000) {
            @Override public void onTick(long ms) {
                long secs = ms / 1000;
                tvTimer.setText(secs + "s");
                if (secs <= 10) {
                    tvTimer.setTextColor(getColor(R.color.wrong_red));
                }
            }
            @Override public void onFinish() {
                tvTimer.setText("0s");
                onTimerExpired();
            }
        }.start();
    }

    /**
     * Fin du quiz → Sauvegarde le score via POST /scores puis navigue vers ResultActivity
     */
    private void endQuiz() {
        if (timer != null) timer.cancel();
        progressQuiz.setProgress(100);
        setOptionsEnabled(false);

        // Récupérer l'ID utilisateur
        com.example.quizapp_hamza.utils.SessionManager sessionManager = new com.example.quizapp_hamza.utils.SessionManager(this);
        String userId = sessionManager.getUserId();

        // Construire le body pour POST /scores
        ScoreRequest request = new ScoreRequest(
                userId, themeId, difficulty, score, questions.size(), answersList);

        // Appel API pour sauvegarder le score
        ApiClient.getApiService().saveScore(request).enqueue(new Callback<ScoreResponse>() {
            @Override
            public void onResponse(Call<ScoreResponse> call, Response<ScoreResponse> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(QuizActivity.this,
                            "Score sauvegardé ✓", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(QuizActivity.this,
                            "Erreur sauvegarde score (code " + response.code() + ")",
                            Toast.LENGTH_SHORT).show();
                }
                goToResult();
            }

            @Override
            public void onFailure(Call<ScoreResponse> call, Throwable t) {
                Toast.makeText(QuizActivity.this,
                        "Erreur réseau sauvegarde : " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
                goToResult(); // On va quand même au résultat
            }
        });
    }

    /** Navigue vers l'écran de résultat */
    private void goToResult() {
        Intent intent = new Intent(QuizActivity.this, ResultActivity.class);
        intent.putExtra("score", score);
        intent.putExtra("total", questions.size());
        intent.putExtra("themeId", themeId);
        intent.putExtra("themeName", themeName);
        intent.putExtra("difficulty", difficulty);
        startActivity(intent);
        finish();
    }

    private void setOptionsEnabled(boolean enabled) {
        bOpt1.setEnabled(enabled);
        bOpt2.setEnabled(enabled);
        bOpt3.setEnabled(enabled);
        bOpt4.setEnabled(enabled);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) timer.cancel();
    }
}
