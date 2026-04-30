package com.rakib.bbaquizmaster;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.RadioButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.rakib.bbaquizmaster.databinding.ActivityQuizBinding;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuizActivity extends AppCompatActivity {

    private ActivityQuizBinding binding;
    private QuizManager quizManager;
    private List<Question> questionList = new ArrayList<>();
    private int currentQuestionIndex = 0;
    private int score = 0;
    private int correctCount = 0;
    private int wrongCount = 0;
    private long categoryId = -1;
    private String subjectName = "";
    private CountDownTimer timer;
    private static final long TIMER_DURATION = 20000;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQuizBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        // কুইজ শুরু হলে 'isPlaying' true করে দেওয়া হচ্ছে
        setPlayingStatus(true);

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        quizManager = new QuizManager(this);

        binding.cardQuestion.setVisibility(View.INVISIBLE);
        binding.optionsGroup.setVisibility(View.INVISIBLE);

        subjectName = getIntent().getStringExtra("name");
        if (subjectName != null) {
            binding.toolbar.setTitle(subjectName);
        } else {
            subjectName = "General";
        }

        categoryId = getIntent().getLongExtra("category_id", -1);
        if (categoryId != -1) {
            loadQuestions((int) categoryId);
        } else {
            Toast.makeText(this, "Subject ID mismatch!", Toast.LENGTH_SHORT).show();
            finish();
        }

        setRadioListeners();
    }

    private void setPlayingStatus(boolean isPlaying) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            mDatabase.child("users").child(user.getUid()).child("isPlaying").setValue(isPlaying);
            if (isPlaying) {
                // অ্যাপ ক্র্যাশ করলে বা হঠাৎ বন্ধ হলে যাতে অটোমেটিক false হয়ে যায়
                mDatabase.child("users").child(user.getUid()).child("isPlaying").onDisconnect().setValue(false);
            }
        }
    }

    private void loadQuestions(int categoryId) {
        quizManager.fetchQuestions(categoryId, new QuizManager.QuizFetchListener() {
            @Override
            public void onSuccess(List<Question> questions) {
                if (questions != null && !questions.isEmpty()) {
                    questionList.clear();
                    questionList.addAll(questions);
                    Collections.shuffle(questionList);
                    currentQuestionIndex = 0;
                    
                    binding.cardQuestion.setVisibility(View.VISIBLE);
                    binding.optionsGroup.setVisibility(View.VISIBLE);
                    showQuestion();
                } else {
                    Toast.makeText(QuizActivity.this, "No questions found!", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(QuizActivity.this, "Error: " + errorMessage, Toast.LENGTH_LONG).show();
                new Handler().postDelayed(() -> finish(), 2500);
            }
        });
    }

    private void showQuestion() {
        if (currentQuestionIndex < questionList.size()) {
            Question question = questionList.get(currentQuestionIndex);
            
            binding.tvQuestion.setText(question.getQuestionText());
            binding.rbOptionA.setText(question.getOptionA());
            binding.rbOptionB.setText(question.getOptionB());
            binding.rbOptionC.setText(question.getOptionC());
            binding.rbOptionD.setText(question.getOptionD());
            
            if (question.getImageUrl() != null && !question.getImageUrl().isEmpty()) {
                binding.cardImage.setVisibility(View.VISIBLE);
                Glide.with(this).load(question.getImageUrl()).into(binding.ivQuestionImage);
            } else {
                binding.cardImage.setVisibility(View.GONE);
            }

            binding.tvQuestionCount.setText("Question: " + (currentQuestionIndex + 1) + "/" + questionList.size());
            
            resetRadioButtons();
            startTimer();
        } else {
            saveScoreToFirebase();
        }
    }

    private void saveScoreToFirebase() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;
        String userId = currentUser.getUid();

        Map<String, Object> update = new HashMap<>();
        update.put("points", ServerValue.increment(score));
        update.put("played", ServerValue.increment(1));
        update.put("total_correct", ServerValue.increment(correctCount));
        update.put("total_wrong", ServerValue.increment(wrongCount));
        update.put("lastPlayed", ServerValue.TIMESTAMP);
        
        // খেলছেন স্ট্যাটাস বন্ধ করা
        update.put("isPlaying", false);
        
        update.put("subject_scores/" + subjectName, ServerValue.increment(score));

        update.put("name", currentUser.getDisplayName() != null ? currentUser.getDisplayName() : "BBA Scholar");
        if (currentUser.getPhotoUrl() != null) {
            update.put("profileImage", currentUser.getPhotoUrl().toString());
        }

        mDatabase.child("users").child(userId).updateChildren(update).addOnCompleteListener(task -> {
            Toast.makeText(this, "Quiz Finished! Score: " + score, Toast.LENGTH_LONG).show();
            finish();
        });
    }

    private void setRadioListeners() {
        binding.rbOptionA.setOnClickListener(v -> checkAnswer("A", binding.rbOptionA));
        binding.rbOptionB.setOnClickListener(v -> checkAnswer("B", binding.rbOptionB));
        binding.rbOptionC.setOnClickListener(v -> checkAnswer("C", binding.rbOptionC));
        binding.rbOptionD.setOnClickListener(v -> checkAnswer("D", binding.rbOptionD));
    }

    private void checkAnswer(String selected, RadioButton rb) {
        if (timer != null) timer.cancel();
        disableRadios();
        
        Question q = questionList.get(currentQuestionIndex);
        boolean isCorrect = selected.equalsIgnoreCase(q.getCorrectOption());

        if (isCorrect) {
            score += 10;
            correctCount++;
            playSound(R.raw.correct_sound);
            if (rb != null) {
                rb.setBackgroundResource(R.drawable.btn_option_correct);
                rb.setTextColor(ContextCompat.getColor(this, R.color.white));
                applyAnimation(rb);
            }
        } else {
            wrongCount++;
            playSound(R.raw.wrong_sound);
            if (rb != null) {
                rb.setBackgroundResource(R.drawable.btn_option_wrong);
                rb.setTextColor(ContextCompat.getColor(this, R.color.white));
                applyAnimation(rb);
            }
            highlightCorrect(q.getCorrectOption());
        }

        new Handler().postDelayed(() -> {
            currentQuestionIndex++;
            showQuestion();
        }, 1500);
    }

    private void highlightCorrect(String correct) {
        RadioButton target = null;
        if (correct.equalsIgnoreCase("A")) target = binding.rbOptionA;
        else if (correct.equalsIgnoreCase("B")) target = binding.rbOptionB;
        else if (correct.equalsIgnoreCase("C")) target = binding.rbOptionC;
        else if (correct.equalsIgnoreCase("D")) target = binding.rbOptionD;

        if (target != null) {
            target.setBackgroundResource(R.drawable.btn_option_correct);
            target.setTextColor(ContextCompat.getColor(this, R.color.white));
            applyAnimation(target);
        }
    }

    private void resetRadioButtons() {
        binding.optionsGroup.clearCheck();
        RadioButton[] rbs = {binding.rbOptionA, binding.rbOptionB, binding.rbOptionC, binding.rbOptionD};
        for (RadioButton rb : rbs) {
            rb.setEnabled(true);
            rb.setBackgroundResource(R.drawable.btn_option_default);
            rb.setTextColor(ContextCompat.getColor(this, R.color.black));
        }
    }

    private void disableRadios() {
        binding.rbOptionA.setEnabled(false);
        binding.rbOptionB.setEnabled(false);
        binding.rbOptionC.setEnabled(false);
        binding.rbOptionD.setEnabled(false);
    }

    private void startTimer() {
        if (timer != null) timer.cancel();
        binding.quizProgress.setMax((int) TIMER_DURATION);
        timer = new CountDownTimer(TIMER_DURATION, 10) { 
            public void onTick(long millisUntilFinished) { 
                binding.tvTimer.setText(String.valueOf(millisUntilFinished / 1000));
                binding.quizProgress.setProgress((int) millisUntilFinished);
            }
            public void onFinish() { 
                binding.tvTimer.setText("0");
                binding.quizProgress.setProgress(0);
                checkAnswer("", null);
            }
        }.start();
    }

    private void playSound(int resId) {
        try {
            MediaPlayer mp = MediaPlayer.create(this, resId);
            if (mp != null) {
                mp.start();
                mp.setOnCompletionListener(MediaPlayer::release);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void applyAnimation(View view) {
        Animation anim = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
        anim.setDuration(400);
        view.startAnimation(anim);
    }

    @Override
    protected void onDestroy() { 
        super.onDestroy(); 
        if (timer != null) timer.cancel(); 
        setPlayingStatus(false); // বের হয়ে গেলে স্ট্যাটাস false
    }
}
