package com.example.geotrails;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class RegisterActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.register_data_page);

        TextView nameBox = findViewById(R.id.nameBox);
        TextView userBox = findViewById(R.id.userBox);
        TextView emailBox = findViewById(R.id.emailBox);
        TextView pwdBox = findViewById(R.id.pwdBox);
        TextView confirmPwdBox = findViewById(R.id.pwdBox2);
        Button nxtButton = findViewById(R.id.nextButton);

        if(nameBox.getText().equals("") ||
                userBox.getText().equals("") ||
                emailBox.getText().equals("") ||
                pwdBox.getText().equals("") ||
                confirmPwdBox.getText().equals(""))
        {
            nxtButton.setEnabled(false);
        }

        nxtButton.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                Intent myIntent = new Intent(v.getContext(), CompleteRegistActivity.class);
                startActivity(myIntent);
            }
        });

    }

}
