package com.example.quizapp_hamza.network;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * ApiClient : Cette classe gère la configuration de Retrofit.
 * Elle utilise le "Pattern Singleton" pour s'assurer qu'une seule instance 
 * de Retrofit est créée pour toute l'application.
 */
public class ApiClient {

    // L'adresse IP spéciale 10.0.2.2 permet à l'émulateur d'accéder au localhost de ton PC (ton API Node.js)
    private static final String BASE_URL = "http://10.0.2.2:5000/";

    private static Retrofit retrofit = null;

    /**
     * getClient() : Crée ou retourne l'instance existante de Retrofit.
     */
    public static Retrofit getClient() {
        if (retrofit == null) {
            // L'intercepteur de logs = un espion qui écoute toutes les conversations. 
            // Level.BODY = affiche TOUT (URL, headers, JSON envoyé et reçu) dans Logcat.
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            okhttp3.Interceptor authInterceptor = new okhttp3.Interceptor() {
                @Override
                public okhttp3.Response intercept(Chain chain) throws java.io.IOException {
                    okhttp3.Request original = chain.request();
                    okhttp3.Request.Builder requestBuilder = original.newBuilder();
                    
                    if (com.example.quizapp_hamza.App.getContext() != null) {
                        com.example.quizapp_hamza.utils.SessionManager sm = new com.example.quizapp_hamza.utils.SessionManager(com.example.quizapp_hamza.App.getContext());
                        String token = sm.getToken();
                        if (token != null && !token.isEmpty()) {
                            requestBuilder.header("Authorization", "Bearer " + token);
                        }
                    }
                    return chain.proceed(requestBuilder.build());
                }
            };

            // OkHttpClient est le moteur qui exécute les requêtes réseau
            OkHttpClient httpClient = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .addInterceptor(authInterceptor)
                    .build();

            // Construction de l'objet Retrofit avec la configuration
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(httpClient)
                    .addConverterFactory(GsonConverterFactory.create()) // Traducteur JSON <-> Java
                    .build();
        }
        return retrofit;
    }

    /**
     * getApiService() : Raccourci pour obtenir l'interface ApiService sans répéter de code.
     */
    public static ApiService getApiService() {
        return getClient().create(ApiService.class);
    }
}
