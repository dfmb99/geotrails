package com.example.geotrails.UI.Groups;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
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

import androidx.annotation.Nullable;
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

import java.util.Base64;
import java.util.Collections;
import java.util.List;

public class Fragment_GeoGroups_Titles extends Fragment {
    Menu action;
    View mView;
    RecyclerView recyclerView;
    LinearLayoutManager manager;
    Adapter_Group_Titles adapter;
    Gson g = new Gson();
    GroupDTO group;
    SharedPreferences sharedPref;
    String retrievedToken;
    List<String> titles;

    @RequiresApi(api = Build.VERSION_CODES.O)
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sharedPref = getActivity().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        retrievedToken = sharedPref.getString("TOKEN", "");
        group = g.fromJson(sharedPref.getString("GROUP", ""), GroupDTO.class);

        setHasOptionsMenu(true);
        mView = inflater.inflate(R.layout.geo_group_list, container, false);

        SharedPreferences sharedPref = getActivity().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        String groupStr = sharedPref.getString("GROUP", "");
        GroupDTO group = g.fromJson(groupStr, GroupDTO.class);

        recyclerView = mView.findViewById(R.id.group_recyclerView);
        manager = new LinearLayoutManager(getActivity());

        titles = group.getTitles();

        adapter = new Adapter_Group_Titles(getActivity(), titles);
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

        View view  = getActivity().getLayoutInflater().inflate(R.layout.dialog_add_title, null);
        dialog.setContentView(view);

        EditText titleText = view.findViewById(R.id.title);
        TextView confirm = view.findViewById(R.id.confirm_title);

        confirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                addTitle(titleText.getText().toString());
            }
        });

        dialog.show();
    }

    private void addTitle(String title) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);


        MyTaskParams params = new MyTaskParams("/rest/group/title/" + group.getId() + "/", HttpMethod.PUT, title, headers, Void.class);
        try {
            ResponseEntity<Integer> r = new RestTask<Integer>().execute(params).get();

            if (r.getStatusCode().value() == 200) {
                titles.add(title);
                adapter.notifyDataSetChanged();
                Toast.makeText(getActivity(), "Tópico adicionado com sucesso", Toast.LENGTH_SHORT).show();
            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                if (!obj.isJsonNull())
                    Toast.makeText(getActivity(), String.format(getString(R.string.errorMessage), obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("Exception", e.toString());
        }
    }
}