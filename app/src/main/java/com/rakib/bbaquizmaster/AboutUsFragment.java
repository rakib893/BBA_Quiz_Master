package com.rakib.bbaquizmaster;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserInfo;
import com.rakib.bbaquizmaster.databinding.FragmentAboutUsBinding;

public class AboutUsFragment extends Fragment {

    private FragmentAboutUsBinding binding;
    private boolean isBengali = true; 
    private FirebaseAuth mAuth;
    private CategoryManager categoryManager;
    private String remoteAppTitle = "BBA SERIES QUIZ BANK";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAboutUsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mAuth = FirebaseAuth.getInstance();
        categoryManager = new CategoryManager(requireContext());

        loadUserImage();
        loadRemoteConfig();

        binding.btnLang.setOnClickListener(v -> {
            isBengali = !isBengali;
            updateContentSource();
        });

        updateContentSource();
    }

    private void loadRemoteConfig() {
        categoryManager.fetchAppConfig("category_label", new CategoryManager.ConfigFetchListener() {
            @Override
            public void onSuccess(String value) {
                if (value != null && !value.isEmpty()) {
                    remoteAppTitle = value;
                    if (binding != null) updateContentSource();
                }
            }
            @Override
            public void onFailure(String errorMessage) {}
        });
    }

    private void loadUserImage() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null && binding != null) {
            Uri photoUri = user.getPhotoUrl();
            if (photoUri == null) {
                for (UserInfo profile : user.getProviderData()) {
                    if (profile.getProviderId().equals("google.com")) {
                        photoUri = profile.getPhotoUrl();
                        break;
                    }
                }
            }
            Glide.with(this).load(photoUri).circleCrop()
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .placeholder(R.drawable.circle_avatar)
                    .error(R.drawable.circle_avatar)
                    .into(binding.ivUserPersonalized);
        }
    }

    private void updateContentSource() {
        FirebaseUser user = mAuth.getCurrentUser();
        String name = (user != null && user.getDisplayName() != null) ? user.getDisplayName() : "Scholar";

        if (isBengali) {
            binding.tvDedicatedTo.setText("শুধুমাত্র আপনার জন্য, " + name);
            binding.tvAppVersion.setText("ভার্সন ১.০.০");
            binding.tvAboutTitle.setText("আমাদের গল্প");
            binding.tvAboutDescription.setText(remoteAppTitle + " হল বিবিএ শিক্ষার্থীদের একাডেমিক এবং প্রতিযোগিতামূলক যাত্রায় শ্রেষ্ঠত্ব অর্জনের জন্য একটি নিবেদিত প্ল্যাটফর্ম। আমাদের লক্ষ্য হল সারা দেশের ব্যবসায়িক শিক্ষার্থীদের জন্য উচ্চ-মানের শিক্ষামূলক সংস্থান, কুইজ এবং একটি সহযোগিতামূলক শিক্ষার পরিবেশ প্রদান করা।");
            binding.tvDeveloperTitle.setText("ডেভেলপার পরিচিতি");
            binding.tvDeveloperName.setText("রাকিবুল হাসান\nফুল-স্ট্যাক অ্যান্ড্রয়েড ডেভেলপার");
            binding.tvCopyright.setText("© ২০২৪ " + remoteAppTitle + "। সর্বস্বত্ব সংরক্ষিত।");
            binding.btnLang.setText("EN");
        } else {
            binding.tvDedicatedTo.setText("Dedicated to " + name);
            binding.tvAppVersion.setText("Version 1.0.0");
            binding.tvAboutTitle.setText("Our Story");
            binding.tvAboutDescription.setText(remoteAppTitle + " is a dedicated platform designed for BBA students to excel in their academic and competitive journeys. Our mission is to provide high-quality educational resources, quizzes, and a collaborative learning environment.");
            binding.tvDeveloperTitle.setText("Developed By");
            binding.tvDeveloperName.setText("Rakibul Hasan\nFull-Stack Android Developer");
            binding.tvCopyright.setText("© 2024 " + remoteAppTitle + ". All Rights Reserved.");
            binding.btnLang.setText("BN");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
