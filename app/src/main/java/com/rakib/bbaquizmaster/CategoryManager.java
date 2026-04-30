package com.rakib.bbaquizmaster;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.annotation.NonNull;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.google.gson.annotations.SerializedName;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class CategoryManager {

    private static final String TAG = "CategoryManager";
    private final OkHttpClient httpClient;
    private final String supabaseUrl;
    private final String supabaseKey;
    private final Gson gson;

    public CategoryManager(Context context) {
        this.httpClient = new OkHttpClient();
        this.supabaseUrl = context.getString(R.string.supabase_url).trim();
        this.supabaseKey = context.getString(R.string.supabase_anon_key).trim();
        this.gson = new Gson();
    }

    public void fetchCategories(CategoryFetchListener listener) {
        String baseUrl = supabaseUrl.endsWith("/") ? supabaseUrl.substring(0, supabaseUrl.length() - 1) : supabaseUrl;
        // ডাটা আইডি অনুযায়ী ক্রমানুসারে আনার জন্য order=id.asc যোগ করা হয়েছে
        String url = baseUrl + "/rest/v1/categories?select=*&order=id.asc";

        Log.d(TAG, "Fetching Categories from: " + url);

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + supabaseKey)
                .addHeader("apikey", supabaseKey)
                .addHeader("Content-Type", "application/json")
                .get()
                .build();

        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                Log.e(TAG, "Category Fetch Failed: " + e.getMessage());
                new Handler(Looper.getMainLooper()).post(() -> listener.onFailure(e.getMessage()));
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                String responseBody = response.body() != null ? response.body().string() : "";
                if (response.isSuccessful()) {
                    try {
                        Type listType = new TypeToken<List<Category>>() {}.getType();
                        List<Category> categories = gson.fromJson(responseBody, listType);
                        new Handler(Looper.getMainLooper()).post(() -> 
                            listener.onSuccess(categories != null ? categories : new ArrayList<>()));
                    } catch (Exception e) {
                        Log.e(TAG, "JSON Parse Error: " + e.getMessage());
                        new Handler(Looper.getMainLooper()).post(() -> listener.onFailure("Data Error"));
                    }
                } else {
                    new Handler(Looper.getMainLooper()).post(() -> 
                        listener.onFailure("Server Error: " + response.code()));
                }
                response.close();
            }
        });
    }

    public void fetchAppConfig(String configKey, ConfigFetchListener listener) {
        String baseUrl = supabaseUrl.endsWith("/") ? supabaseUrl.substring(0, supabaseUrl.length() - 1) : supabaseUrl;
        String url = baseUrl + "/rest/v1/app_config?select=value&key=eq." + configKey;

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + supabaseKey)
                .addHeader("apikey", supabaseKey)
                .addHeader("Content-Type", "application/json")
                .get()
                .build();

        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                new Handler(Looper.getMainLooper()).post(() -> listener.onFailure(e.getMessage()));
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                String responseBody = response.body() != null ? response.body().string() : "";
                if (response.isSuccessful()) {
                    try {
                        Type listType = new TypeToken<List<AppConfig>>() {}.getType();
                        List<AppConfig> configs = gson.fromJson(responseBody, listType);
                        if (configs != null && !configs.isEmpty()) {
                            new Handler(Looper.getMainLooper()).post(() -> listener.onSuccess(configs.get(0).value));
                        } else {
                            new Handler(Looper.getMainLooper()).post(() -> listener.onSuccess(null));
                        }
                    } catch (Exception e) {
                        new Handler(Looper.getMainLooper()).post(() -> listener.onFailure("Data Error"));
                    }
                } else {
                    new Handler(Looper.getMainLooper()).post(() -> listener.onFailure("Server Error: " + response.code()));
                }
                response.close();
            }
        });
    }

    public interface CategoryFetchListener {
        void onSuccess(List<Category> categories);
        void onFailure(String errorMessage);
    }

    public interface ConfigFetchListener {
        void onSuccess(String value);
        void onFailure(String errorMessage);
    }

    private static class AppConfig {
        @SerializedName("value")
        String value;
    }
}
