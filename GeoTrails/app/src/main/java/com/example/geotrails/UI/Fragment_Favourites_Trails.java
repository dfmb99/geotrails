package com.example.geotrails.UI;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.RestTask;
import com.example.geotrails.R;
import com.example.geotrails.Utils.Trail;
import com.example.geotrails.Utils.TrailList;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.Base64;
import java.util.Collections;

public class Fragment_Favourites_Trails extends Fragment {

    View mView;
    RecyclerView recyclerView;
    Trail trails[];
    int counter = 0;
    int pageNum;

    public Fragment_Favourites_Trails(int pageNum) {
        this.pageNum = pageNum;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mView = inflater.inflate(R.layout.main_page, container, false);
        recyclerView = mView.findViewById(R.id.main_page_recyclerView);

        getTrailsList();
        return mView;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public void getTrailsList() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");

        SharedPreferences sharedPref = getActivity().getSharedPreferences(
                "GeoTrails", Context.MODE_PRIVATE);
        String actualUser = sharedPref.getString("USER", "");
        String retrievedToken = sharedPref.getString("TOKEN", "");//second parameter default value.

        headers.add("Authorization", retrievedToken);

        String userEncoded = Base64.getUrlEncoder().encodeToString(actualUser.getBytes());

        MyTaskParams params = new MyTaskParams("/rest/user/follow/" + userEncoded, HttpMethod.GET, String.format("?page=0&size=25", userEncoded), headers, TrailList.class);
        try {
            ResponseEntity<TrailList> r = new RestTask<TrailList>().execute(params).get();

            if (r.getStatusCode().value() == 200) {

                final TrailList trailsResp = r.getBody();

                this.trails = new Trail[trailsResp.getContents().length];
                for (Trail trail : trailsResp.getContents())
                    if (trail != null)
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
                            recyclerView.clearOnScrollListeners();
                            if (pageNum + 1 < trailsResp.getTotalPages()) {
                                pageNum++;
                                Toast.makeText(getActivity(), String.format("Loading more trails Page %d/%d", pageNum, (int) trailsResp.getTotalPages() - 1), Toast.LENGTH_LONG).show();
                                getFragmentManager().beginTransaction().replace(R.id.trailDetails_fragment_container, new Fragment_MyTrails(pageNum)).commit();
                            } else {
                                Toast.makeText(getActivity(), "All trails loaded", Toast.LENGTH_LONG).show();
                            }
                        }
                    }
                });

            } else if (r.getBody() != null) {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                Toast.makeText(getActivity(), String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            } else
                Toast.makeText(getActivity(), String.format("Error: %s", r.getStatusCode()), Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e("Exception", e.toString());
            System.exit(1);
        }

    }

}
