package com.example.geotrails.UI.Groups;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.RestTask;
import com.example.geotrails.R;
import com.example.geotrails.UI.Trails.Adapter_Trails;
import com.example.geotrails.Utils.GeoGroup;
import com.example.geotrails.Utils.GeoGroupsList;
import com.example.geotrails.Utils.Trail;
import com.example.geotrails.Utils.TrailList;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;

public class Activity_GeoGroups_List extends AppCompatActivity {

    SharedPreferences sharedPref;
    String username = null;
    String retrievedToken = null;

    View mview;

    View mView;
    RecyclerView recyclerView;
    LinearLayoutManager manager;
    Adapter_Group adapter;
    Gson g = new Gson();

    boolean isScrolling;
    int currentItems, totalItems, scrollOutItems;

    private int totalPages;
    private int pageNum;

    private ArrayList<GeoGroup> groups;

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        pageNum = 0;
        mView = getLayoutInflater().inflate(R.layout.geo_group_list, null);
        groups = new ArrayList<>();

        sharedPref = getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        retrievedToken = sharedPref.getString("TOKEN", ""); //second parameter default value.
        username = sharedPref.getString("USER", "");

        recyclerView = mView.findViewById(R.id.main_page_recyclerView);
        manager = new LinearLayoutManager(this);
        adapter = new Adapter_Group(this, groups);

        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(manager);
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                isScrolling = true;
            }

            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                currentItems = manager.getChildCount();
                totalItems = manager.getItemCount();
                scrollOutItems = manager.findFirstCompletelyVisibleItemPosition();

                if (isScrolling && (currentItems + scrollOutItems == totalItems)) {
                    if (pageNum != totalPages) {
                        isScrolling = false;
                        new Handler().postDelayed(new Runnable() {
                            @RequiresApi(api = Build.VERSION_CODES.O)
                            @Override
                            public void run() {
                                getGroupsList();
                                adapter.notifyDataSetChanged();
                            }
                        }, 500);
                    }
                }
            }
        });

        getGroupsList();
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public void getGroupsList() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");

        headers.add("Authorization", retrievedToken);

        String userEncoded = Base64.getUrlEncoder().encodeToString(username.getBytes());

        MyTaskParams params = new MyTaskParams("/rest/groups/all", HttpMethod.GET, String.format("?by=owner&value=%s&page=%s", userEncoded, pageNum++), headers, GeoGroupsList.class);
        try {
            ResponseEntity<GeoGroupsList> r = new RestTask<GeoGroupsList>().execute(params).get();

            if (r.getStatusCode().value() == 200) {

                GeoGroupsList groupsRest = r.getBody();
                totalPages = (int) groupsRest.getTotalPages();

                for (GeoGroup group : groupsRest.getContents())
                    this.groups.add(group);

            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                if (!obj.isJsonNull())
                    Toast.makeText(this, String.format(getString(R.string.errorMessage), obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("Exception", e.toString());
            System.exit(1);
        }
    }

}
