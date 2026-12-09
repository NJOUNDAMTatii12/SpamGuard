package com.supptic.spamguard.network;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    public static final String SERVER_BASE_URL = "https://spamguard.sikapal.org/";
    private static final String PREFERENCES = "api_settings";
    private static final String KEY_BASE_URL = "base_url";
    private static final String KEY_LOCAL_BASE_URL = "local_base_url";
    private static String baseUrl = SERVER_BASE_URL;
    private static ApiService api;

    public static synchronized void initialize(Context context) {
        String savedBaseUrl = preferences(context).getString(KEY_BASE_URL, SERVER_BASE_URL);
        baseUrl = normalizeBaseUrl(savedBaseUrl);
        api = null;
    }

    public static synchronized ApiService getApi() {
        if (api == null) {
            api = createApi(baseUrl);
        }
        return api;
    }

    public static synchronized String getLocalBaseUrl(Context context) {
        return preferences(context).getString(KEY_LOCAL_BASE_URL, "");
    }

    public static synchronized void useServer(Context context) {
        updateBaseUrl(context, SERVER_BASE_URL, false);
    }

    public static synchronized void useLocal(Context context, String url) {
        updateBaseUrl(context, url, true);
    }

    private static void updateBaseUrl(Context context, String url, boolean local) {
        String normalizedUrl = normalizeBaseUrl(url);
        ApiService updatedApi = createApi(normalizedUrl);

        SharedPreferences.Editor editor = preferences(context).edit()
                .putString(KEY_BASE_URL, normalizedUrl);
        if (local) {
            editor.putString(KEY_LOCAL_BASE_URL, normalizedUrl);
        }
        editor.apply();

        baseUrl = normalizedUrl;
        api = updatedApi;
    }

    private static String normalizeBaseUrl(String url) {
        String normalizedUrl = url == null ? "" : url.trim();
        if (normalizedUrl.isEmpty()) {
            throw new IllegalArgumentException("L'URL de l'API est obligatoire.");
        }
        return normalizedUrl.endsWith("/") ? normalizedUrl : normalizedUrl + "/";
    }

    private static ApiService createApi(String url) {
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build();

        return new Retrofit.Builder()
                .baseUrl(url)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService.class);
    }

    private static SharedPreferences preferences(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }
}
