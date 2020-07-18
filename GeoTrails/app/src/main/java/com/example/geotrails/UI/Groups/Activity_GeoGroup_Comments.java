package com.example.geotrails.UI.Groups;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.geotrails.R;

public class Activity_GeoGroup_Comments extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.geo_group_list);
        getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new Fragment_GeoGroups_Trails()).commit();
    }
}
