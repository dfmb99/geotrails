package com.example.geotrails.UI;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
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
import androidx.recyclerview.widget.RecyclerView;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.PhotoRequest;
import com.example.geotrails.R;
import com.example.geotrails.Utils.Trail;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.squareup.picasso.Picasso;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

public class Adapter_Trails extends RecyclerView.Adapter<Adapter_Trails.MyViewHolder> {

    private static final String SHARE_MESSAGE = "Vem conhecer este trail fantástico que encontrei na nova app GeoTrails!" +
            "\n\n%s" +
            "\nhttps://geotrails.oa.r.appspot.com/map/%d";
    private static final String DOWNLOADED_MAPS = "DOWNLOADED_MAPS";

    ArrayList<Trail> trails;
    Context context;

    SharedPreferences sharedPref;
    String actualUser, retrievedToken;

    Map<Long, Trail> downloadedTrails;

    Gson g;

    public Adapter_Trails(Context context, ArrayList<Trail> trails) {
        this.context = context;
        this.trails = trails;
        this.g = new Gson();
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        sharedPref = context.getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        actualUser = sharedPref.getString("USER", "");
        retrievedToken = sharedPref.getString("TOKEN", "");

        String downloadedMapsString = sharedPref.getString(DOWNLOADED_MAPS, "");
        if (downloadedMapsString == "") {
            downloadedTrails = new HashMap<>();
        } else {
            downloadedTrails = g.fromJson(downloadedMapsString, new TypeToken<Map<Long, Trail>>() {
            }.getType());
        }

        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.main_row, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder holder, final int position) {

        List<String> trailPhotos = trails.get(position).getPhotos();

        holder.title.setText(trails.get(position).getTitle());
        holder.owner.setText(trails.get(position).getOwner());
        holder.desc.setText(trails.get(position).getDescription());
        if (trails.get(position).isFavourite())
            holder.coracao.setImageResource(R.drawable.ic_coracao_filled);
        else
            holder.coracao.setImageResource(R.drawable.ic_coracao_empty);

        if (isDownloaded(trails.get(position).getId()))
            holder.download.setImageResource(R.drawable.ic_remove);

        if (trailPhotos != null)
            Picasso.get()
                    .load(trails.get(position).getPhotos().get(0))
                    .fit()
                    .centerCrop()
                    .into(holder.img);
        else
            Picasso.get().load("https://i.ibb.co/Srp8Rgw/no-image.jpg").into(holder.img);

        holder.mainlayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, Activity_TrailDetails.class);
                intent.putExtra("trail", g.toJson(trails.get(position)));
                context.startActivity(intent);
            }
        });

        holder.shareButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent myIntent = new Intent(Intent.ACTION_SEND);
                myIntent.setType("text/plain");
                String shareBody = String.format(SHARE_MESSAGE, trails.get(position).getTitle(), trails.get(position).getId());
                myIntent.putExtra(Intent.EXTRA_TEXT, shareBody);
                v.getContext().startActivity(myIntent);
            }
        });

        holder.coracao.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onClick(View v) {

                HttpHeaders headers = new HttpHeaders();
                headers.add("User-Agent", "android");
                headers.add("Authorization", retrievedToken);

                String userEncoded = Base64.getUrlEncoder().encodeToString(actualUser.getBytes());

                if (!trails.get(position).isFavourite()) {
                    trails.get(position).setFavourite(true);
                    holder.coracao.setImageResource(R.drawable.ic_coracao_filled);

                    try {

                        MyTaskParams params = new MyTaskParams(
                                "/rest/user/favourite/" + userEncoded + "/" + trails.get(position).getId(),
                                HttpMethod.PUT, "", null, headers, String.class);

                        ResponseEntity<String> r = new PhotoRequest<String>().execute(params).get();

                        if (r.getStatusCode().value() == 200) {
                            Toast.makeText(v.getContext(), v.getResources().getString(R.string.trail_added_to_favorites), Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(v.getContext(), v.getResources().getString(R.string.failed_to_add_to_favorites), Toast.LENGTH_SHORT).show();
                        }

                    } catch (InterruptedException | ExecutionException e) {
                        e.printStackTrace();
                    }

                } else {
                    trails.get(position).setFavourite(false);
                    holder.coracao.setImageResource(R.drawable.ic_coracao_empty);

                    try {

                        MyTaskParams params = new MyTaskParams(
                                "/rest/user/favourite/" + userEncoded + "/" + trails.get(position).getId(),
                                HttpMethod.DELETE, "", null, headers, String.class);

                        ResponseEntity<String> r = new PhotoRequest<String>().execute(params).get();

                        if (r.getStatusCode().value() == 200) {
                            Toast.makeText(v.getContext(), v.getResources().getString(R.string.trail_removed_from_favorites), Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(v.getContext(), v.getResources().getString(R.string.failed_to_remove_to_favorites), Toast.LENGTH_SHORT).show();
                        }

                    } catch (InterruptedException | ExecutionException e) {
                        e.printStackTrace();
                    }
                }
            }
        });

        holder.download.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Long trailID = trails.get(position).getId();
                if (isDownloaded(trailID)) {
                    holder.download.setImageResource(R.drawable.ic_download);
                    downloadedTrails.remove(trailID);
                    Toast.makeText(context, "Percurso removido dos percursos guardados", Toast.LENGTH_LONG).show();
                } else {
                    holder.download.setImageResource(R.drawable.ic_remove);
                    downloadedTrails.put(trailID, trails.get(position));
                    Toast.makeText(context, "Percurso guardado. Pode aceder ao mesmo offline", Toast.LENGTH_LONG).show();
                }
                sharedPref.edit().putString(DOWNLOADED_MAPS, g.toJson(downloadedTrails)).commit();
            }
        });
    }

    private boolean isDownloaded(Long id) {
        String downloadedMapString = sharedPref.getString(DOWNLOADED_MAPS, "");
        if (downloadedMapString == "")
            return false;
        Map<Long, Trail> downloadedMap = g.fromJson(downloadedMapString, new TypeToken<Map<Long, Trail>>() {
        }.getType());
        return downloadedMap.containsKey(id);
    }

    @Override
    public int getItemCount() {
        return trails.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        TextView title, desc, owner;
        ImageView img, shareButton, coracao, download;
        ConstraintLayout mainlayout;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.main_title);
            owner = itemView.findViewById(R.id.main_owner);
            desc = itemView.findViewById(R.id.main_description);
            img = itemView.findViewById(R.id.main_view);
            coracao = itemView.findViewById(R.id.coracao);
            download = itemView.findViewById(R.id.download);
            shareButton = itemView.findViewById(R.id.sharebutton);
            mainlayout = itemView.findViewById(R.id.mainPageLayout);
        }
    }
}
