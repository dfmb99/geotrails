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
import com.example.geotrails.Utils.Group.GroupDTO;
import com.google.gson.Gson;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class Adapter_Group extends RecyclerView.Adapter<Adapter_Group.MyViewHolder> {

    ArrayList<GroupDTO> groups;
    Context context;

    SharedPreferences sharedPref;
    String actualUser, retrievedToken;

    Gson g = new Gson();

    public Adapter_Group(Context context, ArrayList<GroupDTO> groups) {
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
        View view = inflater.inflate(R.layout.geo_group_row, parent, false);
        return new Adapter_Group.MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull final Adapter_Group.MyViewHolder holder, final int position) {


        holder.title.setText(groups.get(position).getName());
        holder.owner.setText(groups.get(position).getOwner());
        if (groups.get(position).getPhoto() != null)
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

        TextView title, owner;
        ImageView img;
        ConstraintLayout mainlayout;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.main_title_g);
            owner = itemView.findViewById(R.id.main_owner_g);
            img = itemView.findViewById(R.id.main_view_g);
            mainlayout = itemView.findViewById(R.id.mainPageLayout_g);
        }
    }
}
