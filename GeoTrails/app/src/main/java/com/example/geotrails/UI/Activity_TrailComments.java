package com.example.geotrails.UI;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.RestTask;
import com.example.geotrails.R;
import com.example.geotrails.Utils.TrailComment;
import com.example.geotrails.Utils.TrailCommentList;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.Base64;
import java.util.Collections;

public class Activity_TrailComments extends AppCompatActivity {

    private static final int PHOTO_REQUEST = 1;

    long initStamp;
    private View mView;
    private RecyclerView recyclerView;
    private TrailComment comments[];
    private int counter = 0;
    private int pageNum = 0;
    private Long pathID;

    public Activity_TrailComments(Long pathID, int pageNum) {
        this.pathID = pathID;
        this.pageNum = pageNum;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mView = inflater.inflate(R.layout.trail_comment_section, container, false);
        recyclerView = mView.findViewById(R.id.trail_comments_recyclerView);
        initStamp = System.currentTimeMillis();
        getCommentsList();
        postComment();
        return mView;
    }

    public void postComment() {
        TextView tv = mView.findViewById(R.id.post_comment);
        tv.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onClick(View v) {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
                headers.add("User-Agent", "android");

                SharedPreferences sharedPref = Activity_TrailComments.this.getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
                String retrievedToken = sharedPref.getString("TOKEN", ""); //second parameter default value.
                String username = sharedPref.getString("USER", "");

                headers.add("Authorization", retrievedToken);

                EditText tv2 = mView.findViewById(R.id.add_comment);

                TrailComment comment = new TrailComment(-1L, pathID, username, tv2.getText().toString(), null);

                MyTaskParams params = new MyTaskParams("/rest/path/comment", HttpMethod.POST, "", comment, headers, Void.class);

                try {
                    ResponseEntity<Void> r = new RestTask<Void>().execute(params).get();

                    if (r.getStatusCode().value() == 200) {
                        Toast.makeText(Activity_TrailComments.this, "Comment added with success!", Toast.LENGTH_SHORT).show();
                        InputMethodManager imm = (InputMethodManager) Activity_TrailComments.this.getSystemService(Context.INPUT_METHOD_SERVICE);
                        imm.hideSoftInputFromWindow(getView().getWindowToken(), 0);
                        getFragmentManager().beginTransaction().replace(R.id.trailDetails_fragment_container, new Activity_TrailComments(pathID, pageNum)).commit();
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



    @RequiresApi(api = Build.VERSION_CODES.O)
    public void getCommentsList() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");

        SharedPreferences sharedPref = Activity_TrailComments.this.getSharedPreferences(
                "GeoTrails", Context.MODE_PRIVATE);
        String retrievedToken = sharedPref.getString("TOKEN", ""); //second parameter default value.
        String username = sharedPref.getString("USER", "");

        headers.add("Authorization", retrievedToken);
        String pathEncoded = Base64.getUrlEncoder().encodeToString(pathID.toString().getBytes());

        MyTaskParams params = new MyTaskParams("/rest/path/comment/all", HttpMethod.GET, String.format("?by=path&value=%s&page=%d&order=instant", pathEncoded, pageNum), headers, TrailCommentList.class);
        try {
            ResponseEntity<TrailCommentList> r = new RestTask<TrailCommentList>().execute(params).get();

            if (r.getStatusCode().value() == 200) {

                final TrailCommentList comments = r.getBody();

                this.comments = new TrailComment[comments.getContents().length];
                for (TrailComment comment : comments.getContents())
                    this.comments[counter++] = comment;

                TrailCommentsRecyclerView myAdapter = new TrailCommentsRecyclerView(Activity_TrailComments.this, this.comments, pathID, username);
                recyclerView.setAdapter(myAdapter);
                recyclerView.setLayoutManager(new LinearLayoutManager(Activity_TrailComments.this));
                recyclerView.addItemDecoration(new DividerItemDecoration(recyclerView.getContext(), DividerItemDecoration.VERTICAL));
                // event that triggers when last comment is displayed and user want to see more comments
                recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
                    @Override
                    public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                        super.onScrollStateChanged(recyclerView, newState);
                        if (!recyclerView.canScrollVertically(1)) {
                            if (pageNum + 1 < comments.getTotalPages()) {
                                recyclerView.clearOnScrollListeners();
                                pageNum++;
                                Toast.makeText(Activity_TrailComments.this, String.format("Loading more comments Page %d/%d", pageNum, (int) comments.getTotalPages() - 1), Toast.LENGTH_LONG).show();
                                getFragmentManager().beginTransaction().replace(R.id.trailDetails_fragment_container, new Activity_TrailComments(pathID, pageNum)).commit();
                            } else if (comments.getTotalPages() > 1 && System.currentTimeMillis() > initStamp + 2000L) {
                                recyclerView.clearOnScrollListeners();
                                Toast.makeText(Activity_TrailComments.this, "All comments loaded", Toast.LENGTH_LONG).show();
                                getFragmentManager().beginTransaction().replace(R.id.trailDetails_fragment_container, new Activity_TrailComments(pathID, 0)).commit();
                            }
                        }
                    }
                });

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
}