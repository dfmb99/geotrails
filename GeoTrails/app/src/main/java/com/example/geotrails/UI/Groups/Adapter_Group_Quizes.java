package com.example.geotrails.UI.Groups;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;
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
import com.example.geotrails.Network.RestTask;
import com.example.geotrails.R;
import com.example.geotrails.UI.Activity_Quiz;
import com.example.geotrails.Utils.Group.GroupDTO;
import com.google.gson.Gson;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class Adapter_Group_Quizes extends RecyclerView.Adapter<Adapter_Group_Quizes.MyViewHolder> {

    Map<Long, String> quizes;
    Context context;

    SharedPreferences sharedPref;
    String actualUser, retrievedToken;
    GroupDTO group;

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
        group = g.fromJson(sharedPref.getString("GROUP", ""), GroupDTO.class);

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

        holder.delete_quiz.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onClick(View view) {
                if(deleteQuiz((Long) keys.get(position))) {
                    quizes.remove(keys.get(position));
                    notifyDataSetChanged();
                    Toast.makeText(context, R.string.quiz_rmv_sucess,Toast.LENGTH_SHORT).show();
                } else
                    Toast.makeText(context, R.string.quiz_rmv_err,Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return quizes.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        TextView name;
        ImageView delete_quiz;
        ConstraintLayout mainlayout;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.title_g);
            delete_quiz = itemView.findViewById(R.id.title_delete);
            delete_quiz.setVisibility(View.VISIBLE);
            mainlayout = itemView.findViewById(R.id.mainPageLayout_g);
        }
    }

    private boolean deleteQuiz(Long id) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);


        MyTaskParams params = new MyTaskParams("/rest/group/quiz/" + group.getId() + "/", HttpMethod.DELETE, String.valueOf(id), headers, Void.class);
        try {
            ResponseEntity<Integer> r = new RestTask<Integer>().execute(params).get();
            if (r.getStatusCode().value() == 200)
                return true;
        } catch (Exception e) {
            Log.e("Exception", e.toString());
        }
        return false;
    }
}

