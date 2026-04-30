package com.rakib.bbaquizmaster;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ProfileManager {

    private final Context context;
    private final FirebaseAuth mAuth;
    private final OkHttpClient httpClient;
    private final String supabaseUrl;
    private final String supabaseKey;

    public ProfileManager(Context context) {
        this.context = context;
        this.mAuth = FirebaseAuth.getInstance();
        this.httpClient = new OkHttpClient();
        this.supabaseUrl = context.getString(R.string.supabase_url);
        this.supabaseKey = context.getString(R.string.supabase_anon_key);
    }

    public Intent getCropIntent(@NonNull Uri sourceUri) {
        String userId = mAuth.getUid();
        String destFileName = "Profile_" + (userId != null ? userId : System.currentTimeMillis()) + ".jpg";
        Uri destUri = Uri.fromFile(new File(context.getCacheDir(), destFileName));

        UCrop.Options options = new UCrop.Options();
        options.setCircleDimmedLayer(true);
        options.setShowCropGrid(false);
        options.setToolbarTitle("Customize picture");
        options.setToolbarColor(ContextCompat.getColor(context, R.color.black));
        options.setStatusBarColor(ContextCompat.getColor(context, R.color.black));
        options.setToolbarWidgetColor(ContextCompat.getColor(context, R.color.white));
        options.setRootViewBackgroundColor(ContextCompat.getColor(context, R.color.black));
        options.setActiveControlsWidgetColor(ContextCompat.getColor(context, R.color.blue_500));
        options.setCompressionQuality(90);
        options.setCompressionFormat(Bitmap.CompressFormat.JPEG);

        return UCrop.of(sourceUri, destUri)
                .withAspectRatio(1, 1)
                .withMaxResultSize(1080, 1080)
                .withOptions(options)
                .getIntent(context);
    }

    public void uploadImage(Uri imageUri, ProfileUpdateListener listener) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            if (listener != null) listener.onFailure("User not authenticated.");
            return;
        }

        File file = new File(imageUri.getPath());
        String fileName = user.getUid() + ".jpg";
        String uploadUrl = supabaseUrl + "/storage/v1/object/profile_images/" + fileName;

        byte[] fileData = readFileToByteArray(file);
        if (fileData == null) {
            if (listener != null) listener.onFailure("Error reading image file.");
            return;
        }

        RequestBody requestBody = RequestBody.create(fileData, MediaType.parse("image/jpeg"));

        Request request = new Request.Builder()
                .url(uploadUrl)
                .addHeader("Authorization", "Bearer " + supabaseKey)
                .addHeader("apikey", supabaseKey)
                .addHeader("Content-Type", "image/jpeg")
                .addHeader("x-upsert", "true")
                .post(requestBody)
                .build();

        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                new Handler(Looper.getMainLooper()).post(() -> 
                    listener.onFailure("Upload failed: " + e.getMessage()));
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if (response.isSuccessful()) {
                    String publicUrl = supabaseUrl + "/storage/v1/object/public/profile_images/" + fileName + "?t=" + System.currentTimeMillis();
                    new Handler(Looper.getMainLooper()).post(() -> 
                        updateFirebaseProfile(Uri.parse(publicUrl), listener));
                } else {
                    String error = response.body() != null ? response.body().string() : "Unknown error";
                    new Handler(Looper.getMainLooper()).post(() -> 
                        listener.onFailure("Supabase Error: " + error));
                }
                response.close();
            }
        });
    }

    public void deleteImageFromSupabase(ProfileUpdateListener listener) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        String fileName = user.getUid() + ".jpg";
        String deleteUrl = supabaseUrl + "/storage/v1/object/profile_images/" + fileName;

        Request request = new Request.Builder()
                .url(deleteUrl)
                .addHeader("Authorization", "Bearer " + supabaseKey)
                .addHeader("apikey", supabaseKey)
                .delete()
                .build();

        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {}

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) {
                response.close();
            }
        });

        // Firebase-এ ফটো নাল করে জিমেইল ফটো ফিরিয়ে আনা
        updateFirebaseProfile(null, listener);
    }

    private byte[] readFileToByteArray(File file) {
        int size = (int) file.length();
        byte[] bytes = new byte[size];
        try (FileInputStream fis = new FileInputStream(file)) {
            fis.read(bytes, 0, size);
            return bytes;
        } catch (IOException e) {
            return null;
        }
    }

    private void updateFirebaseProfile(Uri downloadUri, ProfileUpdateListener listener) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                .setPhotoUri(downloadUri)
                .build();

        user.updateProfile(profileUpdates).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                user.reload().addOnCompleteListener(reloadTask -> {
                    if (listener != null) listener.onSuccess(downloadUri);
                });
            } else {
                if (listener != null) listener.onFailure("Failed to sync profile data.");
            }
        });
    }

    public interface ProfileUpdateListener {
        void onSuccess(Uri uri);
        void onFailure(String errorMessage);
    }
}
