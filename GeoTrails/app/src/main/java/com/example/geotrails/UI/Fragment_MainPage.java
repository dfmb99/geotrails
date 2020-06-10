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
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.RestTask;
import com.example.geotrails.R;
import com.example.geotrails.Utils.Trail;
import com.example.geotrails.Utils.TrailList;
import com.example.geotrails.Utils.Weather.Sys;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.Collections;

public class Fragment_MainPage extends Fragment {
    long initStamp;
    View mView;
    RecyclerView recyclerView;
    Trail trails[];
    int counter = 0;
    int pageNum;

    public Fragment_MainPage(int pageNum) {
        this.pageNum = pageNum;
    }

    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mView = inflater.inflate(R.layout.main_page, container, false);
        recyclerView = mView.findViewById(R.id.main_page_recyclerView);
        initStamp = System.currentTimeMillis();
        getTrailsList();
        return mView;
    }

    public void getTrailsList() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");

        SharedPreferences sharedPref = getActivity().getSharedPreferences(
                "GeoTrails", Context.MODE_PRIVATE);
        String retrievedToken = sharedPref.getString("TOKEN", "");//second parameter default value.

        headers.add("Authorization", retrievedToken);
        MyTaskParams params = new MyTaskParams("/rest/path/all", HttpMethod.GET, "?page=" + pageNum, headers, TrailList.class);
        try {
            ResponseEntity<TrailList> r = new RestTask<TrailList>().execute(params).get();

            if (r.getStatusCode().value() == 200) {

                final TrailList trails = r.getBody();

                this.trails = new Trail[trails.getContents().length];
                for (Trail trail : trails.getContents())
                    this.trails[counter++] = trail;

                MainPageRecyclerView myAdapter = new MainPageRecyclerView(getActivity(), this.trails);
                recyclerView.setAdapter(myAdapter);
                recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
                recyclerView.addItemDecoration(new DividerItemDecoration(recyclerView.getContext(), DividerItemDecoration.VERTICAL));
                // event that triggers when last comment is displayed and user want to see more comments
                recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
                    @Override
                    public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                        super.onScrollStateChanged(recyclerView, newState);
                        if (!recyclerView.canScrollVertically(1)) {
                            if (pageNum + 1 < trails.getTotalPages()) {
                                recyclerView.clearOnScrollListeners();
                                pageNum++;
                                Toast.makeText(getActivity(), String.format("Loading more trails Page %d/%d", pageNum, (int) trails.getTotalPages() - 1), Toast.LENGTH_LONG).show();
                                getFragmentManager().beginTransaction().replace(R.id.fragment_container, new Fragment_MainPage(pageNum)).commit();
                            } else if (trails.getTotalPages() > 1 && System.currentTimeMillis() > initStamp + 2000L) {
                                recyclerView.clearOnScrollListeners();
                                Toast.makeText(getActivity(),  "All trails loaded", Toast.LENGTH_LONG).show();
                                getFragmentManager().beginTransaction().replace(R.id.fragment_container, new Fragment_MainPage(0)).commit();
                            }
                        }
                    }
                });

            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                if (!obj.isJsonNull())
                    Toast.makeText(getActivity(), String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("Exception", e.toString());
            System.exit(1);
        }

    }
}
