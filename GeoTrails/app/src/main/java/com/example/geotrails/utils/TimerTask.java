package com.example.geotrails.utils;
import android.widget.Button;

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
}
