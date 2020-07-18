package com.example.geotrails.UI.Groups;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.RestTask;
import com.example.geotrails.R;
import com.example.geotrails.Utils.Group.GroupDTO;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.Collections;

public class Fragment_GeoGroup_main extends Fragment {

    View mView;
    SharedPreferences sharedPref;
    String userName;
    String retrievedToken;

    @RequiresApi(api = Build.VERSION_CODES.O)
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sharedPref = getActivity().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        userName = sharedPref.getString("USER", "");
        retrievedToken = sharedPref.getString("TOKEN", "");
        if (isInternetConnected()) {
            mView = inflater.inflate(R.layout.geo_group_main, container, false);
            eventListeners();
        } else
            recursoIndisponivel();

        return mView;
    }

    private void eventListeners() {
        Button create_group = mView.findViewById(R.id.create_group);
        Button my_group = mView.findViewById(R.id.my_groups);

        my_group.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getFragmentManager().beginTransaction().replace(R.id.fragment_container, new Fragment_GeoGroups_List()).commit();
            }
        });

        create_group.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialog dialog = new Dialog(getActivity());
                dialog.setCancelable(true);

                View view = getActivity().getLayoutInflater().inflate(R.layout.dialog_add_group, null);
                dialog.setContentView(view);

                EditText groupName = view.findViewById(R.id.group);
                TextView confirm = view.findViewById(R.id.confirm_group);

                confirm.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        GroupDTO group = new GroupDTO(groupName.getText().toString(), userName);
                        createGroup(group);
                        dialog.dismiss();
                    }
                });

                dialog.show();
            }
        });
    }

    private void createGroup(GroupDTO group) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);


        MyTaskParams params = new MyTaskParams("/rest/group/", HttpMethod.POST, "", group, headers, Long.class);
        try {
            ResponseEntity<Long> r = new RestTask<Long>().execute(params).get();

            if (r.getStatusCode().value() == 200) {
                Toast.makeText(getActivity(), R.string.group_add_sucess, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getActivity(), R.string.group_add_err, Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("Exception", e.toString());
        }
    }

    public boolean isInternetConnected() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getActivity().getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE).getState() == NetworkInfo.State.CONNECTED ||
                connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI).getState() == NetworkInfo.State.CONNECTED)
            return true;
        return false;
    }

    private void recursoIndisponivel() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(getContext());
        builder.setTitle(getString(R.string.recursoIndisponivel))
                .setMessage(getString(R.string.mensagemRecursoIndisponivel))
                .setPositiveButton(getString(R.string.understand), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                    }
                })
                .create().show();
    }

}