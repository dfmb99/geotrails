package com.example.geotrails.UI;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.RestTask;
import com.example.geotrails.R;
import com.example.geotrails.Utils.GeoElement;
import com.google.gson.Gson;
import com.squareup.picasso.Picasso;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.Collections;

public class Activity_Geologic_Element extends AppCompatActivity {

    private static final String ROCK = "ROCK";
    private static final String MINERAL = "MINERAL";
    private static final String CONSTRUCTION = "CONSTRUCTION";
    private static final String FOSSIL = "FOSSIL";
    private static final String DINOSAUR = "DINOSAUR";

    GeoElement element;
    Gson g = new Gson();

    SharedPreferences sharedPref;
    String retrievedToken = null;

    ImageView elementPhoto, elementType;
    TextView elementName, elementDescription;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.geological_element);

        sharedPref = this.getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        retrievedToken = sharedPref.getString("TOKEN", "");

        Intent intentLink = getIntent();
        boolean isLink = String.valueOf(intentLink.getData()).toLowerCase().contains("geotrails.oa.r.appspot.com/map");
        if (isLink) {
            Long elementID = Long.parseLong(String.valueOf(intentLink.getData()).split("/")[4]);
            element = getElement(elementID);
            displayData();
        } else {
            if (getIntent().hasExtra("element")) {
                element = g.fromJson(getIntent().getStringExtra("trail"), GeoElement.class);
                displayData();
            } else
                Toast.makeText(this, getString(R.string.noData), Toast.LENGTH_SHORT).show();
        }
    }

    private GeoElement getElement(Long elementID) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);

        try {
            MyTaskParams params = new MyTaskParams("/rest/element/" + elementID, HttpMethod.GET, "", headers, GeoElement.class);

            ResponseEntity<GeoElement> r = new RestTask<GeoElement>().execute(params).get();

            if (r.getStatusCode().value() == 200)
                return r.getBody();
            else if (r.getStatusCode().value() == 404)
                Toast.makeText(this, String.format(getString(R.string.elementNotExist)), Toast.LENGTH_LONG).show();
            else
                Toast.makeText(this, String.format("Error: %s", r.getStatusCode()), Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private void displayData() {
        elementName.setText(element.getName());
        elementDescription.setText(element.getDescription());
        Picasso.get().load(element.getPhoto()).into(elementPhoto);

        switch (element.getType()) {
            case ROCK:
                elementType.setImageDrawable(getDrawable(R.drawable.ic_element_rock));
                break;
            case MINERAL:
                elementType.setImageDrawable(getDrawable(R.drawable.ic_element_mineral));
                break;
            case CONSTRUCTION:
                elementType.setImageDrawable(getDrawable(R.drawable.ic_element_construction));
                break;
            case FOSSIL:
                elementType.setImageDrawable(getDrawable(R.drawable.ic_element_fossil));
                break;
            case DINOSAUR:
                elementType.setImageDrawable(getDrawable(R.drawable.ic_element_dinossauro));
                break;
        }

    }
}
