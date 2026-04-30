package com.rakib.bbaquizmaster;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;

public class AboutUsActivity extends AppCompatActivity {

    private AboutUsAdapter adapter;
    private boolean isBengali = false;
    private MaterialButton btnLang;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about_us);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        btnLang = findViewById(R.id.btn_lang);
        RecyclerView rvAboutUs = findViewById(R.id.rv_about_us);

        adapter = new AboutUsAdapter(this, getAboutUsData());
        rvAboutUs.setLayoutManager(new LinearLayoutManager(this));
        rvAboutUs.setAdapter(adapter);

        btnLang.setOnClickListener(v -> {
            isBengali = !isBengali;
            adapter.setBengali(isBengali);
            btnLang.setText(isBengali ? "EN" : "BN");
            toolbar.setTitle(isBengali ? "আমাদের সম্পর্কে" : "About Us");
        });
    }

    private List<AboutUsItem> getAboutUsData() {
        List<AboutUsItem> items = new ArrayList<>();
        
        items.add(new AboutUsItem(
                "Our Mission", "আমাদের লক্ষ্য",
                "To empower BBA students with a smart platform for competitive exam preparation and learning.", 
                "বিবিএ শিক্ষার্থীদের জন্য প্রতিযোগিতামূলক পরীক্ষার প্রস্তুতি এবং শেখার একটি স্মার্ট প্ল্যাটফর্ম প্রদান করা।",
                R.drawable.ic_home, R.color.blue_500));

        items.add(new AboutUsItem(
                "Why BBA Quiz Master?", "কেন বিবিএ কুইজ মাস্টার?",
                "Focused specifically on BBA subjects like Accounting, Marketing, Management, and more.", 
                "বিবিএ-এর প্রধান বিষয় যেমন অ্যাকাউন্টিং, মার্কেটিং, এবং ম্যানেজমেন্টের ওপর বিশেষভাবে গুরুত্ব দেওয়া হয়েছে।",
                R.drawable.ic_certificate, R.color.purple_500));

        items.add(new AboutUsItem(
                "About Developer", "ডেভেলপার পরিচিতি",
                "Developed by Rakibul Hasan, an enthusiastic developer dedicated to creating educational tools.", 
                "ডেভেলপ করেছেন রাকিবুল হাসান, যিনি শিক্ষার্থীদের জন্য উন্নতমানের শিক্ষামূলক টুল তৈরিতে কাজ করছেন।",
                R.drawable.ic_person, R.color.teal_500));

        items.add(new AboutUsItem(
                "Community Impact", "কমিউনিটি ইমপ্যাক্ট",
                "Connecting thousands of business students across the country for collaborative learning.", 
                "সহযোগিতামূলক শিক্ষার জন্য সারা দেশের হাজার হাজার বিজনেস স্টুডেন্টকে এক সূত্রে গেঁথে রাখা।",
                R.drawable.ic_leaderboard, R.color.orange_500));

        items.add(new AboutUsItem(
                "Free Education", "ফ্রি শিক্ষা",
                "Access to quality quiz resources without any cost, supporting every student's journey.", 
                "বিনা মূল্যে মানসম্পন্ন কুইজ রিসোর্স পাওয়ার সুযোগ, যা প্রতিটি শিক্ষার্থীর শিক্ষাজীবনকে সহজ করবে।",
                R.drawable.ic_app_logo, R.color.green_500));

        items.add(new AboutUsItem(
                "Constant Innovation", "নতুনত্বের অঙ্গীকার",
                "We regularly update our questions and features based on the latest BBA curriculum.", 
                "বিবিএ-এর লেটেস্ট কারিকুলাম অনুযায়ী আমরা নিয়মিত প্রশ্ন এবং নতুন ফিচার আপডেট করি।",
                R.drawable.ic_settings, R.color.indigo_500));

        return items;
    }
}
