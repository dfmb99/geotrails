package com.example.geotrails.network;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;

import java.util.Map;

public class MyTaskParams<T> {
    private String endpoint;
    private HttpMethod method;
    private String query;
    private Object payload;
    private HttpHeaders headers;
    private Class<T> klass;

    /**
     * Params of server request
     *
     * @param endpoint - url of the server
     * @param method   - method of the request "GET", "POST", "PUT", "DELETE"
     * @param query    - query of request if "GET" method, "" otherwise
     * @param payload  - payload to send to server, null otherwise
     */
    public MyTaskParams(String endpoint, HttpMethod method, String query, Object payload, HttpHeaders headers, Class<T> klass) {
        this.endpoint = endpoint;
        this.method = method;
        this.query = query;
        this.payload = payload;
        this.headers = headers;
        this.klass = klass;
    }

    public MyTaskParams(String endpoint, HttpMethod method, String query, HttpHeaders headers, Class<T> klass) {
        this(endpoint, method, query, null, headers, klass);
    }

    public String getEndpoint() {
        return this.endpoint;
    }

    public HttpMethod getMethod() {
        return this.method;
    }

    public String getQuery() {
        return this.query;
    }

    public Object getPayload() {
        return this.payload;
    }

    public HttpHeaders getHeaders() {
        return this.headers;
    }

    public Class<T> getKlass() {
        return this.klass;
    }
}
