package com.example.geotrails.UI;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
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

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;

public class TrailCommentsRecyclerView extends RecyclerView.Adapter<TrailCommentsRecyclerView.MyViewHolder> {

    TrailComment[] comments;
    Long pathID;
    String username;
    Context context;
    View mView;
    Gson g;

    public TrailCommentsRecyclerView(Context context, TrailComment[] comments, Long pathID, String username) {
        this.context = context;
        this.comments = comments;
        this.username = username;
        this.pathID = pathID;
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
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        String dateString = formatter.format(new Date(Long.parseLong(comments[position].getInstant())));
        holder.instant.setText(dateString);
        holder.comment.setText(comments[position].getText());

        if(username.equals(comments[position].getOwner()))
            holder.delete_comment.setVisibility(View.VISIBLE);

        holder.mainlayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //Intent intent = new Intent(context, Activity_TrailDetails.class);
                //intent.putExtra("trail", g.toJson(trails[position]));
                //context.startActivity(intent);
            }
        });

        holder.delete_comment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, Activity_CommentDelete.class);
                intent.putExtra("pathID", pathID);
                intent.putExtra("commentID", comments[position].getId());
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return comments.length;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        TextView owner, instant, comment;
        ImageView delete_comment;
        ConstraintLayout mainlayout;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            owner = itemView.findViewById(R.id.comment_user);
            instant = itemView.findViewById(R.id.comment_timestamp);
            comment = itemView.findViewById(R.id.comment);
            delete_comment = itemView.findViewById(R.id.comment_delete);
            mainlayout = itemView.findViewById(R.id.trailComments);
        }
    }
}
