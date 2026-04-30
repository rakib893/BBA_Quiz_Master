package com.rakib.bbaquizmaster;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.rakib.bbaquizmaster.databinding.FragmentHomeBinding;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private CategoryAdapter categoryAdapter;
    private CategoryManager categoryManager;
    private List<Category> categoryList = new ArrayList<>();
    private boolean isBengali = true;
    private String remoteCategoryLabel = "";
    private SharedPreferences sharedPreferences;
    private Gson gson = new Gson();
    
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();
        
        sharedPreferences = requireActivity().getSharedPreferences("AppSettings", Context.MODE_PRIVATE);
        isBengali = sharedPreferences.getBoolean("isBengali", true);
        remoteCategoryLabel = sharedPreferences.getString("cached_label", "");
        
        categoryManager = new CategoryManager(requireContext());
        setupRecyclerView();
        
        loadOfflineCategories();
        loadAppConfig();
        loadCategories();
        
        // ফায়ারবেস থেকে ইউজার স্ট্যাটাস এবং র‍্যাঙ্ক লোড করা
        fetchUserStatsAndRank();

        binding.btnLangHome.setOnClickListener(v -> {
            isBengali = !isBengali;
            sharedPreferences.edit().putBoolean("isBengali", isBengali).apply();
            updateLanguage();
        });
        
        updateLanguage();
    }

    private void fetchUserStatsAndRank() {
        String currentUid = mAuth.getUid();
        if (currentUid == null) return;

        // ১. ইউজারের পয়েন্ট এবং কুইজ সংখ্যা লোড
        mDatabase.child("users").child(currentUid).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Long pointsVal = snapshot.child("points").getValue(Long.class);
                    long points = (pointsVal != null) ? pointsVal : 0L;
                    
                    Long playedVal = snapshot.child("played").getValue(Long.class);
                    long played = (playedVal != null) ? playedVal : 0L;

                    binding.tvScore.setText(String.valueOf(points));
                    binding.tvQuizzes.setText(String.valueOf(played));
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        // ২. র‍্যাঙ্ক এবং টোটাল প্লেয়ার গণনা
        mDatabase.child("users").orderByChild("points").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Long> allPoints = new ArrayList<>();
                long myPoints = 0;

                for (DataSnapshot userSnap : snapshot.getChildren()) {
                    Long p = userSnap.child("points").getValue(Long.class);
                    long pts = (p != null) ? p : 0;
                    allPoints.add(pts);
                    if (userSnap.getKey().equals(currentUid)) {
                        myPoints = pts;
                    }
                }

                // র‍্যাঙ্ক ক্যালকুলেশন (পয়েন্ট অনুযায়ী সর্ট করে)
                Collections.sort(allPoints, Collections.reverseOrder());
                int rank = allPoints.indexOf(myPoints) + 1;

                if (binding != null) {
                    binding.tvRank.setText("#" + rank);
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void updateLanguage() {
        if (binding == null) return;
        if (isBengali) {
            binding.btnLangHome.setText("EN");
            binding.tvWelcome.setText("✨ “সঠিক পরিকল্পনাই সাফল্যের দৃঢ় স্তম্ভ” ✨");
            binding.labelPoints.setText("পয়েন্ট");
            binding.labelRank.setText("র‍্যাঙ্ক");
            binding.labelPlayed.setText("খেলেছেন");
            binding.tvCategoryLabel.setText(remoteCategoryLabel.isEmpty() ? "বিবিএ সিরিজ কুইজ ব্যাংক" : remoteCategoryLabel);
        } else {
            binding.btnLangHome.setText("BN");
            binding.tvWelcome.setText("✨\"Proper planning is the firm pillar of success\"✨");
            binding.labelPoints.setText("Points");
            binding.labelRank.setText("Rank");
            binding.labelPlayed.setText("Played");
            binding.tvCategoryLabel.setText("BBA SERIES QUIZ BANK");
        }
    }

    private void setupRecyclerView() {
        categoryAdapter = new CategoryAdapter(requireContext(), categoryList);
        binding.rvCategories.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.rvCategories.setAdapter(categoryAdapter);
        binding.rvCategories.setNestedScrollingEnabled(false);
    }

    private void loadOfflineCategories() {
        String json = sharedPreferences.getString("cached_categories", null);
        if (json != null) {
            Type type = new TypeToken<List<Category>>() {}.getType();
            List<Category> cachedList = gson.fromJson(json, type);
            if (cachedList != null) {
                categoryList.clear();
                if (cachedList.size() > 8) {
                    categoryList.addAll(cachedList.subList(0, 8));
                } else {
                    categoryList.addAll(cachedList);
                }
                categoryAdapter.notifyDataSetChanged();
            }
        }
    }

    private void loadAppConfig() {
        categoryManager.fetchAppConfig("category_label", new CategoryManager.ConfigFetchListener() {
            @Override
            public void onSuccess(String value) {
                if (binding != null && value != null) {
                    remoteCategoryLabel = value;
                    sharedPreferences.edit().putString("cached_label", value).apply();
                    if (isBengali) {
                        binding.tvCategoryLabel.setText(value);
                    }
                }
            }
            @Override
            public void onFailure(String errorMessage) {
                Log.e("HomeFragment", "Config Error: " + errorMessage);
            }
        });
    }

    private void loadCategories() {
        if (binding != null && categoryList.isEmpty()) {
            binding.progressBar.setVisibility(View.VISIBLE);
        }

        categoryManager.fetchCategories(new CategoryManager.CategoryFetchListener() {
            @Override
            public void onSuccess(List<Category> categories) {
                if (binding != null) {
                    binding.progressBar.setVisibility(View.GONE);
                    if (categories != null && !categories.isEmpty()) {
                        categoryList.clear();
                        if (categories.size() > 8) {
                            categoryList.addAll(categories.subList(0, 8));
                        } else {
                            categoryList.addAll(categories);
                        }
                        categoryAdapter.notifyDataSetChanged();
                        
                        String json = gson.toJson(categories);
                        sharedPreferences.edit().putString("cached_categories", json).apply();
                    }
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                if (binding != null) {
                    binding.progressBar.setVisibility(View.GONE);
                }
                Log.e("HomeFragment", "Category Error: " + errorMessage);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
