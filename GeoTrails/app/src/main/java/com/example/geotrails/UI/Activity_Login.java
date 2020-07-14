package com.example.geotrails.UI;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.RestTask;
import com.example.geotrails.R;
import com.example.geotrails.Utils.LoginUtil;
import com.example.geotrails.Utils.TimerTask;
import com.facebook.AccessToken;
import com.facebook.CallbackManager;
import com.facebook.FacebookCallback;
import com.facebook.FacebookException;
import com.facebook.GraphRequest;
import com.facebook.GraphResponse;
import com.facebook.login.LoginResult;
import com.facebook.login.widget.LoginButton;
import com.google.android.gms.auth.api.Auth;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.auth.api.signin.GoogleSignInResult;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.SignInButton;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.tasks.Task;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;

public class Activity_Login extends AppCompatActivity implements GoogleApiClient.OnConnectionFailedListener {

    private static final int GOOGLE_SIGN_IN = 1;
    private static final int FACEBOOK_SIGN_IN = 2;

    String emailValue;
    GoogleSignInClient mGoogleSignInClient;
    CallbackManager callbackManager;

    private long backPressedTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        SharedPreferences sharedPref = getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        String actualUser = sharedPref.getString("USER", "");

        if (actualUser != "") {
            Intent myIntent = new Intent(this, Activity_MainPage.class);
            startActivity(myIntent);
        }

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        callbackManager = CallbackManager.Factory.create();

