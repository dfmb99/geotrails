package com.example.geotrails.Utils;

import android.widget.Button;
import android.widget.TextView;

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
