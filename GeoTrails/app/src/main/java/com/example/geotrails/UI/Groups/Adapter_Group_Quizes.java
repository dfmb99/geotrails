package com.example.geotrails.UI.Groups;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.example.geotrails.R;
import com.example.geotrails.UI.Activity_Quiz;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Adapter_Group_Quizes extends RecyclerView.Adapter<Adapter_Group_Quizes.MyViewHolder> {

    Map<Long, String> quizes;
    Context context;

    SharedPreferences sharedPref;
    String actualUser, retrievedToken;

    Gson g = new Gson();

    public Adapter_Group_Quizes(Context context, Map<Long, String> quizes) {
        this.context = context;
        this.quizes = quizes;
    }

    @NonNull
    @Override
    public Adapter_Group_Quizes.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        sharedPref = context.getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        actualUser = sharedPref.getString("USER", "");
        retrievedToken = sharedPref.getString("TOKEN", "");

        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.geo_group_trail_row, parent, false);
        return new Adapter_Group_Quizes.MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        List keys = new ArrayList(quizes.keySet());
        List values = new ArrayList(quizes.values());
        holder.name.setText(String.valueOf(values.get(position)));

        holder.mainlayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, Activity_Quiz.class);
                intent.putExtra("QUIZZ_ID", (Long) keys.get(position));
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return quizes.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        TextView name;
        ConstraintLayout mainlayout;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.title_g);
            mainlayout = itemView.findViewById(R.id.mainPageLayout_g);
        }
    }
}

