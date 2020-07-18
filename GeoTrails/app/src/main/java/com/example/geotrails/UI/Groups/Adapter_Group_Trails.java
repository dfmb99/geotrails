package com.example.geotrails.UI.Groups;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.RestTask;
import com.example.geotrails.R;
import com.example.geotrails.UI.Trails.Activity_TrailDetails;
import com.example.geotrails.Utils.Group.GroupDTO;
import com.example.geotrails.Utils.Trail;
import com.google.gson.Gson;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class Adapter_Group_Trails extends RecyclerView.Adapter<Adapter_Group_Trails.MyViewHolder> {

    Map<Long, String> trails;
    Context context;

    SharedPreferences sharedPref;
    String actualUser, retrievedToken;
    GroupDTO group;

    Gson g = new Gson();

    public Adapter_Group_Trails(Context context, Map<Long, String> trails) {
        this.context = context;
        this.trails = trails;
    }

    @NonNull
    @Override
    public Adapter_Group_Trails.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        sharedPref = context.getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        actualUser = sharedPref.getString("USER", "");
        retrievedToken = sharedPref.getString("TOKEN", "");
        group = g.fromJson(sharedPref.getString("GROUP", ""), GroupDTO.class);

        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.geo_group_trail_row, parent, false);
        return new Adapter_Group_Trails.MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        List keys = new ArrayList(trails.keySet());
        List values = new ArrayList(trails.values());
        holder.name.setText(String.valueOf(values.get(position)));

        holder.mainlayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, Activity_TrailDetails.class);
                intent.putExtra("trail", g.toJson(getTrail((Long) keys.get(position))));
                context.startActivity(intent);
            }
        });

        holder.delete_trail.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onClick(View view) {
                if(deleteTrail((Long) keys.get(position))) {
                    trails.remove(keys.get(position));
                    notifyDataSetChanged();
                    Toast.makeText(context,R.string.trail_rmv_sucess,Toast.LENGTH_SHORT).show();
                }else
                    Toast.makeText(context,R.string.trail_rmv_err,Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return trails.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        TextView name;
        ImageView delete_trail;
        ConstraintLayout mainlayout;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.title_g);
            delete_trail = itemView.findViewById(R.id.title_delete);
            delete_trail.setVisibility(View.VISIBLE);
            mainlayout = itemView.findViewById(R.id.mainPageLayout_g);
        }
    }

    private Trail getTrail(Long trailId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);

        try {

            MyTaskParams params = new MyTaskParams("/rest/path/" + trailId, HttpMethod.GET, "", headers, Trail.class);

            ResponseEntity<Trail> r = new RestTask<Trail>().execute(params).get();

            if (r.getStatusCode().value() == 200)
                return r.getBody();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private boolean deleteTrail(Long id) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);


        MyTaskParams params = new MyTaskParams("/rest/group/path/" + group.getId() + "/", HttpMethod.DELETE, String.valueOf(id), headers, Void.class);
        try {
            ResponseEntity<Integer> r = new RestTask<Integer>().execute(params).get();
            if (r.getStatusCode().value() == 200)
                return true;
        } catch (Exception e) {
            Log.e("Exception", e.toString());
        }
        return false;
    }
}
