package com.rakib.bbaquizmaster;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    private EditText etEmail, etPassword;
    private Button btnLogin;
    private androidx.appcompat.widget.AppCompatButton btnGoogle;
    private ImageView ivShowPassword, ivLogo;
    private TextView tvForgotPassword, tvRegister;
    private ProgressBar progressBar;
    private boolean isPasswordVisible = false;
    
    private FirebaseAuth mAuth;
    private GoogleSignInClient mGoogleSignInClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        // ১. অটো-লগইন চেক (App Restart করলেও লগইন থাকবে)
        if (mAuth.getCurrentUser() != null) {
            navigateToMain();
            return;
        }

        // গুগল সাইন-ইন কনফিগারেশন
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        initViews();
        setupListeners();
        startLogoAnimation();
    }

    private void initViews() {
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoogle = findViewById(R.id.btnGoogle);
        ivShowPassword = findViewById(R.id.ivShowPassword);
        ivLogo = findViewById(R.id.ivLogo);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvRegister = findViewById(R.id.tvRegister);
        progressBar = new ProgressBar(this); // You can add this to your XML for better UX

        btnLogin.setEnabled(false);
        btnLogin.setAlpha(0.5f);
    }

    private void setupListeners() {
        // পাসওয়ার্ড দেখানো বা লুকানো
        ivShowPassword.setOnClickListener(v -> togglePasswordVisibility());

        // ইনপুট ভ্যালিডেশন
        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { validateInputs(); }
            @Override
            public void afterTextChanged(Editable s) {}
        };
        etEmail.addTextChangedListener(textWatcher);
        etPassword.addTextChangedListener(textWatcher);

        // বাটন ক্লিকস
        btnLogin.setOnClickListener(v -> performEmailLogin());
        btnGoogle.setOnClickListener(v -> signInWithGoogle());
        tvForgotPassword.setOnClickListener(v -> handleForgotPassword());
        tvRegister.setOnClickListener(v -> Toast.makeText(this, "ইমেইল ও পাসওয়ার্ড দিয়ে Login বাটনে ক্লিক করলে অটোমেটিক অ্যাকাউন্ট তৈরি হবে।", Toast.LENGTH_LONG).show());
    }

    private void performEmailLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        showLoading(true);
        
        // লগইন করার চেষ্টা করবে, না থাকলে নতুন অ্যাকাউন্ট খুলবে (আপনার বর্তমান লজিক অনুযায়ী)
        mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(this, task -> {
            if (task.isSuccessful()) {
                navigateToMain();
            } else {
                mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(this, regTask -> {
                    showLoading(false);
                    if (regTask.isSuccessful()) {
                        Toast.makeText(this, "অ্যাকাউন্ট তৈরি এবং লগইন সফল!", Toast.LENGTH_SHORT).show();
                        navigateToMain();
                    } else {
                        String errorMsg = regTask.getException() != null ? regTask.getException().getMessage() : "লগইন ব্যর্থ হয়েছে";
                        Toast.makeText(this, "ত্রুটি: " + errorMsg, Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }

    private final ActivityResultLauncher<Intent> googleSignInLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                    try {
                        GoogleSignInAccount account = task.getResult(ApiException.class);
                        if (account != null) firebaseAuthWithGoogle(account.getIdToken());
                    } catch (ApiException e) {
                        Toast.makeText(this, "গুগল লগইন ব্যর্থ হয়েছে", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    private void signInWithGoogle() {
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        googleSignInLauncher.launch(signInIntent);
    }

    private void firebaseAuthWithGoogle(String idToken) {
        showLoading(true);
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential).addOnCompleteListener(this, task -> {
            showLoading(false);
            if (task.isSuccessful()) navigateToMain();
            else Toast.makeText(this, "গুগল অথেন্টিকেশন ব্যর্থ", Toast.LENGTH_SHORT).show();
        });
    }

    private void handleForgotPassword() {
        String email = etEmail.getText().toString().trim();
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("সঠিক ইমেইল দিন");
            return;
        }

        mAuth.sendPasswordResetEmail(email).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(this, "পাসওয়ার্ড রিসেট লিঙ্ক আপনার ইমেইলে পাঠানো হয়েছে।", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "রিসেট লিঙ্ক পাঠানো যায়নি।", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void validateInputs() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        boolean isValid = Patterns.EMAIL_ADDRESS.matcher(email).matches() && password.length() >= 6;
        
        btnLogin.setEnabled(isValid);
        btnLogin.setAlpha(isValid ? 1.0f : 0.5f);
    }

    private void togglePasswordVisibility() {
        if (isPasswordVisible) {
            etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            ivShowPassword.setImageResource(R.drawable.ic_eye_off);
        } else {
            etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            ivShowPassword.setImageResource(R.drawable.ic_eye_on);
        }
        isPasswordVisible = !isPasswordVisible;
        etPassword.setSelection(etPassword.length());
    }

    private void showLoading(boolean show) {
        btnLogin.setText(show ? "অপেক্ষা করুন..." : "Login");
        btnLogin.setEnabled(!show);
    }

    private void startLogoAnimation() {
        Animation heartbeat = AnimationUtils.loadAnimation(this, R.anim.logo_animation);
        if (ivLogo != null) ivLogo.startAnimation(heartbeat);
    }

    private void navigateToMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
