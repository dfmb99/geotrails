package com.example.geotrails.regist_and_login;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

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

    }
}
