package com.example.geotrails.UI.Groups;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.example.geotrails.R;
import com.example.geotrails.UI.Trails.Adapter_Trails;
import com.example.geotrails.Utils.GeoGroup;
import com.example.geotrails.Utils.Trail;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Adapter_Group extends RecyclerView.Adapter<Adapter_Group.MyViewHolder> {

    ArrayList<GeoGroup> groups;
    Context context;

    SharedPreferences sharedPref;
    String actualUser, retrievedToken;

    Gson g = new Gson();

    public Adapter_Group(Context context, ArrayList<GeoGroup> groups) {
        this.context = context;
        this.groups = groups;
    }

    @NonNull
    @Override
    public Adapter_Group.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        sharedPref = context.getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        actualUser = sharedPref.getString("USER", "");
        retrievedToken = sharedPref.getString("TOKEN", "");

        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.main_row, parent, false);
        return new Adapter_Group.MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull final Adapter_Group.MyViewHolder holder, final int position) {


        holder.title.setText(groups.get(position).getName());
        holder.desc.setText(groups.get(position).getDescr());
        Picasso.get().load(groups.get(position).getPhoto()).into(holder.img);

        holder.mainlayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, Activity_GeoGroup.class);
                intent.putExtra("group", g.toJson(groups.get(position)));
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return groups.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        TextView title, desc;
        ImageView img;
        ConstraintLayout mainlayout;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.main_title);
            desc = itemView.findViewById(R.id.main_description);
            img = itemView.findViewById(R.id.main_view);
            mainlayout = itemView.findViewById(R.id.mainPageLayout);
        }
    }
}
