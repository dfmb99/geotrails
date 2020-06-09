package com.example.geotrails.Network;

import android.os.AsyncTask;
import android.util.Log;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Utils.Constants;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.FormHttpMessageConverter;
import org.springframework.http.converter.json.GsonHttpMessageConverter;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

public class PhotoRequest<T> extends AsyncTask<MyTaskParams, Void, ResponseEntity<T>> {

    @Override
    protected ResponseEntity<T> doInBackground(MyTaskParams... args) {

        final MyTaskParams params = args[0];
        String endpoint = params.getEndpoint();
        HttpMethod method = params.getMethod();
        String query = params.getQuery();
        Object payload = params.getPayload();

        //Converter
        RestTemplate restTemplate = new RestTemplate(true);
        //restTemplate.getMessageConverters().add(new FormHttpMessageConverter());

        //Headers
        HttpEntity<Object> requestEntity = null;
        if (payload != null) {
            requestEntity = new HttpEntity<>(payload, args[0].getHeaders());
        } else{
            requestEntity = new HttpEntity<>(args[0].getHeaders());
        }

        try {
            return restTemplate.exchange(Constants.URL + endpoint + query, method, requestEntity, params.getKlass());
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            return new ResponseEntity<T>(e.getStatusCode());
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<T>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}