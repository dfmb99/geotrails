package com.example.geotrails.UI;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.BitmapFactory;
import android.hardware.input.InputManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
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
import com.example.geotrails.Utils.Constants;
import com.example.geotrails.Utils.UserNewPassword;
import com.example.geotrails.Utils.UserUtil;
import com.example.geotrails.Utils.cenas;
import com.google.android.gms.maps.MapView;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.squareup.picasso.Picasso;


import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.w3c.dom.Text;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Collections;

import static androidx.core.content.ContextCompat.checkSelfPermission;

public class Fragment_EditProfile extends Fragment {
    Menu action;
    View mView;
    private static final int GALLERY_REQUEST_CODE = 100;

    Uri avatarUri;
    ImageView avatar;
    TextView username;
    EditText email;
    EditText phone;
    EditText city;
    EditText district;
    EditText address;
    TextView memberSince;


    @RequiresApi(api = Build.VERSION_CODES.O)
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
        mView = inflater.inflate(R.layout.profile_edit, container, false);

        avatar = mView.findViewById(R.id.userAvatar);
        username = mView.findViewById(R.id.username);
        email = mView.findViewById(R.id.emailValue);
        phone = mView.findViewById(R.id.phoneValue);
        city = mView.findViewById(R.id.cityValue);
        district = mView.findViewById(R.id.districtValue);
        address = mView.findViewById(R.id.addressValue);
        memberSince = mView.findViewById(R.id.dateRegistValue);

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
        switch (item.getItemId()) {
            case R.id.menu_edit:
                email.setFocusableInTouchMode(true);
                phone.setFocusableInTouchMode(true);
                city.setFocusableInTouchMode(true);
                district.setFocusableInTouchMode(true);
                address.setFocusableInTouchMode(true);
                email.setFocusable(true);
                phone.setFocusable(true);
                city.setFocusable(true);
                district.setFocusable(true);
                address.setFocusable(true);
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
                email.setFocusable(false);
                phone.setFocusable(false);
                city.setFocusable(false);
                district.setFocusable(false);
                address.setFocusable(false);
                imm.hideSoftInputFromWindow(getView().getWindowToken(), 0);
                editProfile();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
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

                UserUtil u = r.getBody();

                //Picasso.with(avatar.getContext()).load(avatarUri).into(avatar);
                username.setText(u.getUsername());
                email.setText(u.getEmail());
                phone.setText(u.getCellPhone());
                city.setText(u.getCity());
                district.setText(u.getDistrict());
                address.setText(u.getAddress());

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

        UserUtil u = new UserUtil(actualUser);
        u.setEmail(email.getText().toString());
        u.setCellPhone(phone.getText().toString());
        u.setCity(city.getText().toString());
        u.setDistrict(district.getText().toString());
        u.setAddress(address.getText().toString());

        MyTaskParams params = new MyTaskParams("/rest/user/update", HttpMethod.PUT, "", u, headers, UserUtil.class);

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

    public void changePassword() {
        SharedPreferences sharedPref = getActivity().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        String actualUser = sharedPref.getString("USER", "");
        String retrievedToken = sharedPref.getString("TOKEN", "");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);

        UserNewPassword u = new UserNewPassword("old","new");

        MyTaskParams params = new MyTaskParams("/rest/user/password/", HttpMethod.PUT, actualUser, u, headers, UserUtil.class);

        try {
            ResponseEntity<UserUtil> r = new RestTask<UserUtil>().execute(params).get();
            if (r.getStatusCode().value() == 200) {
                Toast.makeText(getActivity(), "Password mudada com sucesso!", Toast.LENGTH_SHORT).show();
            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                Toast.makeText(getActivity(), String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Log.e("ERROR", e.toString());
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void eventListeners() {
        final Button deleteButton = mView.findViewById(R.id.deleteAccountButton);
        final ImageView uploadPicture = mView.findViewById(R.id.userAvatar);
        final TextView changePassword = mView.findViewById(R.id.changePwdBox);

        uploadPicture.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_PICK);
                intent.setType("image/*");
                startActivityForResult(intent, GALLERY_REQUEST_CODE);
            }
        });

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
    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == GALLERY_REQUEST_CODE) {
            if (resultCode == getActivity().RESULT_OK) {

                Uri select = data.getData();
                InputStream inputStream = null;
                try {
                    assert select != null;
                    inputStream = getActivity().getContentResolver().openInputStream(select);

                } catch (Exception e) {
                    e.printStackTrace();
                }
                BitmapFactory.decodeStream(inputStream);
                avatar.setImageURI(select);

                SharedPreferences sharedPref = getActivity().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
                String actualUser = sharedPref.getString("USER", "");
                String retrievedToken = sharedPref.getString("TOKEN", "");

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.MULTIPART_FORM_DATA);
                //headers.setAccept(Collections.singletonList(MediaType.MULTIPART_FORM_DATA));
                headers.add("User-Agent", "android");
                headers.add("Authorization", retrievedToken);

                String userEncoded = Base64.getUrlEncoder().encodeToString(actualUser.getBytes());

                File file = new File(String.valueOf(avatarUri));

                MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
                body.add("file", new FileSystemResource(file));

                MyTaskParams params = new MyTaskParams("/rest/user/pic/" + userEncoded, HttpMethod.POST, "", body, headers, Void.class);

                try {
                    ResponseEntity<Void> r = new cenas<Void>().execute(params).get();
                    Log.d("CENAS", String.valueOf(r.getStatusCode().value()));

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
    }
}