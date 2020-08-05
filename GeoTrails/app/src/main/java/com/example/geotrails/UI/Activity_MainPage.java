package com.example.geotrails.UI;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.RingtoneManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.RestTask;
import com.example.geotrails.R;
import com.example.geotrails.UI.Groups.Fragment_GeoGroup_main;
import com.example.geotrails.UI.Trails.Activity_TrailDetails;
import com.example.geotrails.UI.Trails.Fragment_Favourites_Trails;
import com.example.geotrails.UI.Trails.Fragment_MyTrails;
import com.example.geotrails.Utils.BadSentiment;
import com.example.geotrails.Utils.NotificationUtil;
import com.example.geotrails.Utils.NotificationsList;
import com.example.geotrails.Utils.SentimentAnalysis;
import com.example.geotrails.Utils.Trail;
import com.example.geotrails.Utils.UserUtil;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.navigation.NavigationView;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.squareup.picasso.Picasso;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.Base64;
import java.util.Collections;
import java.util.Date;

public class Activity_MainPage extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {
    FusedLocationProviderClient mFusedLocationProviderClient;
    private DrawerLayout drawer;
    private long backPressedTime;

    SharedPreferences sharedPref;
    String actualUser;
    String photo;
    String retrievedToken;

    Gson g = new Gson();

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.side_nav);

        sharedPref = Activity_MainPage.this.getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        actualUser = sharedPref.getString("USER", "");
        photo = sharedPref.getString("PHOTO", "");
        retrievedToken = sharedPref.getString("TOKEN", "");

        if (!isInternetConnected())
            showLimitationsAlert();

        if (isUserBanned())
            showBannedAlert();

        mFusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawer = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        checkNotifications();

        View headerView = navigationView.getHeaderView(0);
        TextView navUsername = headerView.findViewById(R.id.header_username);
        navUsername.setText(actualUser);
        ImageView navAvatar = headerView.findViewById(R.id.header_avatar);
        if (photo.equals(""))
            navAvatar.setImageDrawable(getDrawable(R.drawable.profile_picture));
        else
            Picasso.get().load(photo).into(navAvatar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();
        getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new Fragment_MainPage()).commit();
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
        switch (menuItem.getItemId()) {
            case R.id.nav_home:
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new Fragment_MainPage()).commit();
                break;
            case R.id.nav_account:
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new Fragment_EditProfile()).commit();
                break;
            case R.id.geoPoints:
                Intent intent = new Intent(this, Activity_GeoPointsMap.class);
                startActivity(intent);
                break;
            case R.id.daily_trail:
                Trail trail = getDailyTrail();
                Intent dailyTrailIntent = new Intent(this, Activity_TrailDetails.class);
                dailyTrailIntent.putExtra("trail", g.toJson(trail));
                startActivity(dailyTrailIntent);
                break;
            case R.id.metereologia:
                Intent newAct = new Intent(this, Activity_Meteorology.class);
                startActivity(newAct);
                break;
            case R.id.nav_directions:
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new Fragment_MyTrails()).commit();
                break;
            case R.id.favorite_trails:
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new Fragment_Favourites_Trails()).commit();
                break;
            case R.id.geoGroups:
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new Fragment_GeoGroup_main()).commit();
                break;
            case R.id.game_button:
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new Fragment_Game()).commit();
                break;
            case R.id.emergency_numbers:
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new Fragment_Emergency()).commit();
                break;
            case R.id.nav_logout:
                doLogOut();
                break;
        }

        drawer.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onBackPressed() {
        if (backPressedTime + 2000 > System.currentTimeMillis()) {
            this.finishAffinity();
        } else {
            Toast.makeText(Activity_MainPage.this, getString(R.string.pressAgainToExit), Toast.LENGTH_SHORT).show();
        }
        backPressedTime = System.currentTimeMillis();
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void doLogOut() {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);

        MyTaskParams params = new MyTaskParams("/rest/user/", HttpMethod.DELETE, "", headers, UserUtil.class);

        try {
            ResponseEntity<Void> r = new RestTask<Void>().execute(params).get();

            if (r.getStatusCode().value() == 200) {

                sharedPref.edit().clear().commit();

                Toast.makeText(Activity_MainPage.this, getString(R.string.logOutSuccessful), Toast.LENGTH_SHORT).show();

                Intent myIntent = new Intent(this, Activity_Login.class);
                startActivity(myIntent);

            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                Toast.makeText(Activity_MainPage.this, String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Log.e("Exception", e.toString());
        }
        this.finish();
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void checkNotifications() {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);

        String userEncoded = Base64.getUrlEncoder().encodeToString(actualUser.getBytes());

        MyTaskParams params = new MyTaskParams("/rest/user/notifications/", HttpMethod.GET, userEncoded, headers, NotificationsList.class);

        try {
            ResponseEntity<NotificationsList> r = new RestTask<NotificationsList>().execute(params).get();

            if (r.getStatusCode().value() == 200) {

                createNotificationChannel();

                NotificationsList notificationsList = r.getBody();
                for (NotificationUtil notificationUtil : notificationsList.getContents())
                    createNotification(notificationUtil);

            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                Toast.makeText(Activity_MainPage.this, String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Log.e("Exception", e.toString());
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void createNotification(NotificationUtil notificationUtil) {

        deleteNotification(notificationUtil.getId());

        String notificationTitle = null;
        String notificationText = null;
        String people;

        if (notificationUtil.getParams().size() > 1) {
            people = notificationUtil.getParams().get(0)
                    + getString(R.string.andOthers)
                    + (notificationUtil.getParams().size() - 2)
                    + getString(R.string.people);
        } else
            people = notificationUtil.getParams().get(0);

        switch (notificationUtil.getType()) {
            case 0:
                notificationTitle = getString(R.string.newFavourites);
                if (notificationUtil.getParams().size() > 1)
                    notificationText = getString(R.string.followYourTrailPlural);
                else
                    notificationText = getString(R.string.followYourTrailSingular);
                break;
            case 1:
                notificationTitle = getString(R.string.newAnswers);
                if (notificationUtil.getParams().size() > 1)
                    notificationText = getString(R.string.answeredYourQuizPlural);
                else
                    notificationText = getString(R.string.answeredYourQuizSingular);
                break;
            case 2:
                notificationTitle = getString(R.string.newComments);
                if (notificationUtil.getParams().size() > 1)
                    notificationText = getString(R.string.commentYourTrailPlural);
                else
                    notificationText = getString(R.string.commentYourTrailSingular);
                break;
            case 4:
                notificationTitle = getString(R.string.newForumMessage);
                notificationText = getString(R.string.messageInForum);
                break;
            case 5:
                notificationTitle = getString(R.string.newGroupTrail);
                notificationText = getString(R.string.addedTrailToGroup);
                break;
            case 6:
                notificationTitle = getString(R.string.newQuizTrail);
                notificationText = getString(R.string.addedQuizToGroup);
                break;
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "geoTrails_channel")
                .setSmallIcon(R.drawable.logo_final)
                .setContentTitle(notificationTitle)
                .setContentText(people + notificationText + notificationUtil.getTargetName())
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
                .setAutoCancel(true);

        NotificationManagerCompat notificationManagerCompat = NotificationManagerCompat.from(this);

        notificationManagerCompat.notify(100, builder.build());

    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "name";
            String description = "description";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel("geoTrails_channel", name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void deleteNotification(Long notificationId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);

        MyTaskParams params = new MyTaskParams("/rest/user/notifications/" + notificationId, HttpMethod.DELETE, "", headers, Void.class);

        try {
            ResponseEntity<Void> r = new RestTask<Void>().execute(params).get();
            if (r.getStatusCode().value() != 200) {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                Toast.makeText(Activity_MainPage.this, String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("Exception", e.toString());
        }
    }

    public boolean isInternetConnected() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE).getState() == NetworkInfo.State.CONNECTED ||
                connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI).getState() == NetworkInfo.State.CONNECTED)
            return true;
        return false;
    }

    private void showLimitationsAlert() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.offlineTitle))
                .setMessage(getString(R.string.offlineMessage))
                .setPositiveButton(getString(R.string.understand), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                    }
                })
                .create().show();
    }

    private Trail getDailyTrail() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);

        MyTaskParams params = new MyTaskParams("/rest/path/daily", HttpMethod.GET, "", headers, Trail.class);

        try {
            ResponseEntity<Trail> r = new RestTask<Trail>().execute(params).get();
            if (r.getStatusCode().value() == 200) {
                return r.getBody();
            }
        } catch (Exception e) {
            Log.e("Exception", e.toString());
        }
        return null;
    }

    private Trail getTrail(String trailID) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);

        try {
            MyTaskParams params = new MyTaskParams("/rest/path/" + trailID, HttpMethod.GET, "", headers, Trail.class);

            ResponseEntity<Trail> r = new RestTask<Trail>().execute(params).get();

            if (r.getStatusCode().value() == 200)
                return r.getBody();
            else if (r.getStatusCode().value() == 404)
                Toast.makeText(this, String.format(getString(R.string.trailNotExist)), Toast.LENGTH_LONG).show();
            else
                Toast.makeText(this, String.format(getString(R.string.errorOccurred), r.getStatusCode()), Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private boolean isUserBanned() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);
        headers.add("Accept-Language", "pt");

        String userEncoded = Base64.getUrlEncoder().encodeToString(actualUser.getBytes());

        MyTaskParams params = new MyTaskParams("/rest/user/valid/" + userEncoded, HttpMethod.GET, "", headers, Void.class);

        try {
            ResponseEntity<Void> r = new RestTask<Void>().execute(params).get();

            if (r.getStatusCode().value() == 418) {
                return true;
            } else if (r.getStatusCode().value() == 401) {
                sharedPref.getAll().clear();
                this.finish();
            }
        } catch (Exception e) {
            Log.e("ERROR", e.toString());
        }
        return false;
    }

    @SuppressLint("StringFormatMatches")
    @RequiresApi(api = Build.VERSION_CODES.O)
    private void showBannedAlert() {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);
        headers.add("Accept-Language", "pt");

        String userEncoded = Base64.getUrlEncoder().encodeToString(actualUser.getBytes());

        MyTaskParams params = new MyTaskParams("/rest/system/sentiments/reasons/" + userEncoded, HttpMethod.GET, "", headers, SentimentAnalysis.class);

        try {
            ResponseEntity<SentimentAnalysis> r = new RestTask<SentimentAnalysis>().execute(params).get();

            if (r.getStatusCode().value() == 200) {

                SentimentAnalysis sentimentAnalysis = r.getBody();

                String listOfOccurrences = getString(R.string.bannedOccurrencesTitle);

                for (BadSentiment badSentiment : sentimentAnalysis.getOccurrences()) {
                    Date date = new Date(badSentiment.getTimestamp());
                    listOfOccurrences.concat(String.format(getString(R.string.bannedOccurrences), date, badSentiment.getText()));
                }

                String bannedReason = String.format(getString(R.string.bannedReasons), sentimentAnalysis.getCause());
                String bannedOccurrences = String.format(getString(R.string.bannedOccurrencesTitle) + listOfOccurrences);
                String decision = String.format(getString(R.string.bannedDecision), sentimentAnalysis.getDecision());

                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setTitle(getString(R.string.bannedTitle))
                        .setMessage(bannedReason + bannedOccurrences + decision)
                        .setPositiveButton(getString(R.string.understand), new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                Intent intent = new Intent(Activity_MainPage.this, Activity_Login.class);
                                startActivity(intent);
                            }
                        })
                        .create().show();
            } else {
                Toast.makeText(Activity_MainPage.this, String.format(getString(R.string.errorOccurred), r.getStatusCode().value()), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("ERROR", e.toString());
        }
    }

}