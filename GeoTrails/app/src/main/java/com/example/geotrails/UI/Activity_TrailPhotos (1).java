package com.example.geotrails.UI;

import android.Manifest;
import android.content.ContentUris;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StrictMode;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.viewpager.widget.ViewPager;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.PhotoRequest;
import com.example.geotrails.R;
import com.example.geotrails.Utils.ViewPagerAdapter;
import com.facebook.appevents.ml.Utils;
import com.google.common.io.ByteStreams;

import org.apache.http.entity.mime.HttpMultipartMode;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.entity.mime.content.FileBody;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.sql.Time;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class Activity_TrailPhotos extends AppCompatActivity {

    private static final int PHOTO_REQUEST = 1;

    List<String> imageUrls;
    Uri imageURI;
    long trailID;

    ViewPager viewPager;
    ViewPagerAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.trail_photos);

        imageUrls = (List<String>) getIntent().getSerializableExtra("trailPhotos");
        trailID = getIntent().getLongExtra("trailId", -1);

        viewPager = findViewById(R.id.view_pager);
        adapter = new ViewPagerAdapter(this, imageUrls);
        viewPager.setAdapter(adapter);

        ImageView addButton = findViewById(R.id.addButton);
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (Build.VERSION.SDK_INT >= 24) {
                    int permissionCheck = ContextCompat.checkSelfPermission(Activity_TrailPhotos.this, Manifest.permission.WRITE_EXTERNAL_STORAGE);
                    if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
                        ActivityCompat.requestPermissions(Activity_TrailPhotos.this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
                    }
                    try {
                        Method m = StrictMode.class.getMethod("disableDeathOnFileUriExposure");
                        m.invoke(null);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                File file = new File(Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_PICTURES), "GeoTrailsPhotos/");
                imageURI = Uri.fromFile(new File(file.getPath() + File.separator +
                        "trailPicture" + System.currentTimeMillis() + ".jpg"));
                intent.putExtra(MediaStore.EXTRA_OUTPUT, imageURI);

                startActivityForResult(intent, PHOTO_REQUEST);
            }
        });
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PHOTO_REQUEST && imageURI != null) {

            MultipartEntityBuilder builder = MultipartEntityBuilder.create();
            builder.setMode(HttpMultipartMode.BROWSER_COMPATIBLE);

            SharedPreferences sharedPref = getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
            String retrievedToken = sharedPref.getString("TOKEN", "");

            HttpHeaders headers = new HttpHeaders();
            headers.add("User-Agent", "android");
            headers.add("Authorization", retrievedToken);

            try {
                InputStream inputStream = Activity_TrailPhotos.this.getContentResolver().openInputStream(imageURI);

                MyTaskParams params = new MyTaskParams("/rest/path/picraw/" + trailID, HttpMethod.PUT, "", ByteStreams.toByteArray(inputStream), headers, Void.class);

                ResponseEntity<Void> r = new PhotoRequest<Void>().execute(params).get();

                if (r.getStatusCode().value() == 200) {
                    adapter.addImage(imageURI.toString());
                    Toast.makeText(this, "Photo uploaded!", Toast.LENGTH_SHORT).show();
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
