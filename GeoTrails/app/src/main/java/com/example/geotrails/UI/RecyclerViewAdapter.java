package com.example.geotrails.UI;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.example.geotrails.R;
import com.example.geotrails.Utils.Trail;
import com.google.gson.Gson;

public class RecyclerViewAdapter extends RecyclerView.Adapter<RecyclerViewAdapter.MyViewHolder> {

    Trail[] trails;
    int[] img;
    Context context;
    Gson g;

    public RecyclerViewAdapter(Context context, Trail[] trails, int[] img) {
        this.context = context;
        this.trails = trails;
        this.img = img;
        this.g = new Gson();
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.main_row, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, final int position) {
       holder.title.setText(trails[position].getTitle());
       holder.owner.setText(trails[position].getOwner());
       holder.desc.setText(trails[position].getDescription());
       holder.img.setImageResource(img[0]);

       holder.mainlayout.setOnClickListener(new View.OnClickListener() {
           @Override
           public void onClick(View view) {
               Intent intent = new Intent(context, Trail_Details_Activity.class);
               intent.putExtra("trail", g.toJson(trails[position]));
               intent.putExtra("img", img[0]);
               context.startActivity(intent);
           }
       });
    }

    @Override
    public int getItemCount() {
        return trails.length;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        TextView title, desc, owner;
        ImageView img;
        ConstraintLayout mainlayout;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.main_title);
            owner = itemView.findViewById(R.id.main_owner);
            desc = itemView.findViewById(R.id.main_description);
            img = itemView.findViewById(R.id.main_view);
            mainlayout = itemView.findViewById(R.id.mainPageLayout);
        }
    }
}
