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
import android.view.inputmethod.InputMethodManager;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;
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
    Adapter_Group_Quizes adapter;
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

        adapter = new Adapter_Group_Quizes(getActivity(), group.getQuizzes());
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(manager);

        return mView;
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.group_forum_menu, menu);
        super.onCreateOptionsMenu(menu, inflater);
        action = menu;
        action.findItem(R.id.menu_title_add).setVisible(false);
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        InputMethodManager imm = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
        switch (item.getItemId()) {
            case R.id.menu_title_add:

            default:
                return super.onOptionsItemSelected(item);
        }
    }
}