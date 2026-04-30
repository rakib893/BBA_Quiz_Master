package com.rakib.bbaquizmaster;

import android.content.ContentValues;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.rakib.bbaquizmaster.databinding.FragmentCertificatesBinding;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CertificatesFragment extends Fragment {

    private FragmentCertificatesBinding binding;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private String userName = "Student";
    private String userRank = "#--";
    private long userPoints = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCertificatesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        fetchUserData();

        binding.btnGeneratePdf.setOnClickListener(v -> generateCertificate());
    }

    private void fetchUserData() {
        String uid = mAuth.getUid();
        if (uid == null) return;

        binding.progressBar.setVisibility(View.VISIBLE);

        // Fetch Points
        mDatabase.child("users").child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    userName = snapshot.child("name").getValue(String.class);
                    if (userName == null && mAuth.getCurrentUser() != null) {
                        userName = mAuth.getCurrentUser().getDisplayName();
                    }
                    Long p = snapshot.child("points").getValue(Long.class);
                    userPoints = (p != null) ? p : 0;
                }
                calculateRank(uid);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                binding.progressBar.setVisibility(View.GONE);
            }
        });
    }

    private void calculateRank(String uid) {
        mDatabase.child("users").orderByChild("points").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Long> allPoints = new ArrayList<>();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    Long pts = postSnapshot.child("points").getValue(Long.class);
                    allPoints.add(pts != null ? pts : 0L);
                }
                Collections.sort(allPoints, Collections.reverseOrder());
                int rank = allPoints.indexOf(userPoints) + 1;
                userRank = "#" + rank;
                binding.progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                binding.progressBar.setVisibility(View.GONE);
            }
        });
    }

    private void generateCertificate() {
        View pdfView = LayoutInflater.from(getContext()).inflate(R.layout.layout_certificate_pdf, null);
        
        TextView tvName = pdfView.findViewById(R.id.pdf_user_name);
        TextView tvRank = pdfView.findViewById(R.id.pdf_rank);
        TextView tvScore = pdfView.findViewById(R.id.pdf_score);
        BarChart barChart = pdfView.findViewById(R.id.pdf_category_chart);

        tvName.setText(userName != null ? userName : "BBA Scholar");
        tvRank.setText("Rank: " + userRank);
        tvScore.setText("Total Points: " + userPoints);

        // Setup Chart
        setupChart(barChart);

        // PDF Generation
        PdfDocument document = new PdfDocument();
        // A4 Landscape size in points (approx)
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(842, 595, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);

        Canvas canvas = page.getCanvas();
        
        // Measure and layout the view
        int widthSpec = View.MeasureSpec.makeMeasureSpec(842, View.MeasureSpec.EXACTLY);
        int heightSpec = View.MeasureSpec.makeMeasureSpec(595, View.MeasureSpec.EXACTLY);
        pdfView.measure(widthSpec, heightSpec);
        pdfView.layout(0, 0, 842, 595);
        
        pdfView.draw(canvas);
        document.finishPage(page);

        savePdfToStorage(document);
    }

    private void setupChart(BarChart chart) {
        ArrayList<BarEntry> entries = new ArrayList<>();
        // Demo data for subject performance
        entries.add(new BarEntry(0, 85f));
        entries.add(new BarEntry(1, 70f));
        entries.add(new BarEntry(2, 90f));
        entries.add(new BarEntry(3, 65f));
        entries.add(new BarEntry(4, 80f));

        BarDataSet dataSet = new BarDataSet(entries, "Performance %");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(10f);

        BarData data = new BarData(dataSet);
        chart.setData(data);
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.getXAxis().setEnabled(false);
        chart.animateY(1000);
    }

    private void savePdfToStorage(PdfDocument document) {
        String fileName = "Certificate_" + System.currentTimeMillis() + ".pdf";
        OutputStream fos;

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues contentValues = new ContentValues();
                contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
                contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

                Uri uri = getContext().getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues);
                fos = getContext().getContentResolver().openOutputStream(uri);
            } else {
                String path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).toString();
                java.io.File file = new java.io.File(path, fileName);
                fos = new java.io.FileOutputStream(file);
            }

            document.writeTo(fos);
            document.close();
            fos.close();

            Toast.makeText(getContext(), "Certificate Saved in Downloads", Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Error saving PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
