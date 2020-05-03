package com.example.geotrails.regist_and_login;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.geotrails.R;

public class UserProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.user_profile_page);
        TextView username = (TextView) findViewById(R.id.username);
        String arg = getIntent().getStringExtra("username");
        username.setText(arg);
    }
}

