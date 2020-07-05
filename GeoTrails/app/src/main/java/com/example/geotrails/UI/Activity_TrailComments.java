package com.example.geotrails.UI;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.AbsListView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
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
import com.squareup.picasso.Picasso;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.text.AttributedCharacterIterator;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.Date;

public class Activity_TrailComments extends AppCompatActivity {

    RecyclerView recyclerView;
    LinearLayoutManager manager;
    Adapter_TrailComments adapter;

    boolean isScrolling = false;
    int currentItems, totalItems, scrollOutItems;

    private int totalPages;

    private int pageNum = 0;
    private Long pathID;
    private Gson g;

    private String retrievedToken;
    private String username;
    private String profilePicture;

    private ArrayList<TrailComment> comments;

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.trail_comment_section);

        g = new Gson();
        comments = new ArrayList<TrailComment>();

        if (getIntent().hasExtra("trail"))
            pathID = g.fromJson(getIntent().getStringExtra("trail"), Trail.class).getId();
        else
            Toast.makeText(this, "No data", Toast.LENGTH_SHORT).show();

        SharedPreferences sharedPref = Activity_TrailComments.this.getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        retrievedToken = sharedPref.getString("TOKEN", "");
        username = sharedPref.getString("USER", "");
        profilePicture = sharedPref.getString("PICTURE", "");

        ImageView profilePicView = findViewById(R.id.profilePicture);
        if(profilePicture == "")
            profilePicView.setImageDrawable(this.getDrawable(R.drawable.ic_account_circle_black_24dp));
        else
            Picasso.get().load(profilePicture).into(profilePicView);

        recyclerView = findViewById(R.id.trail_comments_recyclerView);
        manager = new LinearLayoutManager(this);

        getCommentsList();

        adapter = new Adapter_TrailComments(this, comments, pathID, username);
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(manager);
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if (newState == AbsListView.OnScrollListener.SCROLL_STATE_TOUCH_SCROLL) {
                    isScrolling = true;
                }
            }

            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                currentItems = manager.getChildCount();
                totalItems = manager.getItemCount();
                scrollOutItems = manager.findFirstCompletelyVisibleItemPosition();

                if (isScrolling && (currentItems + scrollOutItems == totalItems)) {
                    if (pageNum == totalPages)
                        Toast.makeText(Activity_TrailComments.this, "Todos os comentarios carregados", Toast.LENGTH_LONG).show();
                    else {
                        Toast.makeText(Activity_TrailComments.this, "A carregar mais comentarios", Toast.LENGTH_LONG).show();
                        isScrolling = false;
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                getCommentsList();
                                adapter.notifyDataSetChanged();
                            }
                        }, 1000);
                    }
                }
            }
        });

        postComment();
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public void getCommentsList() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");

        headers.add("Authorization", retrievedToken);
        String pathEncoded = Base64.getUrlEncoder().encodeToString(pathID.toString().getBytes());

        MyTaskParams params = new MyTaskParams("/rest/path/comment/all", HttpMethod.GET, String.format("?by=path&value=%s&page=%d&order=instant", pathEncoded, pageNum++), headers, TrailCommentList.class);
        try {
            ResponseEntity<TrailCommentList> r = new RestTask<TrailCommentList>().execute(params).get();

            if (r.getStatusCode().value() == 200) {

                TrailCommentList restComments = r.getBody();
                totalPages = (int) restComments.getTotalPages();

                for (TrailComment comment : restComments.getContents())
                    comments.add(comment);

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
        ImageView tv = findViewById(R.id.post_comment);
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

                Date date = new Date();
                String dateString = String.valueOf(date.getTime());

                TrailComment comment = new TrailComment(-1L, pathID, username, tv2.getText().toString(), dateString, null);

                MyTaskParams params = new MyTaskParams("/rest/path/comment", HttpMethod.POST, "", comment, headers, Void.class);

                try {
                    ResponseEntity<Void> r = new RestTask<Void>().execute(params).get();

                    if (r.getStatusCode().value() == 200) {
                        tv2.getText().clear();
                        comments.add(comment);
                        adapter.notifyDataSetChanged();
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