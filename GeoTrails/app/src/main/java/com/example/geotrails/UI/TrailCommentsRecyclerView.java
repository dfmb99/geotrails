package com.example.geotrails.UI;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.example.geotrails.R;
import com.example.geotrails.Utils.ReportUtil;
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

    ReportUtil report;

    private static final int PHOTO_REQUEST = 1;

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

        if (username.equals(comments[position].getOwner()))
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
                ((AppCompatActivity) context).getSupportFragmentManager().beginTransaction().replace(R.id.trailDetails_fragment_container, new Fragment_CommentDelete(pathID, comments[position].getId())).commit();
            }
        });

        holder.report_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                final Dialog dialog = new Dialog(context);
                dialog.setContentView(R.layout.bug_report);
                dialog.setTitle("Preencha os dados do Report");

                final EditText reportType = dialog.findViewById(R.id.reportType);
                final EditText relatedReports = dialog.findViewById(R.id.relatedReports);
                final EditText description = dialog.findViewById(R.id.description);
                final Button addPhoto = dialog.findViewById(R.id.addPhoto);
                Switch emailSwitch = dialog.findViewById(R.id.emailSwitch);
                final Button confirmReport = dialog.findViewById(R.id.confirmReport);

                final String reportTypeText = reportType.toString();
                final String relatedReportsText = relatedReports.toString();
                final String descriptionText = description.toString();
                final boolean[] feedback = {false};

                //receber emails ou nao
                emailSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        feedback[0] = isChecked;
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
                        ((Activity) context).startActivityForResult(
                                Intent.createChooser(intent, "Select Pictures"),
                                PHOTO_REQUEST);
                    }
                });

                //envia report
                confirmReport.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (reportTypeText.trim().isEmpty() ||
                                relatedReportsText.trim().isEmpty() ||
                                descriptionText.trim().isEmpty())
                            Toast.makeText(context, "Preencha os campos obrigatorios", Toast.LENGTH_LONG);
                        else {
                            //fazer pedido rest
                        }
                    }
                });

                dialog.show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return comments.length;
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
