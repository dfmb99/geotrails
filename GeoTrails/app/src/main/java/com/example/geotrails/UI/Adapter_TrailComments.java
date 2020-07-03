package com.example.geotrails.UI;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.RestTask;
import com.example.geotrails.R;
import com.example.geotrails.Utils.ReportUtil;
import com.example.geotrails.Utils.TrailComment;
import com.google.gson.Gson;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class Adapter_TrailComments extends RecyclerView.Adapter<Adapter_TrailComments.MyViewHolder> implements AdapterView.OnItemSelectedListener {

    List<TrailComment> comments;
    Long pathID;
    String username;
    Context context;
    View mView;
    Gson g;

    String typeText = "";
    String descriptionText = "";
    boolean feedback = false;

    private static final int PHOTO_REQUEST = 1;

    public Adapter_TrailComments(Context context, List<TrailComment> comments, Long pathID, String username) {
        this.context = context;
        this.comments = comments;
        this.username = username;
        this.pathID = pathID;
        this.g = new Gson();
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.trail_comment_section_row, parent, false);
        MyViewHolder holder = new MyViewHolder(view);
        return holder;
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, final int position) {
        holder.owner.setText(comments.get(position).getOwner());
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        String dateString = formatter.format(new Date(Long.parseLong(comments.get(position).getInstant())));
        holder.instant.setText(dateString);
        holder.comment.setText(comments.get(position).getText());

        if (username.equals(comments.get(position).getOwner()))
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
            }
        });

        holder.report_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                final Dialog dialog = new Dialog(context);
                dialog.setContentView(R.layout.bug_report);
                dialog.setTitle("Preencha os dados do Report");

                final Spinner reportType = dialog.findViewById(R.id.reportType);
                @SuppressLint("ResourceType") ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(context, R.array.ReportType, android.R.layout.simple_spinner_dropdown_item);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                reportType.setAdapter(adapter);
                reportType.setOnItemSelectedListener(Adapter_TrailComments.this);

                final EditText description = dialog.findViewById(R.id.description);
                final Button addPhoto = dialog.findViewById(R.id.addPhoto);
                Switch emailSwitch = dialog.findViewById(R.id.emailSwitch);
                final Button confirmReport = dialog.findViewById(R.id.confirmReport);

                //receber emails ou nao
                emailSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        feedback = isChecked;
                    }
                });

                //seleciona varias fotografias
                addPhoto.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Intent intent = new Intent();
                        intent.setType("image/*");
                        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
                        intent.setAction(Intent.ACTION_GET_CONTENT);
                        ((AppCompatActivity) context).startActivityForResult(
                                Intent.createChooser(intent, "Select Pictures"),
                                PHOTO_REQUEST);
                    }
                });

                //envia report
                confirmReport.setOnClickListener(new View.OnClickListener() {
                    @RequiresApi(api = Build.VERSION_CODES.O)
                    @Override
                    public void onClick(View v) {

                        descriptionText = description.getText().toString();

                        if (typeText.trim().isEmpty() ||
                                descriptionText.trim().isEmpty())
                            Toast.makeText(context, "Preencha os campos obrigatorios", Toast.LENGTH_LONG);
                        else {

                            SharedPreferences sharedPref = context.getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
                            username = sharedPref.getString("USER", "");

                            ReportUtil u = new ReportUtil(username, typeText, descriptionText, feedback, null, null);
                            makeReport(u);
                        }
                    }
                });

                dialog.show();
            }
        });
    }

    public void add(ArrayList<TrailComment> comments) {
        comments.addAll(comments);
        notifyDataSetChanged();
    }

    public void clear() {
        comments.clear();
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return comments.size();
    }

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
        typeText = parent.getItemAtPosition(position).toString();
    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public void makeReport(ReportUtil u) {
        SharedPreferences sharedPref = context.getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        String retrievedToken = sharedPref.getString("TOKEN", "");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Accept-Language", "pt");
        headers.add("Authorization", retrievedToken);

        MyTaskParams params = new MyTaskParams("/rest/report/", HttpMethod.POST, "", u, headers, Void.class);

        try {
            ResponseEntity<Void> r = new RestTask<Void>().execute(params).get();

            if (r.getStatusCode().value() == 200) {
                Toast.makeText(context, String.format("GOOD"), Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, String.format("BAD"), Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Log.e("Exception", e.toString());
        }

    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        TextView owner, instant, comment;
        ImageView delete_comment, report_button;
        ConstraintLayout mainlayout;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            owner = itemView.findViewById(R.id.comment_user);
            instant = itemView.findViewById(R.id.comment_timestamp);
            comment = itemView.findViewById(R.id.comment);
            delete_comment = itemView.findViewById(R.id.comment_delete);
            report_button = itemView.findViewById(R.id.report_button);
            mainlayout = itemView.findViewById(R.id.trailComments);
        }
    }
}
