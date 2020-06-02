package com.example.geotrails.UI;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.geotrails.Utils.UserUtil;
import com.example.geotrails.R;

public class Activity_Regist extends Activity {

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
                    Toast.makeText(Activity_Regist.this, "Error: Some required fields are empty\n", Toast.LENGTH_SHORT).show();
                } else if (!pwd.equals(confirm)) {
                    Toast.makeText(Activity_Regist.this, "Error: Passwords don't match\n", Toast.LENGTH_SHORT).show();
                } else if (!isValid(pwd)) {
                    Toast.makeText(Activity_Regist.this, "Error: password must have at least:\n.Six or more characters\n.One or more uppercase characters\n.One or more lowercase characters\n.One or more numbers", Toast.LENGTH_SHORT).show();
                } else {
                    UserUtil newProfile = new UserUtil(username, name, email, pwd);

                    Intent myIntent = new Intent(v.getContext(), Activity_CompleteRegist.class);
                    myIntent.putExtra("newProfile", newProfile);
                    startActivityForResult(myIntent, 0);
                }
            }

            public boolean isValid(String password) {
                if (password.length() < 6) return false;
                int maisculas = 0;
                int minusculas = 0;
                int numeros = 0;
                for (int i = 0; i < password.length(); i++) {
                    char ch = password.charAt(i);
                    if (ch >= '0' && ch <= '9') numeros++;
                    else if (ch >= 'A' && ch <= 'Z') maisculas++;
                    else if (ch >= 'a' && ch <= 'z') minusculas++;
                }
                return (maisculas > 0 && minusculas > 0 && numeros > 0);
            }
        });
    }
}
