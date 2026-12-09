package com.supptic.spamguard.network;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    public static final String URL_SERVEUR_HEBERGE = "https://spamguard.sikapal.org/";
    public static final String URL_SERVEUR_LOCAL = "http://10.0.2.2:8000/";

    private static String baseUrl = URL_SERVEUR_HEBERGE;
    private static ApiService api;

    public static synchronized String getBaseUrl() {
        return baseUrl;
    }

    public static synchronized void setBaseUrl(String nouvelleUrl) {
        if (nouvelleUrl != null && !nouvelleUrl.equals(baseUrl)) {
            baseUrl = nouvelleUrl;
            api = null;
        }
    }

    public static synchronized ApiService getApi() {
        if (api == null) {
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(10, TimeUnit.SECONDS)
                    .build();
            api = new Retrofit.Builder()
                    .baseUrl(baseUrl)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(ApiService.class);
        }
        return api;
    }
}
