package com.example.geotrails.UI;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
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
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.PhotoRequest;
import com.example.geotrails.Network.RestTask;
import com.example.geotrails.R;
import com.example.geotrails.Utils.ChangePwd;
import com.example.geotrails.Utils.UserUtil;
import com.google.common.io.ByteStreams;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.squareup.picasso.Picasso;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;

public class Fragment_EditProfile extends Fragment {
    Menu action;
    View mView;
    private static final int RESULT_LOAD_IMAGE = 1;

    SharedPreferences sharedPref;
    String actualUser, retrievedToken, oldPwd, newPwd, conPwd;

    ImageView avatar;
    TextView username, memberSince;
    EditText email, phone, address;
    Spinner country, city;

    UserUtil u;

    Map<String, String[]> countryFile;
    Gson g = new Gson();

    @RequiresApi(api = Build.VERSION_CODES.O)
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
        mView = inflater.inflate(R.layout.profile_edit, container, false);

        sharedPref = getActivity().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        actualUser = sharedPref.getString("USER", "");
        retrievedToken = sharedPref.getString("TOKEN", "");

        loadJsonData();

        avatar = mView.findViewById(R.id.userAvatar);
        username = mView.findViewById(R.id.username);
        email = mView.findViewById(R.id.emailValue);
        phone = mView.findViewById(R.id.phoneValue);
        city = mView.findViewById(R.id.cityValue);
        country = mView.findViewById(R.id.countryValue);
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
        enableEdit(false);
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        InputMethodManager imm = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
        switch (item.getItemId()) {
            case R.id.menu_edit:
                enableEdit(true);

                imm.toggleSoftInput(InputMethodManager.SHOW_FORCED, InputMethodManager.HIDE_IMPLICIT_ONLY);

                return true;
            case R.id.menu_save:
                enableEdit(false);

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
                startActivityForResult(Intent.createChooser(intent, getString(R.string.pickPicture)), RESULT_LOAD_IMAGE);
            }
        });

        changePassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder dialog = new AlertDialog.Builder(getActivity());
                dialog.setTitle(getString(R.string.choosePwd));

                View mView = getLayoutInflater().inflate(R.layout.dialog_change_password, null);

                final EditText oldPwdBox = mView.findViewById(R.id.oldPwdBox);
                final EditText newPwdBox = mView.findViewById(R.id.newPwdBox);
                final EditText conPwdBox = mView.findViewById(R.id.conPwdBox);

                dialog.setPositiveButton(getString(R.string.confirm), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        oldPwd = oldPwdBox.getText().toString();
                        newPwd = newPwdBox.getText().toString();
                        conPwd = conPwdBox.getText().toString();

                        if (oldPwd.isEmpty() || newPwd.isEmpty() || conPwd.isEmpty()) {
                            Toast.makeText(getActivity(), getString(R.string.someFiledsEmpty), Toast.LENGTH_SHORT).show();
                        } else if (!newPwd.equals(conPwd)) {
                            Toast.makeText(getActivity(), getString(R.string.pwdsUnMatch), Toast.LENGTH_SHORT).show();
                        } else if (!isValid(newPwd)) {
                            Toast.makeText(getActivity(), getString(R.string.invalidPassword), Toast.LENGTH_SHORT).show();
                        }
                        changePassword(oldPwd, newPwd);
                    }
                });
                dialog.setNegativeButton(getString(R.string.cancel), new DialogInterface.OnClickListener() {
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
                builder1.setMessage(getString(R.string.sureDeleteAccount));
                builder1.setCancelable(true);

                builder1.setPositiveButton(
                        getString(R.string.yes),
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {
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

                                        sharedPref.edit().clear().commit();

                                        Toast.makeText(getContext(), String.format(getString(R.string.deletedAccount)), Toast.LENGTH_SHORT).show();

                                        Intent myIntent = new Intent(v.getContext(), Activity_Login.class);
                                        startActivityForResult(myIntent, 0);

                                    } else {
                                        JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                                        Toast.makeText(getActivity(), String.format(getString(R.string.errorMessage), obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
                                    }

                                } catch (Exception e) {
                                    Log.e("Exception", e.toString());
                                }
                            }
                        });

                builder1.setNegativeButton(
                        getString(R.string.no),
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
        username.setText(actualUser);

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

                u = r.getBody();

                if (u.getPhoto() == "" || u.getPhoto() == null)
                    avatar.setImageDrawable(this.getResources().getDrawable(R.drawable.profile_picture));
                else
                    Picasso.get().load(u.getPhoto()).into(avatar);

                username.setText(u.getUsername());
                email.setText(u.getEmail());
                phone.setText(u.getCellPhone());
                address.setText(u.getAddress());
                loadSpinners();

                long timestamp = u.getStart();
                SimpleDateFormat sdf = new SimpleDateFormat(getString(R.string.dateFormat));
                String dateStr = sdf.format(timestamp);

                memberSince.setText(dateStr);
            } else if (r.getBody() != null) {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                Toast.makeText(getActivity(), String.format(getString(R.string.errorMessage), obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            } else
                Toast.makeText(getActivity(), String.format(getString(R.string.errorOccurred), r.getStatusCode()), Toast.LENGTH_SHORT).show();


        } catch (Exception e) {
            Log.e("ERROR", e.toString());
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void editProfile() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);

        UserUtil u = new UserUtil(actualUser);
        u.setEmail(email.getText().toString());
        u.setCellPhone(phone.getText().toString());
        u.setCity(city.getSelectedItem().toString());
        u.setCountry(country.getSelectedItem().toString());
        u.setAddress(address.getText().toString());

        MyTaskParams params = new MyTaskParams("/rest/user/update", HttpMethod.PUT, "", u, headers, UserUtil.class);

        try {
            ResponseEntity<UserUtil> r = new RestTask<UserUtil>().execute(params).get();
            if (r.getStatusCode().value() == 200) {
                Toast.makeText(getActivity(), getString(R.string.editedProfile), Toast.LENGTH_SHORT).show();
                showUserDetails();
            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                Toast.makeText(getActivity(), String.format(getString(R.string.errorMessage), obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Log.e("ERROR", e.toString());
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void changePassword(String oldPwd, String newPwd) {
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
                Toast.makeText(getActivity(), getString(R.string.pwdChanged), Toast.LENGTH_SHORT).show();
            } else if (r.getStatusCode().value() == 403) {
                Toast.makeText(getActivity(), getString(R.string.oldPwdIncorrect), Toast.LENGTH_SHORT).show();
            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                Toast.makeText(getActivity(), String.format(getString(R.string.errorMessage), obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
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
                avatar.setImageURI(avatarUri);

                //***************Send image to server***************
                HttpHeaders headers = new HttpHeaders();
                headers.add("User-Agent", "android");
                headers.add("Authorization", retrievedToken);

                String userEncoded = Base64.getUrlEncoder().encodeToString(actualUser.getBytes());

                try {
                    InputStream inputStream = getActivity().getContentResolver().openInputStream(avatarUri);

                    MyTaskParams params = new MyTaskParams("/rest/user/picraw/" + userEncoded, HttpMethod.POST, "", ByteStreams.toByteArray(inputStream), headers, String.class);

                    ResponseEntity<String> r = new PhotoRequest<String>().execute(params).get();

                    if (r.getStatusCode().value() == 200) {
                        Toast.makeText(getActivity(), getString(R.string.editedProfile), Toast.LENGTH_SHORT).show();
                        showUserDetails();
                    } else {
                        JsonObject obj = JsonParser.parseString(r.getBody()).getAsJsonObject();
                        Toast.makeText(getActivity(), String.format(getString(R.string.errorMessage), obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
                    }

                } catch (InterruptedException | ExecutionException | IOException e) {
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

    private void enableEdit(boolean x) {
        action.findItem(R.id.menu_edit).setVisible(!x);
        action.findItem(R.id.menu_save).setVisible(x);
        email.setFocusableInTouchMode(x);
        phone.setFocusableInTouchMode(x);
        city.setFocusableInTouchMode(x);
        country.setFocusableInTouchMode(x);
        address.setFocusableInTouchMode(x);
        email.setFocusable(x);
        phone.setFocusable(x);
        city.setEnabled(x);
        country.setEnabled(x);
        address.setFocusable(x);
    }

    private void loadSpinners() {
        String[] countryList = countryFile.keySet().toArray(new String[0]);
        String[] cityList = {getString(R.string.chooseaCountryFirst)};

        ArrayAdapter<String> countryAdapter = new ArrayAdapter<>(getActivity(), android.R.layout.simple_spinner_dropdown_item, countryList);
        ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(getActivity(), android.R.layout.simple_spinner_dropdown_item, cityList);

        country.setAdapter(countryAdapter);
        city.setAdapter(cityAdapter);

        country.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (country.getSelectedItemPosition() != 0)
                    getCity();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        if (u.getCountry() != null) {
            country.setSelection(getIndex(countryFile.keySet(), u.getCountry()));
            getCity();
        }
    }

    private void getCity() {
        String[] cities = countryFile.get(country.getSelectedItem().toString());
        ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(getActivity(), android.R.layout.simple_spinner_dropdown_item, cities);

        city.setAdapter(cityAdapter);
    }

    private static int getIndex(Set<? extends Object> set, Object value) {
        int result = 0;
        for (Object entry : set) {
            if (entry.equals(value)) return result;
            result++;
        }
        return -1;
    }

    private void loadJsonData() {
        Type countriesType = new TypeToken<Map<String, String[]>>() {
        }.getType();

        String jsonString = null;
        try {
            InputStream is = getActivity().getAssets().open("countries.json");

            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();

            jsonString = new String(buffer, "UTF-8");
            countryFile = g.fromJson(jsonString, countriesType);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}