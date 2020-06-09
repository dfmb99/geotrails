package com.example.geotrails.UI;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.ViewPager;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.PhotoRequest;
import com.example.geotrails.R;
import com.example.geotrails.Utils.ViewPagerAdapter;
import com.google.common.io.ByteStreams;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.apache.http.entity.mime.HttpMultipartMode;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.entity.mime.content.FileBody;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class Activity_TrailPhotos extends AppCompatActivity {

    private static final int PHOTO_REQUEST = 1;

    List<String> imageUrls;
    long trailID;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.trail_photos);

        imageUrls = (List<String>) getIntent().getSerializableExtra("trailPhotos");
        trailID = getIntent().getLongExtra("trailId", -1);

        ViewPager viewPager = findViewById(R.id.view_pager);
        ViewPagerAdapter adapter = new ViewPagerAdapter(this, imageUrls);
        viewPager.setAdapter(adapter);

        ImageView addButton = findViewById(R.id.addButton);
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent();
                intent.setType("image/*");
                intent.setAction(Intent.ACTION_GET_CONTENT);
                startActivityForResult(intent, PHOTO_REQUEST);
            }
        });
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PHOTO_REQUEST) {

            Uri newPictureUri = data.getData();

            if (newPictureUri != null) {

                MultipartEntityBuilder builder = MultipartEntityBuilder.create();
                builder.setMode(HttpMultipartMode.BROWSER_COMPATIBLE);

                File f = new File(newPictureUri.getPath());
                FileBody fileBody = new FileBody(f); //image should be a String
                builder.addPart("my_file", fileBody);

                SharedPreferences sharedPref = getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
                String retrievedToken = sharedPref.getString("TOKEN", "");

                HttpHeaders headers = new HttpHeaders();
                headers.add("User-Agent", "android");
                headers.add("Authorization", retrievedToken);

                try {
                    InputStream inputStream = getContentResolver().openInputStream(newPictureUri);

                    MyTaskParams params = new MyTaskParams("/rest/path/picraw/" + trailID, HttpMethod.PUT, "", ByteStreams.toByteArray(inputStream), headers, Void.class);

                    ResponseEntity<Void> r = new PhotoRequest<Void>().execute(params).get();

                    if (r.getStatusCode().value() == 200) {
                        Toast.makeText(this, "Photo uploaded!", Toast.LENGTH_SHORT).show();
                        Intent myIntent = new Intent(this, Activity_MainPage.class);
                        startActivity(myIntent);
                    } else
                        Toast.makeText(this, String.format("Error: Photo not uploaded"), Toast.LENGTH_SHORT).show();

                } catch (FileNotFoundException e) {
                    e.printStackTrace();
                } catch (IOException e) {
                    e.printStackTrace();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                } catch (ExecutionException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
