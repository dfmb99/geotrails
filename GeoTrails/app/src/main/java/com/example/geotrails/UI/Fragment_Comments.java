package com.example.geotrails.UI;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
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

import java.util.Collections;

public class Fragment_Comments extends Fragment {
    private View mView;
    private RecyclerView recyclerView;
    private TrailComment comments[];
    private int counter = 0;
    private int pageNum = 0;

    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mView = inflater.inflate(R.layout.trail_comment_section, container, false);
        recyclerView = mView.findViewById(R.id.trail_comments_recyclerView);

        //getCommentsList();
        return mView;
    }

    public void getCommentsList() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");

        SharedPreferences sharedPref = getActivity().getSharedPreferences(
                "GeoTrails", Context.MODE_PRIVATE);
        String retrievedToken = sharedPref.getString("TOKEN", ""); //second parameter default value.

        headers.add("Authorization", retrievedToken);
        MyTaskParams params = new MyTaskParams("/rest/comment/all", HttpMethod.GET, "?page="+pageNum, headers, TrailCommentList.class);
        try {
            ResponseEntity<TrailCommentList> r = new RestTask<TrailCommentList>().execute(params).get();

            if (r.getStatusCode().value() == 200) {

                TrailCommentList comments = r.getBody();
                pageNum++;

                this.comments = new TrailComment[comments.getContents().length];
                for(TrailComment comment: comments.getContents())
                    this.comments[counter++] = comment;

                //RecyclerViewAdapter myAdapter = new RecyclerViewAdapter(this, this.comments, img);
                //recyclerView.setAdapter(myAdapter);
                //recyclerView.setLayoutManager(new LinearLayoutManager(this));

            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                if(!obj.isJsonNull())
                    Toast.makeText(getActivity(), String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("Exception", e.toString());
            System.exit(1);
        }

    }
}
