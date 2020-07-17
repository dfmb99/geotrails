package com.example.geotrails.UI.Groups;

import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.Nullable;

import android.content.Context;;
import android.os.Build;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.geotrails.R;
import com.example.geotrails.Utils.Group.GroupDTO;
import com.google.gson.Gson;

public class Fragment_GeoGroup_Quizes extends Fragment {
    View mView;
    RecyclerView recyclerView;
    LinearLayoutManager manager;
    Adapter_Group_Quizes adapter;
    Gson g = new Gson();

    @RequiresApi(api = Build.VERSION_CODES.O)
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mView = inflater.inflate(R.layout.geo_group_list, container, false);

        SharedPreferences sharedPref = getActivity().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        String groupStr = sharedPref.getString("GROUP", "");
        GroupDTO group = g.fromJson(groupStr, GroupDTO.class);

        recyclerView = mView.findViewById(R.id.group_recyclerView);
        manager = new LinearLayoutManager(getActivity());

        adapter = new Adapter_Group_Quizes(getActivity(), group.getQuizzes());
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(manager);
        recyclerView.addItemDecoration(new DividerItemDecoration(recyclerView.getContext(), DividerItemDecoration.VERTICAL));

        return mView;
    }
}


