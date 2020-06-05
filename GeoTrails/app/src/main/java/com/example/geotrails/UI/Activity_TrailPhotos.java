package com.example.geotrails.UI;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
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
import java.util.Base64;
import java.util.List;

public class Activity_TrailPhotos extends AppCompatActivity {

    List<String> imageUrls;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.trail_photos);

        imageUrls = (List<String>) getIntent().getSerializableExtra("trailPhotos");

        ViewPager viewPager = findViewById(R.id.view_pager);
        ViewPagerAdapter adapter = new ViewPagerAdapter(this, imageUrls);
        viewPager.setAdapter(adapter);

        ImageView addButton = findViewById(R.id.addButton);
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                startActivityForResult(intent, 0);
            }
        });
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        Uri newPicture = data.getData();

        if (newPicture != null) {

            MultipartEntityBuilder builder = MultipartEntityBuilder.create();
            builder.setMode(HttpMultipartMode.BROWSER_COMPATIBLE);

            FileBody fileBody = new FileBody(new File(newPicture.toString())); //image should be a String
            builder.addPart("my_file", fileBody);

            SharedPreferences sharedPref = getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
            String actualUser = sharedPref.getString("USER", "");
            String retrievedToken = sharedPref.getString("TOKEN", "");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            headers.add("User-Agent", "android");
            headers.add("Authorization", retrievedToken);

            String userEncoded = Base64.getUrlEncoder().encodeToString(actualUser.getBytes());

            MultiValueMap<String, Object> map = new LinkedMultiValueMap<String, Object>();
            map.add("file", new FileSystemResource(fileBody.getFile()));

            /*MyTaskParams params = new MyTaskParams("/rest/user/pic/" + userEncoded, HttpMethod.POST, "", map, headers, String.class);

            try {
                ResponseEntity<String> r = new PhotoRequest<String>().execute(params).get();

                if (r.getStatusCode().value() == 200) {
                    Toast.makeText(this, "Fotografia carregada!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Falha ao carregar a fotografia", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Log.e("ERROR", e.toString());
            }*/

        }
    }
}
