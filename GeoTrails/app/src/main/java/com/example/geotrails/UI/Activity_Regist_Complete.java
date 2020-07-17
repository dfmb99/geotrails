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
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.RequiresApi;

import com.example.geotrails.R;
import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.RestTask;
import com.example.geotrails.Utils.UserUtil;
import com.example.geotrails.Utils.TimerTask;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.Calendar;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutionException;

public class Activity_Regist_Complete extends Activity {

    private DatePickerDialog.OnDateSetListener mDateSetListener;

    UserUtil newProfile;

    TextView phoneBox;
    TextView addressBox;
    Spinner countryBox;
    Spinner cityBox;
    TextView birthDateBox;

    String phone = "";
    String city = "";
    String address = "";
    String country = "";
    String district = "";
    String birthDate = "";

    Gson g = new Gson();
    Map<String, String[]> countryFile;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.regist_complete);

        newProfile = (UserUtil) getIntent().getSerializableExtra("newProfile");

        phoneBox = findViewById(R.id.phoneBox);
        addressBox = findViewById(R.id.addressBox);
        countryBox = findViewById(R.id.countryBox);
        cityBox = findViewById(R.id.cityBox);
        birthDateBox = findViewById(R.id.dateBirthBox);

        countryBox.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadCitySpinner();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        final Button complete = findViewById(R.id.completeButton);
        final TextView skip = findViewById(R.id.skipButton);

        loadSpinners();

        complete.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            public void onClick(View v) {
                TimerTask.blockButton(complete, 3000);
                TimerTask.blockText(skip, 3000);
                readData();
                newProfile.addOptionalFields(phone, city, district, address, birthDate, null);

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
                headers.add("User-Agent", "android");
                headers.add("Accept-Language", "pt");

                MyTaskParams params = new MyTaskParams("/rest/user", HttpMethod.POST, "", newProfile, headers, Void.class);

                try {
                    ResponseEntity<Void> r = new RestTask<Void>().execute(params).get();
                    if (r.getStatusCode().value() == 200) {
                        Toast.makeText(Activity_Regist_Complete.this, String.format(getString(R.string.registoCompletado), newProfile.getUsername()), Toast.LENGTH_SHORT).show();
                        Intent myIntent = new Intent(v.getContext(), Activity_Login.class);
                        startActivity(myIntent);
                    } else {
                        JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                        Toast.makeText(Activity_Regist_Complete.this, String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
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
                readData();
                newProfile.addOptionalFields(phone, city, district, address, birthDate, null);

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
                headers.add("User-Agent", "android");
                headers.add("Accept-Language", "pt");
                MyTaskParams params = new MyTaskParams("/rest/user", HttpMethod.POST, "", newProfile, headers, Void.class);

                try {
                    ResponseEntity<Void> r = new RestTask<Void>().execute(params).get();
                    if (r.getStatusCode().value() == 200) {
                        Toast.makeText(Activity_Regist_Complete.this, String.format(getString(R.string.registoCompletado), newProfile.getUsername()), Toast.LENGTH_SHORT).show();
                        Intent myIntent = new Intent(v.getContext(), Activity_Login.class);
                        startActivity(myIntent);
                    } else {
                        JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                        Toast.makeText(Activity_Regist_Complete.this, String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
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

                DatePickerDialog dialog = new DatePickerDialog(Activity_Regist_Complete.this,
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

    private void readData() {
        phone = phoneBox.getText().toString();
        address = addressBox.getText().toString();
        country = countryBox.getSelectedItem().toString();
        city = cityBox.getSelectedItem().toString();
        birthDate = birthDateBox.getText().toString();
    }

    private void loadSpinners() {
        Type countriesType = new TypeToken<Map<String, String[]>>() {
        }.getType();

        String jsonString = null;
        try {
            InputStream is = this.getAssets().open("countries.json");

            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();

            jsonString = new String(buffer, "UTF-8");
            countryFile = g.fromJson(jsonString, countriesType);

            String[] countries = countryFile.keySet().toArray(new String[0]);
            String[] cities = {getString(R.string.chooseaCountryFirst)};

            ArrayAdapter<String> countryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, countries);
            ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, cities);

            countryBox.setAdapter(countryAdapter);
            cityBox.setAdapter(cityAdapter);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadCitySpinner() {
        String[] cities = countryFile.get(countryBox.getSelectedItem().toString());
        ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, cities);

        cityBox.setAdapter(cityAdapter);
    }
}
