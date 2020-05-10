package com.example.geotrails.UI;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.geotrails.R;

public class Trail_Details_Activity extends AppCompatActivity {

    ImageView img;
    TextView title, description;
    String data1, data2;
    int data3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_details);

        img = findViewById(R.id.detail_img);
        title = findViewById(R.id.detail_title);
        description = findViewById(R.id.detail_description);

        getData();
        setData();
    }

    private void getData() {
        if(getIntent().hasExtra("img") && getIntent().hasExtra("title") && getIntent().hasExtra("desc")) {
            data1 = getIntent().getStringExtra("title");
            data2 = getIntent().getStringExtra("desc");
            data3 = getIntent().getIntExtra("img", 1);
        }else {
            Toast.makeText(this, "No data", Toast.LENGTH_SHORT).show();
        }
    }

    private void setData() {
        title.setText(data1);
        description.setText(data2);
        img.setImageResource(data3);
    }
}