        super.onCreate(savedInstanceState);
        setContentView(R.layout.login);
        eventListeners();
    }

    private void eventListeners() {
        TextView registButton = findViewById(R.id.ifNoAccount);
        TextView recoverPwd = findViewById(R.id.pwdForgot);

        final Button loginButton = findViewById(R.id.loginButton);

        SignInButton googleButton = findViewById(R.id.googleButton);
        final LoginButton facebookButton = findViewById(R.id.facebookButton);

        facebookButton.setPermissions(Arrays
                .asList("email", "public_profile"));

        registButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent myIntent = new Intent(v.getContext(), Activity_Regist.class);
                startActivity(myIntent);
            }
        });

        recoverPwd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder dialog = new AlertDialog.Builder(Activity_Login.this);
                dialog.setTitle("Enter your username to reset your password.");

                View mView = getLayoutInflater().inflate(R.layout.dialog_pwd_forgot, null);

                final EditText emailBoxValue = mView.findViewById(R.id.emailBox);

                dialog.setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                    @RequiresApi(api = Build.VERSION_CODES.O)
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        emailValue = emailBoxValue.getText().toString();

                        if (emailValue.isEmpty()) {
                            Toast.makeText(Activity_Login.this, "Error: Some required fields are empty\n", Toast.LENGTH_SHORT).show();
                        }
                        sendEmail(emailValue);
                    }
                });
                dialog.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.cancel();
                    }
                });
                dialog.setView(mView);
                dialog.show();
            }
        });

        loginButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                ProgressBar loading = findViewById(R.id.progress_circular);
                loading.setVisibility(View.VISIBLE);
                //Login button invisible
                loginButton.setVisibility(View.INVISIBLE);
                //blocks button for 3 seconds
                TimerTask.blockButton(loginButton, 3000);

                EditText user = findViewById(R.id.userBox);
                EditText pwd = findViewById(R.id.pwdBox);
                String username = user.getText().toString().trim();
                String password = pwd.getText().toString();
                LoginUtil loginData = new LoginUtil(username, password);

                if (loginData.isValid()) {
                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
                    headers.add("User-Agent", "android");

                    MyTaskParams params = new MyTaskParams("/rest/user", HttpMethod.PUT, "", loginData, headers, String.class);

                    try {
                        ResponseEntity<String> r = new RestTask<String>().execute(params).get();
                        loading.setVisibility(View.INVISIBLE);
                        loginButton.setVisibility(View.VISIBLE);
                        if (r.getStatusCode().value() == 200) {
                            String token = r.getHeaders().get("Authorization").get(0);

                            SharedPreferences preferences = Activity_Login.this.getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
                            preferences.edit().putString("TOKEN", token).commit();
                            preferences.edit().putString("USER", loginData.getUsername()).commit();
                            preferences.edit().putString("PHOTO", r.getBody()).commit();

                            Toast.makeText(Activity_Login.this, String.format("Logged in successfully as: %s", loginData.getUsername()), Toast.LENGTH_SHORT).show();

                            Intent myIntent = new Intent(view.getContext(), Activity_MainPage.class);
                            startActivityForResult(myIntent, 0);
                        } else if (r.getBody() != null) {
                            JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                            Toast.makeText(Activity_Login.this, String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
                        } else
                            Toast.makeText(Activity_Login.this, String.format("Error: %s", r.getStatusCode()), Toast.LENGTH_SHORT).show();

                    } catch (ExecutionException | InterruptedException e) {
                        Log.e("Exception", e.toString());
                    }
                } else {
                    Toast.makeText(Activity_Login.this, "Empty field", Toast.LENGTH_SHORT).show();
                    loading.setVisibility(View.INVISIBLE);
                    loginButton.setVisibility(View.VISIBLE);
                }
            }
        });

        googleButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent signInIntent = mGoogleSignInClient.getSignInIntent();
                startActivityForResult(signInIntent, GOOGLE_SIGN_IN);
            }
        });

        facebookButton.registerCallback(callbackManager, new FacebookCallback<LoginResult>() {
            @Override
            public void onSuccess(LoginResult loginResult) {

                final AccessToken authToken = loginResult.getAccessToken();

                GraphRequest request = GraphRequest.newMeRequest(authToken, new GraphRequest.GraphJSONObjectCallback() {
                    @Override
                    public void onCompleted(JSONObject object, GraphResponse response) {
                        Map<String, String> facebookSignIn = new HashMap<>();
                        int index = 0;
                        try {

                            String name = object.getString("first_name" + " " + object.getString("last_name"));
                            String email = object.getString("email");
                            String id = object.getString("id");
                            index = email.indexOf('@');
                            String username = object.getString("email").substring(0, index);
                            String photo = "https://graph.facebook.com/" + id + "picture?return_ssl_resources=1";

                            facebookSignIn.put("name", name);
                            facebookSignIn.put("username", username);
                            facebookSignIn.put("email", email);
                            facebookSignIn.put("photo", photo);
                            facebookSignIn.put("id", id);
                            facebookSignIn.put("type", "facebook");

                            HttpHeaders headers = new HttpHeaders();
                            headers.setContentType(MediaType.APPLICATION_JSON);
                            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
                            headers.add("User-Agent", "android");
                            headers.add("Accept-Language", "pt");

                            MyTaskParams params = new MyTaskParams("/rest/user/with", HttpMethod.POST, "", facebookSignIn, headers, Void.class);


                            ResponseEntity<Void> r = new RestTask<Void>().execute(params).get();
                            if (r.getStatusCode().value() == 200) {
                                String token = r.getHeaders().get("Authorization").get(0);

                                SharedPreferences preferences = Activity_Login.this.getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
                                preferences.edit().putString("TOKEN", token).commit();
                                preferences.edit().putString("USER", facebookSignIn.get("username")).commit();
                                Toast.makeText(Activity_Login.this, String.format("Logged in successfully as: %s", facebookSignIn.get("username")), Toast.LENGTH_SHORT).show();

                                Intent myIntent = new Intent(Activity_Login.this, Activity_MainPage.class);
                                startActivityForResult(myIntent, FACEBOOK_SIGN_IN);
                            } else {
                                Toast.makeText(Activity_Login.this, String.format("Ocorreu um erro: %s", r.getStatusCode().value()), Toast.LENGTH_SHORT).show();
                            }
                        } catch (ExecutionException | InterruptedException e) {
                            Log.e("Exception", e.toString());
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                });
                Bundle parameters = new Bundle();
                parameters.putString("fields", "first_name, last_name, email, id");
                request.setParameters(parameters);
                request.executeAsync();
            }

            @Override
            public void onCancel() {
                Log.d("CENAS", "entrou3");
                Toast.makeText(Activity_Login.this, "Login attempt canceled", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(FacebookException error) {
                Log.d("CENAS", "entrou2");
                Toast.makeText(Activity_Login.this, "Login attempt failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onBackPressed() {
        if (backPressedTime + 2000 > System.currentTimeMillis()) {
            this.finishAffinity();
        } else {
            Toast.makeText(Activity_Login.this, "Pressione novamente para sair", Toast.LENGTH_SHORT).show();
        }
        backPressedTime = System.currentTimeMillis();
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void sendEmail(String usernameValue) {

        SharedPreferences sharedPref = getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        String retrievedToken = sharedPref.getString("TOKEN", "");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);
        headers.add("Accept-Language", "pt");

        String actualUser = Base64.getUrlEncoder().encodeToString(usernameValue.getBytes());

        MyTaskParams params = new MyTaskParams("/rest/user/password/reset/" + actualUser, HttpMethod.PUT, "", headers, Void.class);

        try {
            ResponseEntity<Void> r = new RestTask<Void>().execute(params).get();

            if (r.getStatusCode().value() == 200) {
                Toast.makeText(this, "Email sent to you email address", Toast.LENGTH_SHORT).show();
            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                Toast.makeText(this, String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Log.e("ERROR", e.toString());
        }
    }

    //************************************GOOGLE LOGIN HANDLERS************************************

    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == GOOGLE_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                handleSignInResult(task);
            } catch (ApiException e) {
                e.printStackTrace();
            }
        } else if (requestCode == FACEBOOK_SIGN_IN)
            callbackManager.onActivityResult(requestCode, resultCode, data);
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void handleSignInResult(Task<GoogleSignInAccount> completedTask) throws ApiException {
        try {
            GoogleSignInAccount gsa = completedTask.getResult(ApiException.class);

            Map<String, String> googleSignIn = new HashMap<>();

            int index = gsa.getEmail().indexOf('@');
            String username = gsa.getEmail().substring(0, index);

            googleSignIn.put("username", username);
            googleSignIn.put("name", gsa.getDisplayName());
            googleSignIn.put("email", gsa.getEmail());
            if (gsa.getPhotoUrl() != null)
                googleSignIn.put("photo", gsa.getPhotoUrl().toString());
            googleSignIn.put("id", gsa.getId());
            googleSignIn.put("type", "google");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
            headers.add("User-Agent", "android");
            headers.add("Accept-Language", "pt");

            MyTaskParams params = new MyTaskParams("/rest/user/with", HttpMethod.POST, "", googleSignIn, headers, String.class);

                ResponseEntity<String> r = new RestTask<String>().execute(params).get();
                if (r.getStatusCode().value() == 200) {

                    String token = r.getHeaders().get("Authorization").get(0);

                    String user = new String(Base64.getDecoder().decode(token.split("\\.")[1].getBytes()), StandardCharsets.UTF_8);

                    Gson g = new Gson();
                    Map<String, Object> loginMap = g.fromJson(user, new TypeToken<Map<String, Object>>() {
                    }.getType());

                    SharedPreferences preferences = Activity_Login.this.getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
                    preferences.edit().putString("TOKEN", token).commit();
                    preferences.edit().putString("USER", loginMap.get("username").toString()).commit();
                    preferences.edit().putString("PHOTO", r.getBody()).commit();
                    
                    Toast.makeText(Activity_Login.this, String.format("Logged in successfully as: %s", googleSignIn.get("username")), Toast.LENGTH_SHORT).show();

                    Intent myIntent = new Intent(this, Activity_MainPage.class);
                    startActivityForResult(myIntent, 0);
                } else {
                    Toast.makeText(Activity_Login.this, String.format("Ocorreu um erro: %s", r.getStatusCode().value()), Toast.LENGTH_SHORT).show();
                }
            } catch (ExecutionException | InterruptedException e) {
                Log.e("Exception", e.toString());
            } catch (ApiException e){
            Toast.makeText(getApplicationContext(), "Sign in failed: " + e.getStatusCode()
                    , Toast.LENGTH_LONG).show();
            }
        }
}