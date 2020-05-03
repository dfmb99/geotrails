package com.example.geotrails.regist_and_login;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.example.geotrails.R;
import com.example.geotrails.profile.UserProfileActivity;

public class CompleteRegistActivity extends Activity {

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.complete_regist);

        Button complete = findViewById(R.id.completeButton);
        TextView skip = findViewById(R.id.skipButton);
        final String arg = getIntent().getStringExtra("username");

        complete.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Intent myIntent = new Intent(v.getContext(), UserProfileActivity.class);
                myIntent.putExtra("username", arg);
                startActivityForResult(myIntent, 0);
            }
        });

        skip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent myIntent = new Intent(v.getContext(), UserProfileActivity.class);
                myIntent.putExtra("username", arg);
                startActivityForResult(myIntent, 0);
            }
        });
    }
}
