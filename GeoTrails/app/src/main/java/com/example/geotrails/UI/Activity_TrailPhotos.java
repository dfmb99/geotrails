package com.example.geotrails.UI;

import android.os.Bundle;
import android.util.Log;
import android.widget.GridView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.ViewPager;

import com.example.geotrails.R;
import com.example.geotrails.Utils.ViewPagerAdapter;

import java.util.List;

public class Activity_TrailPhotos extends AppCompatActivity {

    List<String> imageUrls;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.trail_photos);

        imageUrls = (List<String>) getIntent().getSerializableExtra("trailPhotos");

        ViewPager viewPager = findViewById(R.id.view_pager);
        ViewPagerAdapter adapter = new ViewPagerAdapter(this, imageUrls);
        viewPager.setAdapter(adapter);
    }
}
