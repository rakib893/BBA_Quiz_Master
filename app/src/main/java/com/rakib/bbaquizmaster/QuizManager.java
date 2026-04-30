package com.rakib.bbaquizmaster;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.annotation.NonNull;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class QuizManager {
    private static final String TAG = "QuizManager";
    private final OkHttpClient httpClient;
    private final String supabaseUrl;
    private final String supabaseKey;
    private final Gson gson;

    public QuizManager(Context context) {
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build();
        
        String url = context.getString(R.string.supabase_url).trim();
        if (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        this.supabaseUrl = url;
        this.supabaseKey = context.getString(R.string.supabase_anon_key).trim();
        this.gson = new Gson();
    }

    public void fetchQuestions(int categoryId, QuizFetchListener listener) {
        // API URL format: questions?category_id=eq.1
        String url = supabaseUrl + "/rest/v1/questions?category_id=eq." + categoryId + "&select=*";
        
        Log.d(TAG, "Requesting Questions for Category ID: " + categoryId);
        Log.d(TAG, "Full URL: " + url);

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + supabaseKey)
                .addHeader("apikey", supabaseKey)
                .addHeader("Accept", "application/json")
                .get()
                .build();

        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                Log.e(TAG, "Network failure: " + e.getMessage());
                new Handler(Looper.getMainLooper()).post(() -> 
                    listener.onFailure("Network Error: " + e.getLocalizedMessage()));
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                final String responseBody = response.body() != null ? response.body().string() : "";
                Log.d(TAG, "Response Code: " + response.code());
                Log.d(TAG, "Response Data: " + responseBody);

                if (response.isSuccessful()) {
                    try {
                        Type listType = new TypeToken<List<Question>>() {}.getType();
                        List<Question> questions = gson.fromJson(responseBody, listType);
                        
                        new Handler(Looper.getMainLooper()).post(() -> {
                            if (questions == null || questions.isEmpty()) {
                                listener.onFailure("No questions found (ID: " + categoryId + "). Table empty?");
                            } else {
                                listener.onSuccess(questions);
                            }
                        });
                    } catch (Exception e) {
                        Log.e(TAG, "Parse error: " + e.getMessage());
                        new Handler(Looper.getMainLooper()).post(() -> listener.onFailure("Data Error: Columns mismatch."));
                    }
                } else {
                    // Ekhane ekhon puro Supabase error body-ti dekhabe
                    new Handler(Looper.getMainLooper()).post(() -> 
                        listener.onFailure("Supabase Error (" + response.code() + "): " + responseBody));
                }
            }
        });
    }

    public interface QuizFetchListener {
        void onSuccess(List<Question> questions);
        void onFailure(String errorMessage);
    }
}
