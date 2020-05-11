package com.example.geotrails.UI;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.geotrails.R;
import com.example.geotrails.Utils.Trail;
import com.google.gson.Gson;

public class Trail_Details_Activity extends AppCompatActivity {

    ImageView img;
    TextView titleText, descriptionText;
    String titleData, descriptionData;
    int imgData;
    Gson g;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_details);

        this.g = new Gson();

        img = findViewById(R.id.detail_img);
        titleText = findViewById(R.id.detail_title);
        descriptionText = findViewById(R.id.detail_description);

        getData();
        setData();
    }

    private void getData() {
        if(getIntent().hasExtra("trail") && getIntent().hasExtra("img")) {
            Trail trail = g.fromJson(getIntent().getStringExtra("trail"), Trail.class);
            titleData = trail.getTitle();
            descriptionData = trail.getDescription();
            imgData = getIntent().getIntExtra("img", 1);
        }else {
            Toast.makeText(this, "No data", Toast.LENGTH_SHORT).show();
        }
    }

    private void setData() {
        titleText.setText(titleData);
        descriptionText.setText(descriptionData);
        img.setImageResource(imgData);
    }
}
