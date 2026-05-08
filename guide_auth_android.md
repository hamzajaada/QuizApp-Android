# 🎓 Guide complet — Comprendre ton code Android Java
## QuizApp — Système d'authentification expliqué simplement

> 🎯 **Objectif** : Tu vas comprendre **chaque ligne** de ton code, sans jargon inutile.

---

# 📌 D'abord : Comment fonctionne une app Android ?

Imagine une app Android comme **une maison avec plusieurs pièces** :

```
🏠 App Android
├── 🚪 Pièce 1 : LoginActivity    → L'entrée de la maison (formulaire login)
├── 🚪 Pièce 2 : Register         → Le bureau d'inscription
├── 🚪 Pièce 3 : MainActivity     → Le salon (menu principal)
├── 🚪 Pièce 4 : Quiz1, Quiz2...  → Les salles de jeu
└── 🚪 Pièce 5 : Score            → Le tableau des scores
```

Chaque **pièce** = une **Activity** en Java  
Chaque Activity a :
- Un fichier **Java** (la logique = ce qui se passe)
- Un fichier **XML** (le design = ce que l'utilisateur voit)

---

# 📁 FICHIER 1 : `AndroidManifest.xml` — Le plan de la maison

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <!-- ① PERMISSION INTERNET -->
    <uses-permission android:name="android.permission.INTERNET" />
```

> 🔑 **Ligne ①** : "Donne-moi le droit d'utiliser Internet"  
> Sans ça → l'app crashe dès qu'elle essaie d'appeler l'API

```xml
    <application
        android:usesCleartextTraffic="true">
```

> 🔑 **usesCleartextTraffic** : "Autorise les connexions HTTP (non-sécurisées)"  
> Notre API locale utilise `http://` (pas `https://`) → obligatoire

```xml
        <!-- ② LAUNCHER = la première pièce qui s'ouvre -->
        <activity android:name=".LoginActivity" android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
```

> 🔑 **Ligne ②** : "Quand l'utilisateur clique sur l'icône de l'app → ouvre LoginActivity"  
> `LAUNCHER` = c'est le point d'entrée de l'app

```xml
        <!-- ③ Les autres pièces sont déclarées mais pas "publiques" -->
        <activity android:name=".MainActivity" android:exported="false" />
        <activity android:name=".Register" android:exported="false" />
        <activity android:name=".Quiz1" android:exported="false" />
        <!-- ... -->
    </application>
</manifest>
```

> 🔑 **exported="false"** : Ces pièces ne sont pas accessibles depuis d'autres apps  
> ⚠️ **TOUTE Activity doit être déclarée ici**, sinon crash au démarrage

---

# 📁 FICHIER 2 : `model/LoginRequest.java` — La fiche de connexion

```java
package com.example.quizapp_hamza.model;

public class LoginRequest {
    // ① Les données qu'on va envoyer au serveur
    private String email;
    private String password;

    // ② Constructeur : crée l'objet avec les valeurs
    public LoginRequest(String email, String password) {
        this.email    = email;     // "this.email" = la variable de la classe
        this.password = password;  // "email" tout seul = le paramètre reçu
    }

    // ③ Getters : permettre de lire les valeurs
    public String getEmail()    { return email; }
    public String getPassword() { return password; }
}
```

### 🧠 Analogie simple :
```
LoginRequest = une enveloppe qu'on envoie au serveur
┌─────────────────────────┐
│  Email:    h@test.com   │
│  Password: monpass123   │
└─────────────────────────┘
```

### Ce que Retrofit fait automatiquement :
```java
// TON CODE (simple)
new LoginRequest("h@test.com", "123456")

// CE QUE RETROFIT ENVOIE AU SERVEUR (JSON)
{ "email": "h@test.com", "password": "123456" }
```

> 💡 **`private`** : La variable n'est accessible que dans cette classe  
> 💡 **`this.`** : Fait référence à l'objet lui-même (distingue la variable de classe du paramètre)

---

# 📁 FICHIER 3 : `model/RegisterRequest.java` — La fiche d'inscription

```java
public class RegisterRequest {
    private String username;  // Nom d'utilisateur
    private String email;
    private String password;

    public RegisterRequest(String username, String email, String password) {
        this.username = username;
        this.email    = email;
        this.password = password;
    }

    public String getUsername() { return username; }
    public String getEmail()    { return email; }
    public String getPassword() { return password; }
}
```

> **Même principe** que LoginRequest, mais avec un champ `username` en plus  
> Quand on s'inscrit → on envoie `{ "username": "hamza", "email": "...", "password": "..." }`

---

# 📁 FICHIER 4 : `model/AuthResponse.java` — La réponse du serveur

```java
public class AuthResponse {
    // ① Ce que le serveur nous retourne après login/register
    private String token;     // Le "badge d'accès" (JWT)
    private String id;        // L'identifiant unique dans la base de données
    private String username;  // Le nom d'utilisateur
    private String email;

    @SerializedName("_id")    // ② Le serveur dit "_id" mais Java dit "id"
    private String id;

    // Getters
    public String getToken()    { return token; }
    public String getUsername() { return username; }
    public String getEmail()    { return email; }
}
```

### 🧠 Ce que le serveur envoie :
```json
{
  "_id":      "6abc123...",
  "username": "hamza",
  "email":    "h@test.com",
  "token":    "eyJhbGciOiJIUzI1NiJ9...",
  "isAdmin":  false
}
```

### Ce que Gson fait automatiquement :
```
JSON "token"    → Java  authResponse.getToken()    ✅
JSON "_id"      → Java  authResponse.getId()       ✅ (grâce à @SerializedName)
JSON "username" → Java  authResponse.getUsername() ✅
```

> 💡 **`@SerializedName("_id")`** : Le serveur utilise `_id` (convention MongoDB)  
> mais Java préfère `id` → l'annotation fait la correspondance

---

# 📁 FICHIER 5 : `network/ApiService.java` — Le menu de l'API

```java
public interface ApiService {

    // ① Envoyer une requête POST à l'URL "auth/register"
    @POST("auth/register")
    Call<AuthResponse> register(@Body RegisterRequest body);
    //   ↑                               ↑
    //   Retourne un AuthResponse        Corps de la requête (converti en JSON)

    // ② Envoyer une requête POST à l'URL "auth/login"
    @POST("auth/login")
    Call<AuthResponse> login(@Body LoginRequest body);
}
```

### 🧠 Analogie :
```
ApiService = le menu d'un restaurant
├── "register" → Je veux créer un compte (envoie RegisterRequest)
└── "login"    → Je veux me connecter   (envoie LoginRequest)

Le serveur prend ta commande et te retourne un AuthResponse
```

### Mots-clés importants :
| Mot | Signification |
|---|---|
| `interface` | Juste une déclaration, Retrofit génère le code réel |
| `@POST` | Type de requête HTTP (POST = envoyer des données) |
| `Call<AuthResponse>` | "Je vais recevoir un AuthResponse en retour" |
| `@Body` | "Convertis cet objet en JSON et mets-le dans la requête" |

---

# 📁 FICHIER 6 : `network/ApiClient.java` — Le téléphone pour appeler l'API

```java
public class ApiClient {

    // ① L'adresse du serveur
    // 10.0.2.2 = "mon PC" vu depuis l'émulateur Android
    private static final String BASE_URL = "http://10.0.2.2:5000/";

    // ② Une seule instance pour toute l'app (pattern Singleton)
    private static Retrofit retrofit = null;

    public static Retrofit getClient() {
        if (retrofit == null) {    // ③ Créé seulement la première fois
            
            // ④ L'intercepteur de logs : affiche les requêtes dans Logcat
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            // ⑤ Le client HTTP avec les logs activés
            OkHttpClient httpClient = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .build();

            // ⑥ Création de Retrofit
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)                        // L'adresse de base
                    .client(httpClient)                       // Le client HTTP
                    .addConverterFactory(GsonConverterFactory.create()) // JSON ↔ Java
                    .build();
        }
        return retrofit;
    }

    // ⑦ Raccourci pour obtenir directement ApiService
    public static ApiService getApiService() {
        return getClient().create(ApiService.class);
    }
}
```

### 🧠 Schéma de fonctionnement :
```
Ton app Android
      │
      │ ApiClient.getApiService().login(request)
      ▼
   Retrofit  ──── JSON ────▶  API Node.js (port 5000)
      ▲                              │
      │ ◀──── JSON ────────────────── ┘
      │ (AuthResponse)
      │
  onResponse() appelé dans ton Activity
```

### Pourquoi `10.0.2.2` ?
```
┌─────────────────────────────────────┐
│ Ton PC (Windows)                    │
│   ├── API Node.js sur port 5000     │
│   └── Émulateur Android (VM)        │
│         └── Pour atteindre le PC :  │
│             utilise 10.0.2.2:5000   │
└─────────────────────────────────────┘
```

---

# 📁 FICHIER 7 : `utils/SessionManager.java` — Le carnet de notes

```java
public class SessionManager {

    // ① Les noms du "fichier" et des "clés" de stockage
    private static final String PREF_NAME  = "QuizAppSession"; // nom du fichier
    private static final String KEY_TOKEN  = "token";          // nom de la clé
    private static final String KEY_USERNAME = "username";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    // ② Constructeur : ouvre le fichier de stockage
    public SessionManager(Context context) {
        prefs  = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit(); // ouvre le "stylo" pour écrire
    }

    // ③ Sauvegarder le token
    public void saveToken(String token) {
        editor.putString(KEY_TOKEN, token); // écrit : "token" → "eyJ..."
        editor.apply();                      // valide l'écriture
    }

    // ④ Lire le token
    public String getToken() {
        return prefs.getString(KEY_TOKEN, null); // lit "token", null si absent
    }

    // ⑤ L'utilisateur est-il connecté ?
    public boolean isLoggedIn() {
        String token = getToken();
        return token != null && !token.isEmpty(); // true si token existe
    }

    // ⑥ Déconnexion : efface tout
    public void logout() {
        editor.clear();  // efface toutes les clés
        editor.apply();
    }
}
```

### 🧠 Analogie :
```
SharedPreferences = un carnet de notes dans le téléphone
┌─────────────────────────────────────┐
│ 📓 QuizAppSession.xml               │
│   token    = "eyJhbGciOi..."        │
│   username = "hamza"                │
└─────────────────────────────────────┘
✅ Survit à la fermeture de l'app
✅ Privé à l'app (autres apps ne peuvent pas lire)
```

---

# 📁 FICHIER 8 : `activity_login.xml` — Le design de l'écran login

```xml
<LinearLayout
    android:orientation="vertical"   <!-- empile les éléments verticalement -->
    android:gravity="center">        <!-- centre tout -->

    <ImageView android:src="@drawable/logo"/>  <!-- logo de l'app -->

    <EditText
        android:id="@+id/etLoginEmail"         <!-- identifiant unique de ce champ -->
        android:hint="Email"                   <!-- texte gris quand vide -->
        android:inputType="textEmailAddress"/> <!-- clavier adapté à l'email -->

    <EditText
        android:id="@+id/etLoginPassword"
        android:hint="Password"
        android:inputType="textPassword"/>     <!-- masque les caractères avec *** -->

    <Button
        android:id="@+id/bLogin"
        android:text="Sign In"/>

    <TextView
        android:id="@+id/tvGoToRegister"
        android:text="Pas encore inscrit ? S'inscrire"/>

</LinearLayout>
```

### 🧠 Le lien Java ↔ XML :
```
XML : android:id="@+id/etLoginEmail"
Java: etLoginEmail = findViewById(R.id.etLoginEmail);
                     ↑
                     R = classe auto-générée qui contient tous les IDs
```

---

# 📁 FICHIER 9 : `LoginActivity.java` — La logique de connexion

```java
public class LoginActivity extends AppCompatActivity {

    // ① Déclaration des variables (les "pièces" de la classe)
    private EditText etLoginEmail, etLoginPassword;
    private Button   bLogin;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // ② onCreate = appelé quand l'écran s'ouvre (comme un constructeur)
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this); // "this" = cette Activity

        // ③ AUTO-LOGIN : si déjà connecté, skip le login
        if (sessionManager.isLoggedIn()) {
            goToMain(); // va directement à MainActivity
            return;     // stoppe l'exécution de onCreate
        }

        // ④ Lie ce fichier Java à son XML
        setContentView(R.layout.activity_login);

        // ⑤ Récupère les éléments du XML par leur ID
        etLoginEmail    = findViewById(R.id.etLoginEmail);
        etLoginPassword = findViewById(R.id.etLoginPassword);
        bLogin          = findViewById(R.id.bLogin);

        // ⑥ Quand on clique sur le bouton → appelle attemptLogin()
        bLogin.setOnClickListener(v -> attemptLogin());
        //                        ↑
        //                        Lambda Java 8 (raccourci pour new OnClickListener)
    }

    private void attemptLogin() {
        // ⑦ Lire ce que l'utilisateur a tapé
        String email    = etLoginEmail.getText().toString().trim();
        //                                                  ↑ .trim() enlève les espaces
        String password = etLoginPassword.getText().toString().trim();

        // ⑧ Validation LOCALE (avant d'appeler l'API)
        if (TextUtils.isEmpty(email)) {
            etLoginEmail.setError("Email requis"); // affiche une erreur rouge sous le champ
            return; // stoppe la fonction
        }
        if (TextUtils.isEmpty(password)) {
            etLoginPassword.setError("Mot de passe requis");
            return;
        }

        // ⑨ Désactiver le bouton (évite les double-clics)
        bLogin.setEnabled(false);

        // ⑩ Créer l'objet à envoyer
        LoginRequest request = new LoginRequest(email, password);

        // ⑪ APPEL API asynchrone
        ApiClient.getApiService()       // obtenir l'ApiService
                 .login(request)        // appeler la méthode login
                 .enqueue(             // lancer en arrière-plan (non-bloquant)
            new Callback<AuthResponse>() {

                // ⑫ Le serveur a répondu (200 ou 401)
                @Override
                public void onResponse(Call<AuthResponse> call,
                                       Response<AuthResponse> response) {
                    bLogin.setEnabled(true); // réactiver le bouton

                    if (response.isSuccessful() && response.body() != null) {
                        // ✅ CODE HTTP 200 → Connexion réussie
                        AuthResponse body = response.body();
                        sessionManager.saveToken(body.getToken());
                        sessionManager.saveUsername(body.getUsername());

                        Toast.makeText(LoginActivity.this,
                                "Connexion réussie !", Toast.LENGTH_SHORT).show();
                        goToMain(); // naviguer vers MainActivity
                    } else {
                        // ❌ CODE HTTP 401 → Mauvais identifiants
                        Toast.makeText(LoginActivity.this,
                                "Email ou mot de passe incorrect",
                                Toast.LENGTH_SHORT).show();
                    }
                }

                // ⑬ Pas de réponse (coupure réseau, serveur éteint...)
                @Override
                public void onFailure(Call<AuthResponse> call, Throwable t) {
                    bLogin.setEnabled(true);
                    Toast.makeText(LoginActivity.this,
                            "Erreur réseau : " + t.getMessage(),
                            Toast.LENGTH_LONG).show();
                }
            });
    }

    private void goToMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        // ⑭ Efface tout l'historique de navigation
        // Sans ça : appuyer "Retour" reviendrait au login après connexion
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish(); // ferme LoginActivity
    }
}
```

---

# 📁 FICHIER 10 : `MainActivity.java` — Le menu principal

```java
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);

        // ① GARDE DE SÉCURITÉ : pas connecté → retour au login
        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return; // stoppe tout
        }

        setContentView(R.layout.activity_main);

        // ② Afficher "Bienvenue, hamza !"
        String username = sessionManager.getUsername();
        tvWelcome.setText("Bienvenue, " + username + " !");

        // ③ Chaque bouton ouvre son quiz
        bQuiz1.setOnClickListener(v ->
            startActivity(new Intent(this, Quiz1.class))
        );
        // ... idem pour Quiz2, 3, 4, 5

        // ④ Déconnexion
        bLogout.setOnClickListener(v -> {
            sessionManager.logout();  // efface le token
            // Retour au login en effaçant l'historique
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
```

---

# 🗺️ Vue d'ensemble : Qui appelle qui ?

```
📱 App démarre
      │
      ▼
LoginActivity.onCreate()
  ├── sessionManager.isLoggedIn() ?
  │     OUI → goToMain() ──────────────────────────┐
  │     NON → affiche le formulaire                │
  │                                                 │
  └── Utilisateur clique "Sign In"                  │
        │                                           │
        ▼                                           │
    attemptLogin()                                  │
        │                                           │
        ├── Validation locale (email vide ?)        │
        │                                           │
        └── ApiClient.getApiService().login()       │
                  │                                 │
                  ▼ (requête HTTP en arrière-plan)  │
              API Node.js :5000                     │
                  │                                 │
                  ▼ (réponse JSON)                  │
              onResponse()                          │
                  ├── isSuccessful() ?              │
                  │     OUI → saveToken() ──────────┘
                  │           saveUsername()
                  │           goToMain()
                  │                │
                  │                ▼
                  │         MainActivity
                  │           ├── Quiz1
                  │           ├── Quiz2
                  │           └── Logout → LoginActivity
                  │
                  └── NON → Toast "Email incorrect"
```

---

# 🎯 Récapitulatif des concepts appris

| Concept | Exemple dans ton code |
|---|---|
| **Activity** | `LoginActivity`, `MainActivity`, `Register` |
| **Layout XML** | `activity_login.xml`, `activity_main.xml` |
| **`setContentView()`** | Lie Java à son XML |
| **`findViewById()`** | Récupère un élément du XML |
| **`setOnClickListener()`** | Écoute les clics |
| **`Intent`** | Navigation entre Activities |
| **`Toast`** | Message court à l'écran |
| **`SharedPreferences`** | Stockage persistant (token) |
| **`Retrofit`** | Appels API REST |
| **`@POST` / `@Body`** | Annotations Retrofit |
| **`enqueue()` / Callback** | Appel asynchrone (non-bloquant) |
| **`isSuccessful()`** | Vérifie si HTTP 200-299 |
| **Pattern Singleton** | `ApiClient` |
| **POJO / Model** | `LoginRequest`, `AuthResponse` |
