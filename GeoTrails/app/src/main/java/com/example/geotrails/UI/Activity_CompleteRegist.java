package com.example.geotrails.UI;

import android.app.ActionBar;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.RequiresApi;

import com.example.geotrails.R;
import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.RestTask;
import com.example.geotrails.Utils.UserUtil;
import com.example.geotrails.Utils.TimerTask;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.Calendar;
import java.util.Collections;
import java.util.concurrent.ExecutionException;

public class Activity_CompleteRegist extends Activity {

    private DatePickerDialog.OnDateSetListener mDateSetListener;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.regist_complete);

        final UserUtil newProfile = (UserUtil) getIntent().getSerializableExtra("newProfile");

        TextView phoneBox = findViewById(R.id.phoneBox);
        final String phone = phoneBox.getText().toString();
        TextView cityBox = findViewById(R.id.phoneBox);
        final String city = cityBox.getText().toString();
        TextView addressBox = findViewById(R.id.phoneBox);
        final String address = addressBox.getText().toString();
        TextView districtBox = findViewById(R.id.phoneBox);
        final String district = districtBox.getText().toString();
        TextView countryBox = findViewById(R.id.phoneBox);
        final String country = countryBox.getText().toString();
        TextView birthDateBox = findViewById(R.id.phoneBox);
        final String birthDate = birthDateBox.getText().toString();

        final Button complete = findViewById(R.id.completeButton);
        final TextView skip = findViewById(R.id.skipButton);

        complete.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            public void onClick(View v) {
                TimerTask.blockButton(complete, 3000);
                TimerTask.blockText(skip, 3000);
                newProfile.addOpcionalFields(phone, city, district, country, address, birthDate, null);
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
                headers.add("User-Agent", "android");
                headers.add("Accept-Language", "pt");

                MyTaskParams params = new MyTaskParams("/rest/user", HttpMethod.POST, "", newProfile, headers, Void.class);

                try {
                    ResponseEntity<Void> r = new RestTask<Void>().execute(params).get();
                    if (r.getStatusCode().value() == 200) {
                        Toast.makeText(Activity_CompleteRegist.this, String.format("Register successfully as: %s", newProfile.getUsername()), Toast.LENGTH_SHORT).show();
                        Intent myIntent = new Intent(v.getContext(), Fragment_Profile.class);
                        myIntent.putExtra("username", newProfile.getUsername());
                        startActivityForResult(myIntent, 0);
                    } else {
                        JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                        Toast.makeText(Activity_CompleteRegist.this, String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
                    }
                } catch (ExecutionException | InterruptedException e) {
                    Log.e("Exception", e.toString());
                }
            }
        });

        skip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TimerTask.blockButton(complete, 3000);
                TimerTask.blockText(skip, 3000);
                newProfile.addOpcionalFields(phone, city, district, country, address, birthDate, null);
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
                headers.add("User-Agent", "android");
                headers.add("Accept-Language", "pt");
                MyTaskParams params = new MyTaskParams("/rest/user", HttpMethod.POST, "", newProfile, headers, Void.class);

                try {
                    ResponseEntity<Void> r = new RestTask<Void>().execute(params).get();
                    if (r.getStatusCode().value() == 200) {
                        Toast.makeText(Activity_CompleteRegist.this, String.format("Register successfully as: %s", newProfile.getUsername()), Toast.LENGTH_SHORT).show();
                        Intent myIntent = new Intent(v.getContext(), Fragment_Profile.class);
                        myIntent.putExtra("username", newProfile.getUsername());
                        startActivityForResult(myIntent, 0);
                    } else {
                        JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                        Toast.makeText(Activity_CompleteRegist.this, String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
                    }
                } catch (ExecutionException | InterruptedException e) {
                    Log.e("Exception", e.toString());
                }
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

                DatePickerDialog dialog = new DatePickerDialog(Activity_CompleteRegist.this,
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
