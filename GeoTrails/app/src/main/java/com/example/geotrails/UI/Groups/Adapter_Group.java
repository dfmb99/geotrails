package com.example.geotrails.UI.Groups;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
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
import androidx.constraintlayout.widget.Group;
import androidx.recyclerview.widget.RecyclerView;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.RestTask;
import com.example.geotrails.R;
import com.example.geotrails.Utils.Group.GroupDTO;
import com.google.gson.Gson;
import com.squareup.picasso.Picasso;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;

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
        Toast.makeText(parent.getContext(),"Erro ao adicionar utilizador!",Toast.LENGTH_LONG);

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
        //if (groups.get(position).getPhoto() != null)
         //   Picasso.get().load(groups.get(position).getPhoto()).into(holder.img);

        if(groups.get(position).getOwner().equals(actualUser)) {
            holder.add.setVisibility(View.VISIBLE);
            holder.rmv.setVisibility(View.VISIBLE);

            holder.add.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Activity a = (Activity) context;
                    Dialog dialog = new Dialog(a);
                    dialog.setCancelable(true);
                    View v  = a.getLayoutInflater().inflate(R.layout.dialog_add_user_group, null);
                    dialog.setContentView(v);

                    EditText userName = v.findViewById(R.id.add_username);
                    TextView confirm = v.findViewById(R.id.confirm_user_add);

                    confirm.setOnClickListener(new View.OnClickListener() {
                        @RequiresApi(api = Build.VERSION_CODES.O)
                        @Override
                        public void onClick(View view) {
                            addUser(userName.getText().toString(), groups.get(position).getId());
                            dialog.dismiss();
                        }
                    });

                    dialog.show();
                }
            });

            holder.rmv.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Activity a = (Activity) context;
                    Dialog dialog = new Dialog(a);
                    dialog.setCancelable(true);
                    View v  = a.getLayoutInflater().inflate(R.layout.dialog_rmv_user_group, null);
                    dialog.setContentView(v);

                    EditText userName = v.findViewById(R.id.rmv_username);
                    TextView confirm = v.findViewById(R.id.confirm_user_rmv);

                    confirm.setOnClickListener(new View.OnClickListener() {
                        @RequiresApi(api = Build.VERSION_CODES.O)
                        @Override
                        public void onClick(View view) {
                            rmvUser(userName.getText().toString(), groups.get(position).getId());
                            dialog.dismiss();
                        }
                    });

                    dialog.show();
                }
            });

        }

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
        ImageView img, add, rmv;
        ConstraintLayout mainlayout;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.main_title_g);
            owner = itemView.findViewById(R.id.main_owner_g);
            img = itemView.findViewById(R.id.main_view_g);
            add = itemView.findViewById(R.id.add_user);
            rmv = itemView.findViewById(R.id.rmv_user);
            mainlayout = itemView.findViewById(R.id.mainPageLayout_g);
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void addUser(String username, Long id) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);

        String userEncoded = Base64.getUrlEncoder().encodeToString(username.getBytes());

        MyTaskParams params = new MyTaskParams("/rest/group/user/" + id + "/", HttpMethod.PUT, userEncoded, headers, Void.class);
        try {
            ResponseEntity<Void> r = new RestTask<Void>().execute(params).get();
            if (r.getStatusCode().value() == 200)
                Toast.makeText(context, R.string.user_add_sucess,Toast.LENGTH_SHORT).show();
            else
                Toast.makeText(context,R.string.user_add_err,Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e("Exception", e.toString());
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void rmvUser(String username, Long id) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);

        String userEncoded = Base64.getUrlEncoder().encodeToString(username.getBytes());

        MyTaskParams params = new MyTaskParams("/rest/group/user/" + id + "/", HttpMethod.DELETE, userEncoded, headers, Void.class);
        try {
            ResponseEntity<Void> r = new RestTask<Void>().execute(params).get();
            if (r.getStatusCode().value() == 200)
                Toast.makeText(context, R.string.user_rmv_sucess,Toast.LENGTH_SHORT).show();
            else
                Toast.makeText(context, R.string.user_rmv_err,Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e("Exception", e.toString());
        }
    }

}
