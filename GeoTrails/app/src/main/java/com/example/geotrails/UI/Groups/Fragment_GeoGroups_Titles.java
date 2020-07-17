package com.example.geotrails.UI.Groups;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.geotrails.R;
import com.example.geotrails.Utils.Group.GroupDTO;
import com.google.gson.Gson;

public class Fragment_GeoGroups_Titles extends Fragment {
    Menu action;
    View mView;
    RecyclerView recyclerView;
    LinearLayoutManager manager;
    Adapter_Group_Titles adapter;
    Gson g = new Gson();

    @RequiresApi(api = Build.VERSION_CODES.O)
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
        mView = inflater.inflate(R.layout.geo_group_list, container, false);

        SharedPreferences sharedPref = getActivity().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        String groupStr = sharedPref.getString("GROUP", "");
        GroupDTO group = g.fromJson(groupStr, GroupDTO.class);

        recyclerView = mView.findViewById(R.id.group_recyclerView);
        manager = new LinearLayoutManager(getActivity());

        adapter = new Adapter_Group_Titles(getActivity(), group.getTitles());
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(manager);
        recyclerView.addItemDecoration(new DividerItemDecoration(recyclerView.getContext(), DividerItemDecoration.VERTICAL));

        return mView;
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.group_forum_menu, menu);
        action = menu;
        action.findItem(R.id.menu_title_add).setVisible(true);
        super.onCreateOptionsMenu(menu, inflater);
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case R.id.menu_title_add:
                Toast.makeText(getActivity(), "Adicionar title", Toast.LENGTH_SHORT).show();
                break;
            default:
                return super.onOptionsItemSelected(item);
        }
        return false;
    }
}