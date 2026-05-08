package com.example.quizapp_hamza.network;

import com.example.quizapp_hamza.model.AuthResponse;
import com.example.quizapp_hamza.model.LeaderboardEntry;
import com.example.quizapp_hamza.model.LoginRequest;
import com.example.quizapp_hamza.model.Question;
import com.example.quizapp_hamza.model.RegisterRequest;
import com.example.quizapp_hamza.model.Score;
import com.example.quizapp_hamza.model.ScoreRequest;
import com.example.quizapp_hamza.model.ScoreResponse;
import com.example.quizapp_hamza.model.Theme;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface ApiService {

    @POST("auth/register")
    Call<AuthResponse> register(@Body RegisterRequest body);

    @POST("auth/login")
    Call<AuthResponse> login(@Body LoginRequest body);

    @GET("admin/api/themes")
    Call<List<Theme>> getThemes();

    @GET("questions")
    Call<List<Question>> getQuestions(
            @Query("theme") String themeId,
            @Query("difficulty") String difficulty
    );

    @POST("scores")
    Call<ScoreResponse> saveScore(@Body ScoreRequest body);

    @GET("scores/history")
    Call<List<Score>> getHistory(@Query("userId") String userId);

    @GET("scores/leaderboard")
    Call<List<LeaderboardEntry>> getLeaderboard();
}
