package com.example.geotrails.UI;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.RestTask;
import com.example.geotrails.R;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.Collections;

public class Activity_CommentDelete extends AppCompatActivity {

    private Long pathID;
    private Long commentID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.trail_description);
        if (getIntent().hasExtra("pathID") && getIntent().hasExtra("commentID")) {
            pathID = getIntent().getLongExtra("pathID", 1);
            commentID = getIntent().getLongExtra("commentID", 1);
            deleteAlert();
        } else {
            Toast.makeText(this, "No data", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteAlert() {
        AlertDialog.Builder dialog = new AlertDialog.Builder(this);
        dialog.setTitle("Delete comment");

        View mView = getLayoutInflater().inflate(R.layout.dialog_delete_comment, null);

        dialog.setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                deleteComment();
            }
        });
        dialog.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        dialog.setView(mView);
        dialog.show();
    }

    private void deleteComment() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");

        SharedPreferences sharedPref = this.getSharedPreferences(
                "GeoTrails", Context.MODE_PRIVATE);
        String retrievedToken = sharedPref.getString("TOKEN", ""); //second parameter default value.

        headers.add("Authorization", retrievedToken);

        MyTaskParams params = new MyTaskParams("/rest/path/comment/" + commentID, HttpMethod.DELETE, "", headers, Void.class);

        try {
            ResponseEntity<Void> r = new RestTask<Void>().execute(params).get();

            if (r.getStatusCode().value() == 200) {
                Toast.makeText(this, "Comment deleted with success!", Toast.LENGTH_SHORT).show();
                getSupportFragmentManager().beginTransaction().replace(R.id.trailDetails_fragment_container, new Fragment_Comments(pathID)).commit();
            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                if (!obj.isJsonNull())
                    Toast.makeText(this, String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("Exception", e.toString());
            System.exit(1);
        }
    }
}
