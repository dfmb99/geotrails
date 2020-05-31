package com.example.geotrails.UI;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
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
import com.example.geotrails.Utils.TrailComment;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.Collections;

public class TrailCommentsRecyclerView extends RecyclerView.Adapter<TrailCommentsRecyclerView.MyViewHolder> {

    TrailComment[] comments;
    Context context;
    View mView;
    Gson g;

    public TrailCommentsRecyclerView(Context context, TrailComment[] comments) {
        this.context = context;
        this.comments = comments;
        this.g = new Gson();
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        mView = inflater.inflate(R.layout.trail_comment_section_row, parent, false);
        return new MyViewHolder(mView);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, final int position) {
        holder.owner.setText(comments[position].getOwner());
        holder.instant.setText(comments[position].getInstant());
        holder.comment.setText(comments[position].getText());

        holder.mainlayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //Intent intent = new Intent(context, Activity_TrailDetails.class);
                //intent.putExtra("trail", g.toJson(trails[position]));
                //context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return comments.length;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        TextView owner, instant, comment;
        ConstraintLayout mainlayout;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            owner = itemView.findViewById(R.id.comment_user);
            instant = itemView.findViewById(R.id.comment_timestamp);
            comment = itemView.findViewById(R.id.comment);
            mainlayout = itemView.findViewById(R.id.trailComments);
        }
    }
}
