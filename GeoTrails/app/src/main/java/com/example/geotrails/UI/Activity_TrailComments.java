package com.example.geotrails.UI;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.RestTask;
import com.example.geotrails.R;
import com.example.geotrails.Utils.Trail;
import com.example.geotrails.Utils.TrailComment;
import com.example.geotrails.Utils.TrailCommentList;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;

public class Activity_TrailComments extends AppCompatActivity {

    Adapter_TrailComments commentsRecyclerView;
    private RecyclerView recyclerView;
    ProgressBar progressBar;

    private int totalPages;

    private int pageNum = 0;
    private Long pathID;
    private Gson g;

    private String retrievedToken;
    private String username;

    private TrailComment comments[];
    private int counter = 0;

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.trail_comment_section);

        g = new Gson();

        if (getIntent().hasExtra("trail"))
            pathID = g.fromJson(getIntent().getStringExtra("trail"), Trail.class).getId();
        else
            Toast.makeText(this, "No data", Toast.LENGTH_SHORT).show();

        SharedPreferences sharedPref = Activity_TrailComments.this.getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        retrievedToken = sharedPref.getString("TOKEN", ""); //second parameter default value.
        username = sharedPref.getString("USER", "");

        recyclerView = findViewById(R.id.trail_comments_recyclerView);

        getCommentsList();

        commentsRecyclerView = new Adapter_TrailComments(this, Arrays.asList(comments), pathID, username);
        recyclerView.setAdapter(commentsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        postComment();
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void updateInterface(ArrayList<TrailComment> comments) {
        commentsRecyclerView.add(comments);
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public void getCommentsList() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");

        headers.add("Authorization", retrievedToken);
        String pathEncoded = Base64.getUrlEncoder().encodeToString(pathID.toString().getBytes());

        MyTaskParams params = new MyTaskParams("/rest/path/comment/all", HttpMethod.GET, String.format("?by=path&value=%s&page=%d&order=instant", pathEncoded, pageNum), headers, TrailCommentList.class);
        try {
            ResponseEntity<TrailCommentList> r = new RestTask<TrailCommentList>().execute(params).get();

            if (r.getStatusCode().value() == 200) {

                TrailCommentList restComments = r.getBody();
                totalPages = (int) restComments.getTotalPages();

                comments = new TrailComment[restComments.getContents().length];
                Log.d("CENAS", String.valueOf(comments.length));
                for (TrailComment comment : restComments.getContents())
                    comments[counter++] = comment;

            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                if (!obj.isJsonNull())
                    Toast.makeText(Activity_TrailComments.this, String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("Exception", e.toString());
            System.exit(1);
        }
    }

    public void postComment() {
        TextView tv = findViewById(R.id.post_comment);
        tv.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onClick(View v) {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
                headers.add("User-Agent", "android");

                headers.add("Authorization", retrievedToken);

                EditText tv2 = findViewById(R.id.add_comment);

                TrailComment comment = new TrailComment(-1L, pathID, username, tv2.getText().toString(), null);

                MyTaskParams params = new MyTaskParams("/rest/path/comment", HttpMethod.POST, "", comment, headers, Void.class);

                try {
                    ResponseEntity<Void> r = new RestTask<Void>().execute(params).get();

                    if (r.getStatusCode().value() == 200) {
                        tv2.getText().clear();
                    } else {
                        JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                        if (!obj.isJsonNull())
                            Toast.makeText(Activity_TrailComments.this, String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Log.e("Exception", e.toString());
                    System.exit(1);
                }
            }
        });
    }
}