package com.example.geotrails.UI;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.geotrails.R;

public class Fragment_Quiz extends Fragment {

    Button answer1, answer2, answer3, answer4;
    TextView question;
    View mView;

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        initDialog();
        mView = inflater.inflate(R.layout.quiz, container, false);
        eventListeners();
        return mView;
    }
    private void initDialog() {
        AlertDialog.Builder dialog = new AlertDialog.Builder(getActivity());
        dialog.setTitle("Enter the code to the quiz:");

        View mView = getLayoutInflater().inflate(R.layout.dialog_quiz, null);

        dialog.setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                // Init quizz if code is correct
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

    private void eventListeners() {
        question = mView.findViewById(R.id.question);
        answer1 = mView.findViewById(R.id.answer1);
        answer2 = mView.findViewById(R.id.answer2);
        answer3 = mView.findViewById(R.id.answer3);
        answer4 = mView.findViewById(R.id.answer4);

        question.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });

        answer1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });

        answer2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });

        answer3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });

        answer4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });

    }
}