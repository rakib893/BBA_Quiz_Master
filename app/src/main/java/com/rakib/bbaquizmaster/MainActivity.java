package com.rakib.bbaquizmaster;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserInfo;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.yalantis.ucrop.UCrop;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private FirebaseAuth mAuth;
    private GoogleSignInClient mGoogleSignInClient;
    private ImageView userImageView;
    private MaterialButton btnEditPhoto;
    private ProfileManager profileManager;
    private BottomNavigationView bottomNavigationView;

    private final ActivityResultLauncher<PickVisualMediaRequest> pickMedia =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) startCrop(uri);
            });

    private final ActivityResultLauncher<Intent> cropImageLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri resultUri = UCrop.getOutput(result.getData());
                    if (resultUri != null) uploadImage(resultUri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        profileManager = new ProfileManager(this);

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);
        navigationView.setItemIconTintList(null);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        updateNavHeader(navigationView);
        
        // Presence System এবং প্রোফাইল সিঙ্ক
        setupPresenceAndSync();

        bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                loadFragment(new HomeFragment(), "BBA Quiz Master");
                return true;
            } else if (id == R.id.nav_leaderboard) {
                loadFragment(new LeaderboardFragment(), "Global Leaderboard");
                return true;
            } else if (id == R.id.nav_certificates) {
                loadFragment(new CertificatesFragment(), "My Certificates");
                return true;
            } else if (id == R.id.nav_profile) {
                loadFragment(new ProfileFragment(), "My Profile");
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            loadFragment(new HomeFragment(), "BBA Quiz Master");
        }
    }

    private void setupPresenceAndSync() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            String uid = user.getUid();
            DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(uid);
            DatabaseReference connectedRef = FirebaseDatabase.getInstance().getReference(".info/connected");

            // বেসিক প্রোফাইল ডাটা সিঙ্ক
            Map<String, Object> userData = new HashMap<>();
            userData.put("name", user.getDisplayName() != null ? user.getDisplayName() : "BBA Scholar");
            if (user.getPhotoUrl() != null) {
                userData.put("profileImage", user.getPhotoUrl().toString());
            }
            userRef.updateChildren(userData);

            // রিয়েল-টাইম অনলাইন স্ট্যাটাস ট্র্যাকিং
            connectedRef.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    boolean connected = snapshot.getValue(Boolean.class) != null && snapshot.getValue(Boolean.class);
                    if (connected) {
                        // অনলাইনে আসলে status true হবে
                        userRef.child("online").setValue(true);
                        // ডিসকানেক্ট হলে অটোমেটিক false হয়ে যাবে
                        userRef.child("online").onDisconnect().setValue(false);
                    }
                }
                @Override
                public void onCancelled(@NonNull DatabaseError error) {}
            });
        }
    }

    private void loadFragment(Fragment fragment, String title) {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(title);
        }
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    private void updateNavHeader(NavigationView navigationView) {
        View headerView = navigationView.getHeaderView(0);
        userImageView = headerView.findViewById(R.id.nav_user_image);
        btnEditPhoto = headerView.findViewById(R.id.tv_edit_photo);
        TextView userName = headerView.findViewById(R.id.nav_user_name);
        TextView userEmail = headerView.findViewById(R.id.nav_user_email);
        View cardUserImage = headerView.findViewById(R.id.card_user_image);

        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            userName.setText(user.getDisplayName() != null ? user.getDisplayName() : "BBA Scholar");
            userEmail.setText(user.getEmail());
            loadProfileImage(user);

            cardUserImage.setOnClickListener(v -> btnEditPhoto.setVisibility(
                    btnEditPhoto.getVisibility() == View.GONE ? View.VISIBLE : View.GONE));

            btnEditPhoto.setOnClickListener(v -> {
                showPhotoOptionsDialog();
                btnEditPhoto.setVisibility(View.GONE);
            });
        }
    }

    private void showPhotoOptionsDialog() {
        String[] options = {"Change Photo", "Remove Photo"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Profile Photo");
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                pickMedia.launch(new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build());
            } else if (which == 1) {
                removeCustomPhoto();
            }
        });
        builder.show();
    }

    private void startCrop(Uri uri) {
        Intent cropIntent = profileManager.getCropIntent(uri);
        cropImageLauncher.launch(cropIntent);
    }

    private void uploadImage(Uri uri) {
        profileManager.uploadImage(uri, new ProfileManager.ProfileUpdateListener() {
            @Override
            public void onSuccess(Uri newUri) {
                loadProfileImage(mAuth.getCurrentUser());
                setupPresenceAndSync(); // ফটো আপডেটের পর সিঙ্ক
            }
            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(MainActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void removeCustomPhoto() {
        profileManager.deleteImageFromSupabase(new ProfileManager.ProfileUpdateListener() {
            @Override
            public void onSuccess(Uri uri) {
                loadProfileImage(mAuth.getCurrentUser());
                setupPresenceAndSync();
            }
            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(MainActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadProfileImage(FirebaseUser user) {
        if (userImageView == null || user == null) return;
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
                .into(userImageView);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_home) {
            bottomNavigationView.setSelectedItemId(R.id.nav_home);
        } else if (id == R.id.nav_profile) {
            bottomNavigationView.setSelectedItemId(R.id.nav_profile);
        } else if (id == R.id.nav_certificates) {
            bottomNavigationView.setSelectedItemId(R.id.nav_certificates);
        } else if (id == R.id.nav_leaderboard) {
            bottomNavigationView.setSelectedItemId(R.id.nav_leaderboard);
        } else if (id == R.id.nav_cover_generator) {
            loadFragment(new CoverGeneratorFragment(), "Cover Page Generator");
        } else if (id == R.id.nav_about) {
            loadFragment(new AboutUsFragment(), "About Us");
        } else if (id == R.id.nav_logout) {
            signOut();
        }
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void signOut() {
        // লগআউট করার আগে অফলাইন স্ট্যাটাস সেট করা
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            FirebaseDatabase.getInstance().getReference("users").child(user.getUid()).child("online").setValue(false);
        }
        mAuth.signOut();
        mGoogleSignInClient.signOut().addOnCompleteListener(this, task -> {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else if (bottomNavigationView.getSelectedItemId() != R.id.nav_home) {
            bottomNavigationView.setSelectedItemId(R.id.nav_home);
        } else {
            super.onBackPressed();
        }
    }
}
