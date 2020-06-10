package com.example.geotrails.UI;

import android.content.Context;
import android.content.Intent;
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
import com.squareup.picasso.Picasso;

import java.util.List;
import java.util.Objects;

public class MainPageRecyclerView extends RecyclerView.Adapter<MainPageRecyclerView.MyViewHolder> {

    private static final String DOWNLOAD_APP = "Vem conhecer este trail fantástico que encontrei na nova app GeoTrails! " +
            "Chama-se %s.\nDescarrega já a app em https://geotrails.oa.r.appspot.com";

    Trail[] trails;
    Context context;
    Gson g;

    public MainPageRecyclerView(Context context, Trail[] trails) {
        this.context = context;
        this.trails = trails;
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
    public void onBindViewHolder(@NonNull final MyViewHolder holder, final int position) {

        List<String> trailPhotos = trails[position].getPhotos();

        holder.title.bringToFront();

        holder.title.setText(trails[position].getTitle());
        holder.owner.setText(trails[position].getOwner());
        holder.desc.setText(trails[position].getDescription());

        if (trailPhotos != null)
            Picasso.get()
                    .load(trails[position].getPhotos().get(0))
                    .fit()
                    .centerCrop()
                    .into(holder.img);
        else
            Picasso.get().load("https://i.ibb.co/Srp8Rgw/no-image.jpg").into(holder.img);

        holder.mainlayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, Activity_TrailDetails.class);
                intent.putExtra("trail", g.toJson(trails[position]));
                context.startActivity(intent);
            }
        });

        holder.shareButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent myIntent = new Intent(Intent.ACTION_SEND);
                myIntent.setType("text/plain");
                String shareBody = String.format(DOWNLOAD_APP, trails[position].getTitle());
                myIntent.putExtra(Intent.EXTRA_TEXT, shareBody);
                v.getContext().startActivity(myIntent);
            }
        });

        holder.coracao.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                holder.coracao.setImageResource(R.drawable.ic_coracao_filled);
            }
        });
    }

    @Override
    public int getItemCount() {
        return trails.length;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        TextView title, desc, owner;
        ImageView img, shareButton, coracao;
        ConstraintLayout mainlayout;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.main_title);
            owner = itemView.findViewById(R.id.main_owner);
            desc = itemView.findViewById(R.id.main_description);
            img = itemView.findViewById(R.id.main_view);
            coracao = itemView.findViewById(R.id.coracao);
            shareButton = itemView.findViewById(R.id.sharebutton);
            mainlayout = itemView.findViewById(R.id.mainPageLayout);
        }
    }
}
