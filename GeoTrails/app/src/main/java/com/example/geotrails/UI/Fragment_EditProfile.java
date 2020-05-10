package com.example.geotrails.UI;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.hardware.input.InputManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethod;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.RestTask;
import com.example.geotrails.R;
import com.example.geotrails.Utils.UserUtil;
import com.google.android.gms.maps.MapView;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Collections;

public class Fragment_EditProfile extends Fragment {
    Menu action;
    View mView;

    @RequiresApi(api = Build.VERSION_CODES.O)
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
        mView = inflater.inflate(R.layout.profile_edit, container, false);
        eventListeners();
        showUserDetails();
        return mView;
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.action_edit_menu, menu);
        super.onCreateOptionsMenu(menu, inflater);
        action = menu;
        action.findItem(R.id.menu_save).setVisible(false);
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        InputMethodManager imm = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
        EditText email = mView.findViewById(R.id.emailValue);
        EditText phone = mView.findViewById(R.id.phoneValue);
        EditText city = mView.findViewById(R.id.cityValue);
        EditText district = mView.findViewById(R.id.districtValue);
        EditText address = mView.findViewById(R.id.addressValue);
        EditText country = mView.findViewById(R.id.countryValue);
        switch (item.getItemId()) {
            case R.id.menu_edit:
                email.setFocusableInTouchMode(true);
                phone.setFocusableInTouchMode(true);
                city.setFocusableInTouchMode(true);
                district.setFocusableInTouchMode(true);
                address.setFocusableInTouchMode(true);
                country.setFocusableInTouchMode(true);
                email.setFocusable(true);
                phone.setFocusable(true);
                city.setFocusable(true);
                district.setFocusable(true);
                address.setFocusable(true);
                country.setFocusable(true);
                imm.toggleSoftInput(InputMethodManager.SHOW_FORCED, InputMethodManager.HIDE_IMPLICIT_ONLY);
                action.findItem(R.id.menu_edit).setVisible(false);
                action.findItem(R.id.menu_save).setVisible(true);
                return true;
            case R.id.menu_save:
                // Update user

                action.findItem(R.id.menu_edit).setVisible(true);
                action.findItem(R.id.menu_save).setVisible(false);

                email.setFocusableInTouchMode(false);
                phone.setFocusableInTouchMode(false);
                city.setFocusableInTouchMode(false);
                district.setFocusableInTouchMode(false);
                address.setFocusableInTouchMode(false);
                country.setFocusableInTouchMode(false);
                email.setFocusable(false);
                phone.setFocusable(false);
                city.setFocusable(false);
                district.setFocusable(false);
                address.setFocusable(false);
                country.setFocusable(false);
                imm.hideSoftInputFromWindow(getView().getWindowToken(), 0);
                editProfile();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void eventListeners() {
        final Button deleteButton = mView.findViewById(R.id.deleteAccountButton);
        deleteButton.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onClick(View v) {
                SharedPreferences sharedPref = getActivity().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
                String actualUser = sharedPref.getString("USER", "");
                String retrievedToken = sharedPref.getString("TOKEN", "");

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
                headers.add("User-Agent", "android");
                headers.add("Authorization", retrievedToken);

                String userEncoded = Base64.getUrlEncoder().encodeToString(actualUser.getBytes());

                MyTaskParams params = new MyTaskParams("/rest/user/", HttpMethod.DELETE, userEncoded, headers, UserUtil.class);

                try {
                    ResponseEntity<Void> r = new RestTask<Void>().execute(params).get();

                    if (r.getStatusCode().value() == 200) {

                        SharedPreferences preferences = getActivity().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
                        preferences.edit().clear().commit();

                        Toast.makeText(getContext(), String.format("Successfully deleted account"), Toast.LENGTH_SHORT).show();

                        Intent myIntent = new Intent(v.getContext(), MainPage.class);
                        startActivityForResult(myIntent, 0);

                    } else {
                        JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                        Toast.makeText(getActivity(), String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
                    }

                } catch (Exception e) {
                    Log.e("Exception", e.toString());
                }
            }
        });
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void showUserDetails() {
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

        try {
            ResponseEntity<UserUtil> r = new RestTask<UserUtil>().execute(params).get();

            if (r.getStatusCode().value() == 200) {

                TextView username = mView.findViewById(R.id.username);
                EditText email = mView.findViewById(R.id.emailValue);
                EditText phone = mView.findViewById(R.id.phoneValue);
                EditText city = mView.findViewById(R.id.cityValue);
                EditText district = mView.findViewById(R.id.districtValue);
                EditText address = mView.findViewById(R.id.addressValue);
                EditText country = mView.findViewById(R.id.countryValue);
                TextView memberSince = mView.findViewById(R.id.dateRegistValue);

                UserUtil u = r.getBody();

                username.setText(u.getUsername());
                email.setHint(u.getEmail());
                phone.setHint(u.getPhone());
                city.setHint(u.getCity());
                district.setHint(u.getDistrict());
                address.setHint(u.getAddress());
                country.setHint(u.getCountry());

                long timestamp = u.getStart();
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                String dateStr = sdf.format(timestamp);

                memberSince.setText(dateStr);

            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                Toast.makeText(getActivity(), String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Log.e("ERROR", e.toString());
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void editProfile() {
        SharedPreferences sharedPref = getActivity().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        String actualUser = sharedPref.getString("USER", "");
        String retrievedToken = sharedPref.getString("TOKEN", "");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);

        String userEncoded = Base64.getUrlEncoder().encodeToString(actualUser.getBytes());

        EditText email = mView.findViewById(R.id.emailValue);
        EditText phone = mView.findViewById(R.id.phoneValue);
        EditText city = mView.findViewById(R.id.cityValue);
        EditText district = mView.findViewById(R.id.districtValue);
        EditText address = mView.findViewById(R.id.addressValue);
        EditText country = mView.findViewById(R.id.countryValue);
        UserUtil u = new UserUtil();
        if(email.getText().toString() != "")
            u.setEmail(email.getText().toString());
        if(phone.getText().toString() != "")
            u.setCellPhone(phone.getText().toString());
        if(city.getText().toString() != "")
            u.setCity(city.getText().toString());
        if(district.getText().toString() != "")
            u.setDistrict(district.getText().toString());
        if(address.getText().toString() != "")
            u.setAddress(address.getText().toString());
        if(country.getText().toString() != "")
            u.setCountry(country.getText().toString());

        MyTaskParams params = new MyTaskParams("/rest/user/update/", HttpMethod.PUT, userEncoded, u, headers, UserUtil.class);

        try {
            ResponseEntity<UserUtil> r = new RestTask<UserUtil>().execute(params).get();

            if (r.getStatusCode().value() == 200) {
                Toast.makeText(getActivity(), "Perfil editado!", Toast.LENGTH_SHORT).show();
                showUserDetails();
            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                Toast.makeText(getActivity(), String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Log.e("ERROR", e.toString());
        }
    }

}
