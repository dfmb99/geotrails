package com.example.geotrails.UI;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.geotrails.Utils.LoginUtil;
import com.example.geotrails.R;
import com.example.geotrails.Utils.TimerTask;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login);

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

        final Button loginButton = findViewById(R.id.loginButton);
        loginButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                //blocks button for 3 seconds
                TimerTask.blockButton(loginButton, 3000);
                EditText user = findViewById(R.id.userBox);
                EditText pwd = findViewById(R.id.pwdBox);
                String username = user.getText().toString();
                String password = pwd.getText().toString();
                LoginUtil loginData = new LoginUtil(username, password);

                Intent myIntent = new Intent(view.getContext(), MainPage.class);
                startActivityForResult(myIntent, 0);

                /**
                if (loginData.isValid()) {
                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
                    headers.add("User-Agent", "android");

                    MyTaskParams params = new MyTaskParams("/rest/user", HttpMethod.PUT, "", loginData, headers, Void.class);

                    try {
                        ResponseEntity<Void> r = new RestTask<Void>().execute(params).get();

                        if (r.getStatusCode().value() == 200) {
                            String token = r.getHeaders().get("Authorization").get(0);
                            SharedPreferences preferences = MainActivity.this.getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);

                            preferences.edit().putString("TOKEN", token).commit();

                            Toast.makeText(MainActivity.this, String.format("Logged in successfully as: %s", loginData.getUsername()), Toast.LENGTH_SHORT).show();
                            Intent myIntent = new Intent(view.getContext(), DefaultActivity.class);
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
                }*/
            }
        });
    }
}