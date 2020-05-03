package com.example.geotrails.regist_and_login;

import android.app.ActionBar;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.TextView;

import com.example.geotrails.R;
import com.example.geotrails.profile.UserProfileActivity;

import java.util.Calendar;

public class CompleteRegistActivity extends Activity {

    private DatePickerDialog.OnDateSetListener mDateSetListener;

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

        final TextView dateListener = findViewById(R.id.dateBirthBox);
        dateListener.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar cal = Calendar.getInstance();
                int year = cal.get(Calendar.YEAR);
                int month = cal.get(Calendar.MONTH);
                int day = cal.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog dialog = new DatePickerDialog(CompleteRegistActivity.this,
                        mDateSetListener, year, month, day);

                Window window = dialog.getWindow();
                window.setLayout(ActionBar.LayoutParams.WRAP_CONTENT, ActionBar.LayoutParams.WRAP_CONTENT);
                window.setGravity(Gravity.CENTER);

                dialog.show();
            }
        });

        mDateSetListener = new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int day) {
                month++;
                String date = day + "-" + month + "-" + year;
                dateListener.setText(date);
            }
        };
    }
}
