package com.example.geotrails.UI.Groups;

import android.content.Context;
import android.content.SharedPreferences;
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
import com.example.geotrails.Utils.Group.GroupDTO;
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

public class Fragment_GeoGroups_List extends Fragment {

    SharedPreferences sharedPref;
    private String retrievedToken;
    private String username;

    View mView;
    RecyclerView recyclerView;
    LinearLayoutManager manager;
    Adapter_Group adapter;
    Gson g = new Gson();

    boolean isScrolling;
    int currentItems, totalItems, scrollOutItems;

    private int totalPages;
    private int pageNum;

    private ArrayList<GroupDTO> groups;

    @RequiresApi(api = Build.VERSION_CODES.O)
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        pageNum = 0;
        mView = inflater.inflate(R.layout.geo_group_list, container, false);

        groups = new ArrayList<>();

        sharedPref = getActivity().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        retrievedToken = sharedPref.getString("TOKEN", ""); //second parameter default value.
        username = sharedPref.getString("USER", "");

        recyclerView = mView.findViewById(R.id.group_recyclerView);
        manager = new LinearLayoutManager(getActivity());

        adapter = new Adapter_Group(getActivity(), groups);
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(manager);
        recyclerView.addItemDecoration(new DividerItemDecoration(recyclerView.getContext(), DividerItemDecoration.VERTICAL));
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

        refreshListener();
        getGroupsList();
        return mView;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public void getGroupsList() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);

        String actualUser = Base64.getUrlEncoder().encodeToString(username.getBytes());

        MyTaskParams params = new MyTaskParams("/rest/group/all/" + actualUser, HttpMethod.GET, "", headers, GroupDTO[].class);

        try {
            ResponseEntity<GroupDTO[]> r = new RestTask<GroupDTO[]>().execute(params).get();

            if (r.getStatusCode().value() == 200) {
                GroupDTO[] groupsList = r.getBody();
                for (GroupDTO group : groupsList)
                    this.groups.add(group);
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

    private void refreshListener() {
        SwipeRefreshLayout pullToRefresh = mView.findViewById(R.id.pullToRefresh);
        pullToRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onRefresh() {
                pageNum = 0;
                groups.clear();
                getGroupsList();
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
