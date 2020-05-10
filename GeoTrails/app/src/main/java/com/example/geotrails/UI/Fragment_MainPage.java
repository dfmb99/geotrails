package com.example.geotrails.UI;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.geotrails.R;

public class Fragment_MainPage extends Fragment {
    View mView;
    RecyclerView recyclerView;
    String s1[], s2[];
    int[] img= new int[]{R.drawable.ic_transfer_within_a_station_black_24dp};

    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mView = inflater.inflate(R.layout.main_page, container, false);

        recyclerView = mView.findViewById(R.id.recyclerView);

        s1 = getResources().getStringArray(R.array.trails_title);
        s2 = getResources().getStringArray(R.array.trails_desc);

        RecyclerViewAdapter myAdapter = new RecyclerViewAdapter(getActivity(), s1, s2, img);
        recyclerView.setAdapter(myAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        return mView;
    }
}
