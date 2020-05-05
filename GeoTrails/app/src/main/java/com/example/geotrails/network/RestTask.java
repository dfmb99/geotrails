package com.example.geotrails.network;

import android.os.AsyncTask;
import android.util.Log;
import com.example.geotrails.utils.Constants;

import org.apache.http.params.HttpParams;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.json.GsonHttpMessageConverter;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;

public class RestTask extends AsyncTask<MyTaskParams, Void, ResponseEntity> {

    @Override
    protected ResponseEntity doInBackground(MyTaskParams... args) {

        final MyTaskParams params = args[0];
        String endpoint = params.getEndpoint();
        HttpMethod method = params.getMethod();
        String query = params.getQuery();
        Object payload = params.getPayload();

        //Converter
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.getMessageConverters().add(new GsonHttpMessageConverter());

        //Headers
        HttpEntity<Object> requestEntity = null;
        if (payload != null) {
            requestEntity = new HttpEntity<>(payload, args[0].getHeaders());
        }

        try {
            return restTemplate.exchange(Constants.URL + endpoint + query, method, requestEntity, Object.class);
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            return new ResponseEntity<>(e.getResponseBodyAsString(), e.getStatusCode());
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    protected void onPostExecute(ResponseEntity result) {
        Log.d("Server Request", String.format("Status Code: %s", result.getStatusCode().toString()));
        Log.d("Response Request", String.format("Response: %s", result.getBody().toString()));
    }
}
