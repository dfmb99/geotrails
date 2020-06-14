package com.example.geotrails.UI;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.StrictMode;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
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
import com.example.geotrails.Utils.ChangePwd;
import com.example.geotrails.Utils.UserUtil;
import com.example.geotrails.Network.PhotoRequest;
import com.google.common.io.ByteStreams;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.squareup.picasso.Picasso;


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

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Collections;
import java.util.concurrent.ExecutionException;

public class Fragment_EditProfile extends Fragment {
    Menu action;
    View mView;
    private static final int RESULT_LOAD_IMAGE = 1;

    ImageView avatar;
    TextView username;
    EditText email;
    EditText phone;
    EditText city;
    EditText district;
    EditText address;
    TextView memberSince;

    String oldPwd;
    String newPwd;
    String conPwd;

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

    /**********************************************************************************************/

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
    private void eventListeners() {
        Button deleteButton = mView.findViewById(R.id.deleteAccountButton);
        ImageView uploadPicture = mView.findViewById(R.id.userAvatar);
        TextView changePassword = mView.findViewById(R.id.changePwdBox);

        uploadPicture.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent();
                intent.setType("image/*");
                intent.setAction(Intent.ACTION_GET_CONTENT);
                startActivityForResult(Intent.createChooser(intent, "Pick a picture"), RESULT_LOAD_IMAGE);
            }
        });

        changePassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder dialog = new AlertDialog.Builder(getActivity());
                dialog.setTitle("Choose your new password");

                View mView = getLayoutInflater().inflate(R.layout.dialog_change_password, null);

                final EditText oldPwdBox = mView.findViewById(R.id.oldPwdBox);
                final EditText newPwdBox = mView.findViewById(R.id.newPwdBox);
                final EditText conPwdBox = mView.findViewById(R.id.conPwdBox);

                dialog.setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        oldPwd = oldPwdBox.getText().toString();
                        newPwd = newPwdBox.getText().toString();
                        conPwd = conPwdBox.getText().toString();

                        if (oldPwd.isEmpty() || newPwd.isEmpty() || conPwd.isEmpty()) {
                            Toast.makeText(getActivity(), "Error: Some required fields are empty\n", Toast.LENGTH_SHORT).show();
                        } else if (!newPwd.equals(conPwd)) {
                            Toast.makeText(getActivity(), "Error: Passwords don't match\n", Toast.LENGTH_SHORT).show();
                        } else if (!isValid(newPwd)) {
                            Toast.makeText(getActivity(), "Error: password must have at least:\n.Six or more characters\n.One or more uppercase characters\n.One or more lowercase characters\n.One or more numbers", Toast.LENGTH_SHORT).show();
                        }
                        changePassword(oldPwd, newPwd);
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
        });

        deleteButton.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onClick(final View v) {

                AlertDialog.Builder builder1 = new AlertDialog.Builder(getActivity());
                builder1.setMessage("Tem a certeza que pretende apagar a sua conta?");
                builder1.setCancelable(true);

                builder1.setPositiveButton(
                        "Sim",
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {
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

                                        Intent myIntent = new Intent(v.getContext(), Activity_Login.class);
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

                builder1.setNegativeButton(
                        "Não",
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {
                                dialog.cancel();
                            }
                        });

                AlertDialog alert11 = builder1.create();
                alert11.show();
            }
        });
    }

    /**********************************************************************************************/

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void showUserDetails() {
        SharedPreferences sharedPref = getActivity().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        String actualUser = sharedPref.getString("USER", "");
        String retrievedToken = sharedPref.getString("TOKEN", "");

        Log.d("CENAS", actualUser);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);

        String userEncoded = Base64.getUrlEncoder().encodeToString(actualUser.getBytes());
        Log.d("CENAS", userEncoded);

        MyTaskParams params = new MyTaskParams("/rest/user/", HttpMethod.GET, userEncoded, headers, UserUtil.class);

        try {
            ResponseEntity<UserUtil> r = new RestTask<UserUtil>().execute(params).get();

            if (r.getStatusCode().value() == 200) {

                UserUtil u = r.getBody();

                Picasso.get().load(u.getPhoto()).into(avatar);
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
            } else if (r.getBody() != null) {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                Toast.makeText(getActivity(), String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            } else
                Toast.makeText(getActivity(), String.format("Error: %s", r.getStatusCode()), Toast.LENGTH_SHORT).show();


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

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void changePassword(String oldPwd, String newPwd) {
        SharedPreferences sharedPref = getActivity().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        String actualUser = sharedPref.getString("USER", "");
        String retrievedToken = sharedPref.getString("TOKEN", "");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);

        ChangePwd changePwd = new ChangePwd(actualUser, oldPwd, newPwd);

        MyTaskParams params = new MyTaskParams("/rest/user/password/update", HttpMethod.PUT, "", changePwd, headers, Void.class);

        try {
            ResponseEntity<Void> r = new RestTask<Void>().execute(params).get();
            if (r.getStatusCode().value() == 200) {
                Toast.makeText(getActivity(), "Password alterada com sucesso!", Toast.LENGTH_SHORT).show();
            } else if (r.getStatusCode().value() == 403) {
                Toast.makeText(getActivity(), "Password antiga incorreta!", Toast.LENGTH_SHORT).show();
            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                Toast.makeText(getActivity(), String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Log.e("ERROR", e.toString());
        }
    }

    /**********************************************************************************************/

    @SuppressLint("ResourceType")
    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RESULT_LOAD_IMAGE && resultCode == getActivity().RESULT_OK && data != null) {
            Uri avatarUri = Uri.parse(data.getDataString());

            StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
            StrictMode.setThreadPolicy(policy);

            if (avatarUri != null) {

                //*****************Set image locally*****************

                MultipartEntityBuilder builder = MultipartEntityBuilder.create();
                builder.setMode(HttpMultipartMode.BROWSER_COMPATIBLE);

                File f = new File(avatarUri.getPath());
                FileBody fileBody = new FileBody(f); //image should be a String
                builder.addPart("my_file", fileBody);

                avatar.setImageURI(avatarUri);

                //***************Send image to server***************

                SharedPreferences sharedPref = getActivity().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
                String actualUser = sharedPref.getString("USER", "");
                String retrievedToken = sharedPref.getString("TOKEN", "");

                HttpHeaders headers = new HttpHeaders();
                headers.add("User-Agent", "android");
                headers.add("Authorization", retrievedToken);

                String userEncoded = Base64.getUrlEncoder().encodeToString(actualUser.getBytes());

                try {
                    InputStream inputStream = getActivity().getContentResolver().openInputStream(avatarUri);

                    MyTaskParams params = new MyTaskParams("/rest/user/picraw/" + userEncoded, HttpMethod.POST, "", ByteStreams.toByteArray(inputStream), headers, String.class);

                    ResponseEntity<String> r = new PhotoRequest<String>().execute(params).get();

                    if (r.getStatusCode().value() == 200) {
                        Toast.makeText(getActivity(), "Perfil editado!", Toast.LENGTH_SHORT).show();
                        showUserDetails();
                    } else {
                        JsonObject obj = JsonParser.parseString(r.getBody()).getAsJsonObject();
                        Toast.makeText(getActivity(), String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
                    }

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

    private boolean isValid(String password) {
        if (password.length() < 6) return false;
        int maisculas = 0;
        int minusculas = 0;
        int numeros = 0;
        for (int i = 0; i < password.length(); i++) {
            char ch = password.charAt(i);
            if (ch >= '0' && ch <= '9') numeros++;
            else if (ch >= 'A' && ch <= 'Z') maisculas++;
            else if (ch >= 'a' && ch <= 'z') minusculas++;
        }
        return (maisculas > 0 && minusculas > 0 && numeros > 0);
    }
}