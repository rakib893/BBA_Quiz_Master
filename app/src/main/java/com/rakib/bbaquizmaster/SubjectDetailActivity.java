package com.rakib.bbaquizmaster;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.rakib.bbaquizmaster.databinding.ActivitySubjectDetailBinding;

public class SubjectDetailActivity extends AppCompatActivity {

    private ActivitySubjectDetailBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySubjectDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }
        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // long আইডি রিসিভ করা (যাতে মিসম্যাচ না হয়)
        long categoryId = getIntent().getLongExtra("category_id", -1);
        String name = getIntent().getStringExtra("name");
        String code = getIntent().getStringExtra("code");
        String image = getIntent().getStringExtra("image");
        String about = getIntent().getStringExtra("about");
        String slogan = getIntent().getStringExtra("slogan");

        binding.tvDetailName.setText(name != null ? name : "Subject Name");
        binding.tvDetailCode.setText("CODE: " + (code != null ? code : "000000"));
        binding.tvDetailAbout.setText(about != null && !about.isEmpty() ? about : "ব্যবসায়িক তথ্য লোড হচ্ছে...");

        // স্লোগান হ্যান্ডলিং
        if (slogan != null && !slogan.isEmpty()) {
            binding.cardSlogan.setVisibility(View.VISIBLE);
            binding.tvDetailSlogan.setText(slogan);
            // শুরুতে স্লোগানটি দৃশ্যমান রাখা
            binding.tvDetailSlogan.setVisibility(View.VISIBLE);
            
            binding.icInfo.setOnClickListener(v -> {
                if (binding.tvDetailSlogan.getVisibility() == View.GONE) {
                    animateView(binding.tvDetailSlogan, true);
                } else {
                    animateView(binding.tvDetailSlogan, false);
                }
            });
        } else {
            binding.cardSlogan.setVisibility(View.GONE);
        }

        if (image != null && !image.isEmpty()) {
            Glide.with(this)
                    .load(image)
                    .placeholder(R.drawable.nav_modern_bg)
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .into(binding.subjectBg);
        }

        binding.btnStartQuiz.setOnClickListener(v -> {
            Intent intent = new Intent(this, QuizActivity.class);
            intent.putExtra("category_id", categoryId); // সঠিক long আইডি পাঠানো
            intent.putExtra("name", name);
            startActivity(intent);
        });
    }

    private void animateView(View view, boolean show) {
        if (show) {
            view.setVisibility(View.VISIBLE);
            Animation fadeIn = new AlphaAnimation(0, 1);
            fadeIn.setDuration(400);
            view.startAnimation(fadeIn);
        } else {
            Animation fadeOut = new AlphaAnimation(1, 0);
            fadeOut.setDuration(300);
            fadeOut.setAnimationListener(new Animation.AnimationListener() {
                @Override public void onAnimationStart(Animation animation) {}
                @Override public void onAnimationRepeat(Animation animation) {}
                @Override public void onAnimationEnd(Animation animation) {
                    view.setVisibility(View.GONE);
                }
            });
            view.startAnimation(fadeOut);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
