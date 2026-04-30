package com.rakib.bbaquizmaster;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.rakib.bbaquizmaster.databinding.FragmentProfileBinding;

import java.util.ArrayList;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        binding.btnEditProfile.setOnClickListener(v -> showLogoutDialog());

        loadUserData();
        setupStatsAndRank();
        setupPlayingPlayerCounter();
    }

    private void loadUserData() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null && binding != null) {
            String name = user.getDisplayName();
            binding.tvProfileName.setText(name != null && !name.isEmpty() ? name : "BBA Scholar");
            binding.tvProfileEmail.setText(user.getEmail());
            
            Glide.with(this)
                .load(user.getPhotoUrl())
                .placeholder(R.drawable.circle_avatar)
                .circleCrop()
                .into(binding.ivProfileLarge);
        }
    }

    private void setupPlayingPlayerCounter() {
        // ডান পাশের কার্ডে 'খেলছেন' (Playing) সংখ্যা দেখাবে
        changeStatLabel(binding.tvTotalPoints, "খেলছেন");

        mDatabase.child("users").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!isAdded() || binding == null) return;
                
                long playingCount = 0;
                for (DataSnapshot userSnap : snapshot.getChildren()) {
                    Boolean isPlaying = userSnap.child("isPlaying").getValue(Boolean.class);
                    // শুধুমাত্র যারা বর্তমানে কুইজ খেলছে তাদের গুনবে
                    if (isPlaying != null && isPlaying) {
                        playingCount++;
                    }
                }
                binding.tvTotalPoints.setText(String.valueOf(playingCount));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void setupStatsAndRank() {
        String uid = mAuth.getUid();
        if (uid == null) return;

        changeStatLabel(binding.tvTotalPlayed, "পয়েন্ট");
        changeStatLabel(binding.tvSuccessRate, "র‍্যাঙ্ক");

        mDatabase.child("users").child(uid).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!isAdded() || binding == null) return;
                long points = snapshot.child("points").exists() ? snapshot.child("points").getValue(Long.class) : 0;
                binding.tvTotalPlayed.setText(String.valueOf(points));
                setupPerformanceChart(snapshot.child("subject_scores"));
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        Query rankQuery = mDatabase.child("users").orderByChild("points");
        rankQuery.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!isAdded() || binding == null) return;
                int rank = 1;
                ArrayList<DataSnapshot> list = new ArrayList<>();
                for (DataSnapshot ds : snapshot.getChildren()) list.add(ds);
                
                boolean found = false;
                for (int i = list.size() - 1; i >= 0; i--) {
                    if (list.get(i).getKey().equals(uid)) {
                        found = true;
                        break;
                    }
                    rank++;
                }
                binding.tvSuccessRate.setText(found ? "#" + rank : "-");
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void changeStatLabel(TextView valueTextView, String newLabel) {
        View parent = (View) valueTextView.getParent();
        if (parent instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) parent).getChildCount(); i++) {
                View child = ((ViewGroup) parent).getChildAt(i);
                if (child instanceof TextView && child != valueTextView) {
                    ((TextView) child).setText(newLabel);
                }
            }
        }
    }

    private void setupPerformanceChart(DataSnapshot subjectScores) {
        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();
        ArrayList<Integer> colors = new ArrayList<>();
        int index = 0;

        int colorRed = Color.parseColor("#8B0000"); 
        int colorGreen = Color.parseColor("#6B8E23"); 

        if (subjectScores.exists()) {
            for (DataSnapshot ds : subjectScores.getChildren()) {
                String fullName = ds.getKey();
                Object val = ds.getValue();
                float score = 0f;
                if (val instanceof Long) score = ((Long) val).floatValue();
                else if (val instanceof Double) score = ((Double) val).floatValue();
                
                entries.add(new BarEntry(index, score));
                labels.add(fullName != null ? fullName : "");
                
                if (index == 2) colors.add(colorGreen);
                else colors.add(colorRed);
                
                index++;
                if (index >= 8) break;
            }
        }

        if (entries.isEmpty()) {
            binding.performanceChart.setNoDataText("No Performance Data Found!");
            binding.performanceChart.setNoDataTextColor(Color.BLACK);
            binding.performanceChart.invalidate();
            return;
        }

        BarDataSet dataSet = new BarDataSet(entries, "");
        dataSet.setColors(colors);
        dataSet.setDrawValues(true);
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(12f);
        
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getBarLabel(BarEntry barEntry) {
                return String.valueOf((int) barEntry.getY());
            }
        });

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.6f); 

        BarChart chart = binding.performanceChart;
        chart.setData(data);
        
        chart.setDrawValueAboveBar(true);
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.setDrawGridBackground(false);
        chart.setBackgroundColor(Color.TRANSPARENT); 
        chart.setFitBars(true);
        chart.setExtraOffsets(0, 30, 0, 15);

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setTextColor(Color.BLACK); 
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(labels.size());
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setTextSize(11f);

        YAxis leftAxis = chart.getAxisLeft();
        leftAxis.setDrawGridLines(true); 
        leftAxis.setGridColor(Color.LTGRAY);
        leftAxis.setTextColor(Color.BLACK); 
        leftAxis.setAxisMinimum(0f);
        
        float max = 0;
        for (BarEntry e : entries) if (e.getY() > max) max = e.getY();
        leftAxis.setAxisMaximum(max == 0 ? 10f : max * 1.4f);

        chart.getAxisRight().setEnabled(false);
        chart.animateY(1500);
        chart.invalidate();
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(requireContext(), R.style.CustomDialogTheme)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user != null) {
                        mDatabase.child("users").child(user.getUid()).child("online").setValue(false);
                        mDatabase.child("users").child(user.getUid()).child("isPlaying").setValue(false);
                    }
                    mAuth.signOut();
                    Intent intent = new Intent(getActivity(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
