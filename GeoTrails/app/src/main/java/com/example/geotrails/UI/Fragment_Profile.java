package com.example.geotrails.UI;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.RestTask;
import com.example.geotrails.R;
import com.example.geotrails.Utils.Trail;
import com.example.geotrails.Utils.UserUtil;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;

public class Fragment_Profile extends Fragment {

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View mView = inflater.inflate(R.layout.profile, container, false);

        ImageView profileEditorButton = mView.findViewById(R.id.userSettings);
        profileEditorButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), Activity_EditProfile.class);
                startActivity(intent);
            }
        });

        SharedPreferences sharedPref = getActivity().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        String actualUser = sharedPref.getString("USER", "");
        String retrievedToken = sharedPref.getString("TOKEN", "");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);

        String userEncoded = Base64.getUrlEncoder().encodeToString(actualUser.getBytes());

        MyTaskParams params = new MyTaskParams("/rest/user/", HttpMethod.GET, userEncoded, headers, UserUtil.class);
        Log.d("CENAS", "Cenas e tal");

        try {
            ResponseEntity<UserUtil> r = new RestTask<UserUtil>().execute(params).get();

            Log.d("CENAS", "VAI TENTAR");
            Log.d("CENAS", String.valueOf(r.getStatusCode().value()));
            Log.d("CENAS", "HEADERS" + r.getHeaders().toString());
            Log.d("CENAS", "BODY" + r.getBody().toString());


            if (r.getStatusCode().value() == 200) {

                Log.d("CENAS", "200!!!");

                TextView username = mView.findViewById(R.id.username);
                TextView name = mView.findViewById(R.id.nameValue);
                TextView email = mView.findViewById(R.id.emailValue);
                TextView phone = mView.findViewById(R.id.phoneValue);
                TextView city = mView.findViewById(R.id.cityValue);
                TextView district = mView.findViewById(R.id.districtValue);
                TextView address = mView.findViewById(R.id.addressValue);
                TextView country = mView.findViewById(R.id.countryValue);
                TextView dateBirth = mView.findViewById(R.id.dateBirthValue);
                TextView memberSince = mView.findViewById(R.id.dateRegistValue);

                UserUtil u = r.getBody();
                Log.d("CENAS", u.getName());

                username.setText(u.getUsername());
                name.setText(u.getName());
                email.setText(u.getEmail());
                phone.setText(u.getPhone());
                city.setText(u.getCity());
                district.setText(u.getDistrict());
                address.setText(u.getAddress());
                country.setText(u.getCountry());
                dateBirth.setText(u.getDateOfBirth());

                long timestamp = u.getStart();
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                String dateStr = sdf.format(timestamp);

                memberSince.setText(dateStr);

            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                Toast.makeText(getActivity(), String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Log.e("CENAS", e.toString());
        }
        return mView;
    }
}

