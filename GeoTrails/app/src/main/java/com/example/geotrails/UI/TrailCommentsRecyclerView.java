package com.example.geotrails.UI;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.example.geotrails.R;
import com.example.geotrails.Utils.TrailComment;
import com.google.gson.Gson;

import java.text.SimpleDateFormat;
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
                ((AppCompatActivity)context).getSupportFragmentManager().beginTransaction().replace(R.id.trailDetails_fragment_container, new Fragment_CommentDelete(pathID, comments[position].getId())).commit();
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
