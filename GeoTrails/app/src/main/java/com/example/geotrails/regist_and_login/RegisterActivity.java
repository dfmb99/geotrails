package com.example.geotrails.regist_and_login;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.geotrails.R;

public class RegisterActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.register_data_page);

        Button nxtButton = findViewById(R.id.nextButton);

        nxtButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                EditText nameBox = findViewById(R.id.nameBox);
                String name = nameBox.getText().toString();
                EditText userBox = findViewById(R.id.userBox);
                String username = userBox.getText().toString();
                EditText emailBox = findViewById(R.id.emailBox);
                String email = emailBox.getText().toString();
                EditText pwdBox = findViewById(R.id.pwdBox);
                String pwd = pwdBox.getText().toString();
                EditText confirmPwdBox = findViewById(R.id.pwdBox2);
                String confirm = confirmPwdBox.getText().toString();

                if (name.isEmpty() || username.isEmpty() || email.isEmpty() || pwd.isEmpty() || confirm.isEmpty()) {
                    Toast.makeText(RegisterActivity.this, "Error: Some required fields are empty\n", Toast.LENGTH_SHORT).show();
                } else if (!pwd.equals(confirm)) {
                    Toast.makeText(RegisterActivity.this, "Error: Passwords don't match\n", Toast.LENGTH_SHORT).show();
                } else if (isPwdValid(pwd)) {
                    Toast.makeText(RegisterActivity.this, "Error: password doesn't meet the minimum requirements\n", Toast.LENGTH_SHORT).show();
                } else {
                    Intent myIntent = new Intent(v.getContext(), CompleteRegistActivity.class);
                    myIntent.putExtra("username", username);
                    startActivityForResult(myIntent, 0);
                }
            }

            private boolean isPwdValid(String pwd) {
                return pwd.length() >= 6;
            }

        });

    }

}
