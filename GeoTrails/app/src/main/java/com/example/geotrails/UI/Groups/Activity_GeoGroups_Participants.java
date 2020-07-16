package com.example.geotrails.UI.Groups;

import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class Activity_GeoGroups_Participants extends AppCompatActivity {

    SharedPreferences sharedPref;
    String actualUser = null;
    String retrievedToken = null;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }
}
