package com.example.geotrails.UI;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.RestTask;
import com.example.geotrails.R;
import com.example.geotrails.Utils.Trail;
import com.example.geotrails.Utils.TrailList;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.Map;

public class Fragment_MyTrails extends Fragment {

    private static final String DOWNLOADED_MAPS = "DOWNLOADED_MAPS";

    SharedPreferences sharedPref;
    private String retrievedToken;
    private String username;

    View mView;
    RecyclerView recyclerView;
    LinearLayoutManager manager;
    Adapter_Trails adapter;
    Gson g = new Gson();

    boolean isScrolling;
    int currentItems, totalItems, scrollOutItems;

    private int totalPages;
    private int pageNum;

    private ArrayList<Trail> trails;

    @RequiresApi(api = Build.VERSION_CODES.O)
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        pageNum = 0;
        mView = inflater.inflate(R.layout.main_page, container, false);

        trails = new ArrayList<Trail>();

        sharedPref = getActivity().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        retrievedToken = sharedPref.getString("TOKEN", ""); //second parameter default value.
        username = sharedPref.getString("USER", "");

        recyclerView = mView.findViewById(R.id.main_page_recyclerView);
        manager = new LinearLayoutManager(getActivity());

        adapter = new Adapter_Trails(getActivity(), trails);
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
                                getTrailsList();
                                adapter.notifyDataSetChanged();
                            }
                        }, 500);
                    }
                }
            }
        });

        refreshListener();
        getTrails();
        return mView;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void getTrails() {
        if (isInternetConnected())
            getTrailsList();
        else
            getOfflineTrails();
    }

    private void getOfflineTrails() {
        String downloadedMapString = sharedPref.getString(DOWNLOADED_MAPS, "");
        Map<Long, Trail> downloadedMap = g.fromJson(downloadedMapString, new TypeToken<Map<Long, Trail>>() {
        }.getType());
        for (Trail trail : downloadedMap.values())
            if (trail.getOwner().equals(username))
                trails.add(trail);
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

        MyTaskParams params = new MyTaskParams("/rest/path/all", HttpMethod.GET, String.format("?by=owner&value=%s&page=%s", userEncoded, pageNum++), headers, TrailList.class);
        try {
            ResponseEntity<TrailList> r = new RestTask<TrailList>().execute(params).get();

            if (r.getStatusCode().value() == 200) {

                TrailList trails = r.getBody();
                totalPages = (int) trails.getTotalPages();

                for (Trail trail : trails.getContents())
                    this.trails.add(trail);

            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                if (!obj.isJsonNull())
                    Toast.makeText(getActivity(), String.format(getString(R.string.errorMessage), obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("Exception", e.toString());
            System.exit(1);
        }
    }

    public boolean isInternetConnected() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getActivity().getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE).getState() == NetworkInfo.State.CONNECTED ||
                connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI).getState() == NetworkInfo.State.CONNECTED)
            return true;
        return false;
    }

    private void refreshListener() {
        SwipeRefreshLayout pullToRefresh = mView.findViewById(R.id.pullToRefresh);
        pullToRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onRefresh() {
                pageNum = 0;
                trails.clear();
                getTrails();
                new Handler().postDelayed(new Runnable() {
                    public void run() {
                        adapter.notifyDataSetChanged();
                        pullToRefresh.setRefreshing(false);
                    }
                }, 2000);
            }
        });
    }
}