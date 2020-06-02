package com.example.geotrails.UI;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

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

public class Fragment_CommentDelete extends Fragment {

    private Long pathID;
    private Long commentID;
    private View mView;
    private RecyclerView recyclerView;

    public Fragment_CommentDelete(Long pathID, Long commentID) {
        this.pathID = pathID;
        this.commentID = commentID;
    }

    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mView = inflater.inflate(R.layout.trail_comment_section, container, false);
        recyclerView = mView.findViewById(R.id.trail_comments_recyclerView);

        deleteComment();
        return mView;
    }

    private void deleteAlert() {

        AlertDialog.Builder dialog = new AlertDialog.Builder(getActivity());
        dialog.setTitle("Delete comment");
        LayoutInflater inflater = getActivity().getLayoutInflater();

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
                getFragmentManager().beginTransaction().replace(R.id.trailDetails_fragment_container, new Fragment_Comments(pathID)).commit();
            }
        });
        dialog.setView(inflater.inflate(R.layout.dialog_delete_comment, null));
        dialog.show();
    }

    private void deleteComment() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");

        SharedPreferences sharedPref = getActivity().getSharedPreferences(
                "GeoTrails", Context.MODE_PRIVATE);
        String retrievedToken = sharedPref.getString("TOKEN", ""); //second parameter default value.

        headers.add("Authorization", retrievedToken);

        MyTaskParams params = new MyTaskParams("/rest/path/comment/" + commentID, HttpMethod.DELETE, "", headers, Void.class);

        try {
            ResponseEntity<Void> r = new RestTask<Void>().execute(params).get();

            if (r.getStatusCode().value() == 200) {
                Toast.makeText(getActivity(), "Comment deleted with success!", Toast.LENGTH_SHORT).show();
                getFragmentManager().beginTransaction().replace(R.id.trailDetails_fragment_container, new Fragment_Comments(pathID)).commit();
            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                if (!obj.isJsonNull())
                    Toast.makeText(getActivity(), String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("Exception", e.toString());
            System.exit(1);
        }
    }
}
