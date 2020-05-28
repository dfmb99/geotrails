package com.example.geotrails.UI;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.geotrails.R;

public class Fragment_Emergency extends Fragment {

    View mView;
    int[] img = new int[]{R.drawable.ic_emergency_call};
    private static final int REQUEST_CALL = 1;

    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mView = inflater.inflate(R.layout.emergency_page, container, false);

        final TextView emergenciaNacional = mView.findViewById(R.id.emergenciaNacional);
        final TextView saudeVQ = mView.findViewById(R.id.saudeVQ);
        final TextView incendios = mView.findViewById(R.id.incendios);

        emergenciaNacional.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                makePhoneCall(emergenciaNacional.getText().toString());
            }
        });

        saudeVQ.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                makePhoneCall(saudeVQ.getText().toString());
            }
        });

        incendios.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                makePhoneCall(incendios.getText().toString());
            }
        });

        return mView;
    }

    private void makePhoneCall(String phoneNumber) {
        if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.CALL_PHONE}, REQUEST_CALL);
        } else {
            String dial = "tel:" + phoneNumber;
            startActivity(new Intent(Intent.ACTION_CALL, Uri.parse(dial)));
        }
    }
}
