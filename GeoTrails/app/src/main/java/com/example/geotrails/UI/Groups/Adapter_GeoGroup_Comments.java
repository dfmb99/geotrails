package com.example.geotrails.UI.Groups;


import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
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
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.RestTask;
import com.example.geotrails.R;
import com.example.geotrails.Utils.ReportUtil;
import com.example.geotrails.Utils.Group.CommentDTO;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.squareup.picasso.Picasso;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;

public class Adapter_GeoGroup_Comments extends RecyclerView.Adapter<Adapter_GeoGroup_Comments.MyViewHolder> implements AdapterView.OnItemSelectedListener {

    ArrayList<CommentDTO> comments;
    Context context;
    String title;
    String retrievedToken;
    String username;

    String typeText = "";
    String descriptionText = "";
    boolean feedback = false;

    public Adapter_GeoGroup_Comments(Context context, ArrayList<CommentDTO> comments, String title, String username) {
        this.context = context;
        this.comments = comments;
        this.username = username;
        this.title = title;
    }

    @NonNull
    @Override
    public Adapter_GeoGroup_Comments.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        SharedPreferences sharedPref = context.getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        retrievedToken = sharedPref.getString("TOKEN", ""); //second parameter default value.
        username = sharedPref.getString("USER", "");

        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.trail_comment_section_row, parent, false);
        return new Adapter_GeoGroup_Comments.MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Adapter_GeoGroup_Comments.MyViewHolder holder, final int position) {

        final Long comentId = comments.get(position).getId();

        holder.owner.setText(comments.get(position).getOwner());
        SimpleDateFormat formatter = new SimpleDateFormat(context.getString(R.string.dateTimeFormat));
        String dateString = formatter.format(new Date(Long.parseLong(comments.get(position).getInstant())));
        holder.instant.setText(dateString);
        holder.comment.setText(comments.get(position).getText());
        if (comments.get(position).getProfilePic() == "" || comments.get(position).getProfilePic() == null)
            holder.comment_avatar.setImageDrawable(context.getDrawable(R.drawable.ic_account_circle_black_24dp));
        else
            Picasso.get().load(comments.get(position).getProfilePic()).into(holder.comment_avatar);

        if (username.equals(comments.get(position).getOwner()))
            holder.delete_comment.setVisibility(View.VISIBLE);

        holder.mainlayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
            }
        });

        holder.delete_comment.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onClick(View view) {
                if(deleteComment(comentId)) {
                    comments.remove(position);
                    notifyDataSetChanged();
                }
            }
        });

        holder.report_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                final Dialog dialog = new Dialog(context);
                dialog.setContentView(R.layout.dialog_bug_report);
                dialog.setTitle(context.getString(R.string.reportTitle));

                final Spinner reportType = dialog.findViewById(R.id.reportType);
                @SuppressLint("ResourceType") ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(context, R.array.ReportType, android.R.layout.simple_spinner_dropdown_item);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                reportType.setAdapter(adapter);
                reportType.setOnItemSelectedListener(Adapter_GeoGroup_Comments.this);

                final EditText description = dialog.findViewById(R.id.description);
                Switch emailSwitch = dialog.findViewById(R.id.emailSwitch);
                final Button confirmReport = dialog.findViewById(R.id.confirmReport);

                //receber emails ou nao
                emailSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        feedback = isChecked;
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
                            Toast.makeText(context, context.getString(R.string.fillOblicatoryFields), Toast.LENGTH_LONG).show();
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

    public void add(ArrayList<CommentDTO> comments) {
        comments.addAll(comments);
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
                Toast.makeText(context, String.format(context.getString(R.string.successRport)), Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, String.format(context.getString(R.string.failedRport)), Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Log.e("Exception", e.toString());
        }

    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public boolean deleteComment(Long comentID) {
        if (comentID != null && comentID > 0) {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
            headers.add("User-Agent", "android");
            headers.add("Authorization", retrievedToken);

            MyTaskParams params = new MyTaskParams("/rest/group/comment/" + comentID, HttpMethod.DELETE, "", headers, Void.class);
            try {
                ResponseEntity<Void> r = new RestTask<Void>().execute(params).get();

                if (r.getStatusCode().value() == 200) {
                    Toast.makeText(context, context.getString(R.string.deletedComment), Toast.LENGTH_SHORT).show();
                    return true;
                } else {
                    JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                    if (!obj.isJsonNull())
                        Toast.makeText(context, String.format(context.getString(R.string.errorMessage), obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Log.e("Exception", e.toString());
                System.exit(1);
            }
        }
        return false;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        TextView owner, instant, comment;
        ImageView delete_comment, report_button, comment_avatar;
        ConstraintLayout mainlayout;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            owner = itemView.findViewById(R.id.comment_user);
            instant = itemView.findViewById(R.id.comment_timestamp);
            comment = itemView.findViewById(R.id.comment);
            delete_comment = itemView.findViewById(R.id.comment_delete);
            report_button = itemView.findViewById(R.id.report_button);
            mainlayout = itemView.findViewById(R.id.trailComments);
            comment_avatar = itemView.findViewById(R.id.comment_avatar);
        }
    }
}

