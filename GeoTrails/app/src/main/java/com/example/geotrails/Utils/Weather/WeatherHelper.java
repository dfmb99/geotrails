package com.example.geotrails.Utils.Weather;

import android.util.Log;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;

public class WeatherHelper {

    static String stream = null;

    public WeatherHelper() {
    }

    public String getHTTPData(String urlString) {
        try {
            URL url = new URL(urlString);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            if (httpURLConnection.getResponseCode() == 200) {
                Log.d("CENAS", "PEDIDO CORRETO");
                BufferedReader r = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = r.readLine()) != null)
                    sb.append(line);
                stream = sb.toString();
                httpURLConnection.disconnect();
            }
            Log.d("CENAS", "PEDIDO INCORRETO1");

        } catch (MalformedURLException e) {
            Log.d("CENAS", "PEDIDO INCORRETO2");
            e.printStackTrace();
        } catch (IOException e) {
            Log.d("CENAS", "PEDIDO INCORRETO3");
            e.printStackTrace();
        }

        return stream;
    }
}
