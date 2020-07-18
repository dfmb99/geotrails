package com.example.geotrails.UI.Groups;

import android.app.Dialog;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.Nullable;

import android.content.Context;;
import android.os.Build;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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

import java.util.Collections;
import java.util.Map;

public class Fragment_GeoGroups_Trails extends Fragment {
    Menu action;
    View mView;
    RecyclerView recyclerView;
    LinearLayoutManager manager;
    Adapter_Group_Trails adapter;
    Gson g = new Gson();
    GroupDTO group;
    String retrievedToken;
    Map<Long, String> trails;

    @RequiresApi(api = Build.VERSION_CODES.O)
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mView = inflater.inflate(R.layout.geo_group_list, container, false);

        setHasOptionsMenu(true);
        SharedPreferences sharedPref = getActivity().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        String groupStr = sharedPref.getString("GROUP", "");
        retrievedToken = sharedPref.getString("TOKEN", "");
        group = g.fromJson(groupStr, GroupDTO.class);

        recyclerView = mView.findViewById(R.id.group_recyclerView);
        manager = new LinearLayoutManager(getActivity());

        trails = group.getPaths();

        adapter = new Adapter_Group_Trails(getActivity(), trails);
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
                showDialog();
                break;
            default:
                return super.onOptionsItemSelected(item);
        }
        return false;
    }

    protected void showDialog(){
        Dialog dialog = new Dialog(getActivity());
        dialog.setCancelable(true);

        View view  = getActivity().getLayoutInflater().inflate(R.layout.dialog_add_path, null);
        dialog.setContentView(view);

        EditText pathName = view.findViewById(R.id.path_name);
        EditText pathID = view.findViewById(R.id.path_id);
        TextView confirm = view.findViewById(R.id.confirm_trail);

        confirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                addPath(Long.parseLong(pathID.getText().toString()), pathName.getText().toString());
            }
        });

        dialog.show();
    }

    private void addPath(Long id, String name) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);


        MyTaskParams params = new MyTaskParams("/rest/group/path/" + group.getId() + "/", HttpMethod.PUT, String.valueOf(id), headers, Void.class);
        try {
            ResponseEntity<Integer> r = new RestTask<Integer>().execute(params).get();

            if (r.getStatusCode().value() == 200) {
                trails.put(id, name);
                adapter.notifyDataSetChanged();
                Toast.makeText(getActivity(), R.string.trail_add_sucess, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getActivity(), R.string.trail_add_err, Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("Exception", e.toString());
        }
    }
}

