package com.example.geotrails.regist_and_login;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.geotrails.Entities.LoginUtil;
import com.example.geotrails.R;
import com.example.geotrails.network.MyTaskParams;
import com.example.geotrails.network.RestTask;
import com.example.geotrails.profile.UserProfileActivity;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.example.geotrails.utils.TimerTask;
import com.google.gson.*;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_page);

        TextView registButton = findViewById(R.id.ifNoAccount);
        registButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent myIntent = new Intent(v.getContext(), RegisterActivity.class);
                startActivity(myIntent);
            }
        });

        TextView recoverPwd = findViewById(R.id.pwdForgot);
        recoverPwd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent myIntent = new Intent(v.getContext(), RecoverPwdActivity.class);
                startActivity(myIntent);
            }
        });

        final Button logintButton = findViewById(R.id.loginButton);
        logintButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                //blocks button for 3 seconds
                TimerTask.blockButton(logintButton, 3000);
                EditText user = findViewById(R.id.userBox);
                EditText pwd = findViewById(R.id.pwdBox);
                String username = user.getText().toString();
                String password = pwd.getText().toString();
                LoginUtil loginData = new LoginUtil(username, password);

                if (loginData.isValid()) {
                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
                    headers.add("User-Agent", "android");

                    MyTaskParams params = new MyTaskParams("/rest/user", HttpMethod.PUT, "", loginData, headers);

                    try {
                        ResponseEntity r = new RestTask().execute(params).get();

                        if (r.getStatusCode().value() == 200) {
                            String token = r.getHeaders().get("Authorization").get(0);
                            SharedPreferences preferences = MainActivity.this.getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
                            preferences.edit().putString("TOKEN", token).commit();
                            Log.d("TOKEN", token);
                            String str = token.split("\\.")[1];
                            Log.d("TOKEN", str);
                            Log.d("TOKEN", new String(Base64.decode(str, Base64.DEFAULT), StandardCharsets.UTF_8));

                            Toast.makeText(MainActivity.this, String.format("Logged in successfully as: %s", loginData.getUsername()), Toast.LENGTH_SHORT).show();
                            Intent myIntent = new Intent(view.getContext(), UserProfileActivity.class);
                            myIntent.putExtra("username", loginData.getUsername());
                            startActivityForResult(myIntent, 0);
                        } else {
                            JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                            Toast.makeText(MainActivity.this, String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
                        }
                    } catch (ExecutionException | InterruptedException e) {
                        Log.e("Exception", e.toString());
                    }
                } else {
                    Toast.makeText(MainActivity.this, "Empty field", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}