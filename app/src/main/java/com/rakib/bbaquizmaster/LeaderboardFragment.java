package com.rakib.bbaquizmaster;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LeaderboardFragment extends Fragment {

    private RecyclerView rvLeaderboard;
    private LeaderboardAdapter adapter;
    private List<User> userList;
    private ProgressBar progressBar;
    private DatabaseReference mDatabase;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_leaderboard, container, false);
        
        rvLeaderboard = view.findViewById(R.id.rv_leaderboard);
        progressBar = view.findViewById(R.id.leaderboard_progress);
        
        rvLeaderboard.setLayoutManager(new LinearLayoutManager(getContext()));
        userList = new ArrayList<>();
        adapter = new LeaderboardAdapter(userList);
        rvLeaderboard.setAdapter(adapter);

        mDatabase = FirebaseDatabase.getInstance().getReference().child("users");
        
        fetchLeaderboardData();
        
        return view;
    }

    private void fetchLeaderboardData() {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        
        // পয়েন্ট অনুযায়ী সর্বোচ্চ ১০০ জনকে রিয়েল-টাইমে আপডেট করবে
        mDatabase.orderByChild("points").limitToLast(100).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!isAdded()) return;
                
                userList.clear();
                if (snapshot.exists()) {
                    for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                        User user = postSnapshot.getValue(User.class);
                        if (user != null) {
                            user.setUid(postSnapshot.getKey());
                            // নাম না থাকলে ডিফল্ট নাম
                            if (user.getName() == null || user.getName().isEmpty()) {
                                user.setName("BBA Scholar");
                            }
                            userList.add(user);
                        }
                    }
                    
                    // সর্বোচ্চ পয়েন্ট উপরে রেখে সাজানো (Descending order)
                    Collections.sort(userList, (u1, u2) -> Long.compare(u2.getPoints(), u1.getPoints()));
                    
                    adapter.notifyDataSetChanged();
                }
                if (progressBar != null) progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (isAdded()) {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                    Toast.makeText(getContext(), "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });
    }
}
