package com.example.geotrails.UI.Groups;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.geotrails.R;
import com.example.geotrails.UI.Activity_Meteorology;
import com.example.geotrails.Utils.Group.GroupDTO;
import com.google.gson.Gson;
import com.squareup.picasso.Picasso;

public class Activity_GeoGroup extends AppCompatActivity {

    SharedPreferences sharedPref;
    String username = null;
    String retrievedToken = null;

    Gson g;
    GroupDTO group = null;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.g = new Gson();
        setContentView(R.layout.geo_group);
        sharedPref = this.getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        username = sharedPref.getString("USER", "");
        String groupPref = sharedPref.getString("GROUP", "");

        if (getIntent().hasExtra("group")) {
            String grp = getIntent().getStringExtra("group");
            sharedPref.edit().putString("GROUP", grp).commit();
            group = g.fromJson(grp, GroupDTO.class);
            initializeGroup();
            eventListeners();
        } else if (groupPref != "") {
            group = g.fromJson(groupPref, GroupDTO.class);
            initializeGroup();
            eventListeners();
        } else
            Toast.makeText(this, getString(R.string.noData), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    private void eventListeners() {
        Button forum = findViewById(R.id.forumButton);
        Button trails = findViewById(R.id.grouptrails);
        Button quizes = findViewById(R.id.quizes);
        ImageView shareButton = findViewById(R.id.shareGroup);

        if (username.equals(group.getOwner()))
            shareButton.setVisibility(View.VISIBLE);
        else
            shareButton.setVisibility(View.INVISIBLE);

        forum.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent myIntent = new Intent(v.getContext(), Activity_GeoGroups_Forum.class);
                startActivity(myIntent);
            }
        });

        trails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent myIntent = new Intent(v.getContext(), Activity_GeoGroup_Trails.class);
                startActivity(myIntent);
            }
        });

        quizes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent myIntent = new Intent(v.getContext(), Activity_GeoGroups_Quizes.class);
                startActivity(myIntent);
            }
        });

        shareButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent sendIntent = new Intent();
                sendIntent.setAction(Intent.ACTION_SEND);
                sendIntent.putExtra(Intent.EXTRA_TEXT, getString(R.string.groupLink, group.getId().toString(), username));
                sendIntent.setType("text/plain");
                startActivity(sendIntent);
            }
        });
    }

    private void initializeGroup() {
        TextView name = findViewById(R.id.geoGroupName);
        TextView participants = findViewById(R.id.participantes);
        ImageView photo = findViewById(R.id.geoGroupPhoto);

        name.setText(group.getName());
        String participantsStr = getString(R.string.participantsText);
        for (int i = 0; i < 2 && i < group.getUsers().size(); i++) {
            participantsStr += group.getUsers().get(i) + ", ";
        }

        if (group.getUsers().size() > 2)
            participantsStr += "...";
        else
            participantsStr = participantsStr.substring(0, participantsStr.length() - 2);

        participants.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String particiants = "";
                for (String user : group.getUsers())
                    particiants += String.format(user + "\n");

                AlertDialog.Builder builder = new AlertDialog.Builder(Activity_GeoGroup.this);
                builder.setTitle(getString(R.string.participants))
                        .setMessage(particiants)
                        .create().show();
            }
        });
        participants.setText(participantsStr);

    }

}