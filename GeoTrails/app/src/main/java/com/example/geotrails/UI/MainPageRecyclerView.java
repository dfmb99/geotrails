package com.example.geotrails.UI;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.PhotoRequest;
import com.example.geotrails.R;
import com.example.geotrails.Utils.Trail;
import com.google.common.io.ByteStreams;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.squareup.picasso.Picasso;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;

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
        if (trails[position].isFavourite()) {
            holder.coracao.setImageResource(R.drawable.ic_coracao_filled);
            holder.liked = true;
        } else {
            holder.coracao.setImageResource(R.drawable.ic_coracao_empty);
            holder.liked = false;
        }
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
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onClick(View v) {

                SharedPreferences sharedPref = v.getContext().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
                String actualUser = sharedPref.getString("USER", "");
                String retrievedToken = sharedPref.getString("TOKEN", "");

                HttpHeaders headers = new HttpHeaders();
                headers.add("User-Agent", "android");
                headers.add("Authorization", retrievedToken);

                String userEncoded = Base64.getUrlEncoder().encodeToString(actualUser.getBytes());

                if (!holder.liked) {
                    holder.liked = true;
                    holder.coracao.setImageResource(R.drawable.ic_coracao_filled);

                    try {

                        MyTaskParams params = new MyTaskParams(
                                "/rest/user/follow/" + userEncoded + "/" + trails[position].getId(),
                                HttpMethod.PUT, "", null, headers, String.class);

                        ResponseEntity<String> r = new PhotoRequest<String>().execute(params).get();

                        if (r.getStatusCode().value() == 200) {
                            Toast.makeText(v.getContext(), v.getResources().getString(R.string.trail_added_to_favorites), Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(v.getContext(), v.getResources().getString(R.string.failed_to_add_to_favorites), Toast.LENGTH_SHORT).show();
                        }

                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    } catch (ExecutionException e) {
                        e.printStackTrace();
                    }

                } else {
                    holder.liked = false;
                    holder.coracao.setImageResource(R.drawable.ic_coracao_empty);

                    try {

                        MyTaskParams params = new MyTaskParams(
                                "/rest/user/follow/" + userEncoded + "/" + trails[position].getId(),
                                HttpMethod.DELETE, "", null, headers, String.class);

                        ResponseEntity<String> r = new PhotoRequest<String>().execute(params).get();

                        if (r.getStatusCode().value() == 200) {
                            Toast.makeText(v.getContext(), v.getResources().getString(R.string.trail_removed_from_favorites), Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(v.getContext(), v.getResources().getString(R.string.failed_to_remove_to_favorites), Toast.LENGTH_SHORT).show();
                        }

                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    } catch (ExecutionException e) {
                        e.printStackTrace();
                    }
                }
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
        boolean liked;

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
