package com.example.geotrails.regist_and_login;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.geotrails.R;
import com.example.geotrails.regist_and_login.RecoverPwdActivity;
import com.example.geotrails.regist_and_login.RegisterActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_page);

        TextView registButton = findViewById(R.id.ifNoAccount);
        registButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v){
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

        TextView logintButton = findViewById(R.id.loginButton);
        logintButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                EditText user = findViewById(R.id.userBox);
                String username = user.getText().toString();
                if (username.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Error: Empty username", Toast.LENGTH_SHORT).show();
                } else {
                    //logged in successfully
                    Toast.makeText(MainActivity.this, String.format("Logged in as: %s", username), Toast.LENGTH_SHORT).show();
                    Intent myIntent = new Intent(view.getContext(), UserProfileActivity.class);
                    myIntent.putExtra("username", username);
                    startActivityForResult(myIntent, 0);
                }
            }
        });

    }
}
