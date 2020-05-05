package com.example.geotrails.utils;

import android.widget.Button;
import android.widget.TextView;

import com.example.geotrails.R;

public class TimerTask {

    public static void blockButton(final Button button, long ms) {
        button.setEnabled(false);
        button.postDelayed(new Runnable() {
            @Override
            public void run() {
                button.setEnabled(true);
            }
        }, ms);
    }

    public static void blockText(final TextView text, long ms) {
        text.setEnabled(false);
        text.postDelayed(new Runnable() {
            @Override
            public void run() {
                text.setEnabled(true);
            }
        }, ms);
    }

}
