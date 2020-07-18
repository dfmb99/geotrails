package com.example.geotrails.UI.Groups;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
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
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Adapter_Group_Titles extends RecyclerView.Adapter<Adapter_Group_Titles.MyViewHolder> {

    List<String> titles;
    Context context;

    SharedPreferences sharedPref;
    String actualUser, retrievedToken;
    GroupDTO group;

    Gson g = new Gson();

    public Adapter_Group_Titles(Context context, List<String> titles) {
        this.context = context;
        if(titles != null)
            this.titles = titles;
        else
            this.titles = new ArrayList<>();
    }

    @NonNull
    @Override
    public Adapter_Group_Titles.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        sharedPref = context.getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        actualUser = sharedPref.getString("USER", "");
        retrievedToken = sharedPref.getString("TOKEN", "");
        group = g.fromJson(sharedPref.getString("GROUP", ""), GroupDTO.class);

        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.geo_group_trail_row, parent, false);
        return new Adapter_Group_Titles.MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        holder.mainlayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, Activity_GeoGroup_Comments.class);
                intent.putExtra("title", titles.get(position));
                context.startActivity(intent);
            }
        });

        holder.delete_title.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onClick(View view) {
                if(deleteTitle(titles.get(position))) {
                    titles.remove(position);
                    notifyDataSetChanged();
                    Toast.makeText(context,R.string.title_rmv_sucess,Toast.LENGTH_SHORT).show();
                }else
                    Toast.makeText(context,R.string.title_rmv_err,Toast.LENGTH_SHORT).show();
            }
        });

        holder.name.setText(titles.get(position));
    }

    @Override
    public int getItemCount() {
        return titles.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        TextView name;
        ImageView delete_title;
        ConstraintLayout mainlayout;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.title_g);
            delete_title = itemView.findViewById(R.id.title_delete);
            delete_title.setVisibility(View.VISIBLE);
            mainlayout = itemView.findViewById(R.id.mainPageLayout_g);
        }
    }

    private boolean deleteTitle(String title) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);


        MyTaskParams params = new MyTaskParams("/rest/group/title/" + group.getId() + "/", HttpMethod.DELETE, title, headers, Void.class);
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
