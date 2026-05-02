package com.rakib.bbaquizmaster;

import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.rakib.bbaquizmaster.databinding.FragmentCoverGeneratorBinding;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class CoverGeneratorFragment extends Fragment {

    private FragmentCoverGeneratorBinding binding;
    private List<TextInputEditText> allEditTexts = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCoverGeneratorBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // ইনপুট ফিল্ডের তালিকা তৈরি
        populateEditTextList();

        // ল্যাঙ্গুয়েজ ড্রপডাউন সেটআপ
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(requireContext(),
                R.array.languages_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spLanguage.setAdapter(adapter);

        binding.spLanguage.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedLang = parent.getItemAtPosition(position).toString();
                updateUIForLanguage(selectedLang);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        binding.btnGeneratePdf.setOnClickListener(v -> generateCoverPagePdf());
    }

    private void populateEditTextList() {
        allEditTexts.clear();
        allEditTexts.add(binding.etInstName);
        allEditTexts.add(binding.etInstDept);
        allEditTexts.add(binding.etSession);
        allEditTexts.add(binding.etCourseTitle);
        allEditTexts.add(binding.etCourseCode);
        allEditTexts.add(binding.etTeacherName);
        allEditTexts.add(binding.etTeacherInfo);
        allEditTexts.add(binding.etStudentName);
        allEditTexts.add(binding.etRegNo);
        allEditTexts.add(binding.etRoll);
        allEditTexts.add(binding.etStudentDept);
        allEditTexts.add(binding.etMobile);
        allEditTexts.add(binding.etSubmitDate);
    }

    private void updateUIForLanguage(String lang) {
        Typeface typeface = Typeface.DEFAULT;
        int direction = View.LAYOUT_DIRECTION_LTR;
        int gravity = Gravity.START;

        try {
            switch (lang) {
                case "Bengali":
                    typeface = ResourcesCompat.getFont(requireContext(), R.font.bengali);
                    setHints("শিক্ষা প্রতিষ্ঠানের নাম", "বিভাগের নাম", "শিক্ষা বর্ষ", "কোর্স শিরোনাম", "কোর্স কোড", "শিক্ষকের নাম", "পদবী ও বিভাগ", "শিক্ষার্থীর নাম", "রেজিস্ট্রেশন নম্বর", "রোল", "বিভাগ", "মোবাইল", "তারিখ");
                    break;
                case "Hindi":
                    typeface = ResourcesCompat.getFont(requireContext(), R.font.hindi);
                    setHints("संस्थान का नाम", "विभाग का नाम", "सत्र", "कोर्स का शीर्षक", "कोर्स कोड", "शिक्षक का नाम", "पद और विभाग", "छात्र का नाम", "पंजीकरण संख्या", "रोल", "विभाग", "मोबाइल", "तारीख");
                    break;
                case "Arabic":
                    typeface = ResourcesCompat.getFont(requireContext(), R.font.arabic);
                    direction = View.LAYOUT_DIRECTION_RTL;
                    gravity = Gravity.END;
                    setHints("اسم المؤسسة", "اسم القسم", "السنة الدراسية", "عنوان الدورة", "رمز الدورة", "اسم المعلم", "المسمى الوظيفي", "اسم الطالب", "رقم التسجيل", "رقم الفصل", "القسم", "رقم الهاتف", "تاريخ التقديم");
                    break;
                case "English":
                    typeface = ResourcesCompat.getFont(requireContext(), R.font.english);
                    setHints("Institution Name", "Department", "Session", "Course Title", "Course Code", "Teacher's Name", "Designation", "Student's Name", "Reg No", "Roll", "Department", "Mobile", "Date");
                    break;
            }
        } catch (Exception e) {
            Log.e("FontError", "Font load failed.");
        }

        if (typeface == null) typeface = Typeface.DEFAULT;

        // ইনপুট ফিল্ডগুলোতে ফন্ট, রঙ এবং গ্র্যাভিটি সেট করা
        for (TextInputEditText et : allEditTexts) {
            et.setTypeface(typeface);
            et.setLayoutDirection(direction);
            et.setGravity(gravity | Gravity.CENTER_VERTICAL);
            et.setTextColor(Color.WHITE); // লেখা সাদা হবে যাতে দেখা যায়
            et.setHintTextColor(Color.parseColor("#BBBBBB"));
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
                et.setTextDirection(direction == View.LAYOUT_DIRECTION_RTL ? View.TEXT_DIRECTION_RTL : View.TEXT_DIRECTION_LTR);
                et.setTextAlignment(direction == View.LAYOUT_DIRECTION_RTL ? View.TEXT_ALIGNMENT_VIEW_END : View.TEXT_ALIGNMENT_VIEW_START);
            }
            et.setIncludeFontPadding(true); // ফন্ট যেন কেটে না যায়
        }

        applyTypefaceToLayouts(typeface);
        binding.getRoot().setLayoutDirection(direction);
    }

    private void applyTypefaceToLayouts(Typeface tf) {
        ViewGroup root = (ViewGroup) binding.getRoot();
        applyRecursively(root, tf);
    }

    private void applyRecursively(ViewGroup group, Typeface tf) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View v = group.getChildAt(i);
            if (v instanceof TextInputLayout) {
                ((TextInputLayout) v).setTypeface(tf);
            } else if (v instanceof ViewGroup) {
                applyRecursively((ViewGroup) v, tf);
            }
        }
    }

    private void setHints(String inst, String dept, String sess, String title, String code, String tName, String tInfo, String sName, String reg, String roll, String sDept, String mob, String date) {
        updateTILHint(binding.etInstName, inst);
        updateTILHint(binding.etInstDept, dept);
        updateTILHint(binding.etSession, sess);
        updateTILHint(binding.etCourseTitle, title);
        updateTILHint(binding.etCourseCode, code);
        updateTILHint(binding.etTeacherName, tName);
        updateTILHint(binding.etTeacherInfo, tInfo);
        updateTILHint(binding.etStudentName, sName);
        updateTILHint(binding.etRegNo, reg);
        updateTILHint(binding.etRoll, roll);
        updateTILHint(binding.etStudentDept, sDept);
        updateTILHint(binding.etMobile, mob);
        updateTILHint(binding.etSubmitDate, date);
    }

    private void updateTILHint(EditText et, String hint) {
        ViewParent parent = et.getParent();
        while (parent != null && !(parent instanceof TextInputLayout)) {
            parent = parent.getParent();
        }
        if (parent instanceof TextInputLayout) {
            ((TextInputLayout) parent).setHint(hint);
        } else {
            et.setHint(hint);
        }
    }

    private void generateCoverPagePdf() {
        View templateView = getLayoutInflater().inflate(R.layout.template_cover_page, null);
        String selectedLang = binding.spLanguage.getSelectedItem().toString();
        Typeface selectedTypeface = Typeface.DEFAULT;
        
        try {
            switch (selectedLang) {
                case "Bengali": selectedTypeface = ResourcesCompat.getFont(requireContext(), R.font.bengali); break;
                case "Hindi": selectedTypeface = ResourcesCompat.getFont(requireContext(), R.font.hindi); break;
                case "Arabic":
                    selectedTypeface = ResourcesCompat.getFont(requireContext(), R.font.arabic);
                    templateView.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                    templateView.setTextDirection(View.TEXT_DIRECTION_RTL);
                    break;
                case "English": selectedTypeface = ResourcesCompat.getFont(requireContext(), R.font.english); break;
            }
        } catch (Exception e) { e.printStackTrace(); }

        applyTypefaceToViewHierarchy(templateView, selectedTypeface);
        setDataToTemplate(templateView, selectedLang);
        createPdfFromView(templateView);
    }

    private void setDataToTemplate(View v, String lang) {
        String header = "Assignment", inst = "Institution", dept = "Department", sess = "Session", 
               title = "Course Title", code = "Course Code", sup = "Supervised By:", sub = "Submitted By:", 
               tName = "Teacher:", tDes = "Designation:", sName = "Student:", 
               reg = "Reg No:", roll = "Roll:", date = "Date:";

        if (lang.equals("Bengali")) {
            header = "অ্যাসাইনমেন্ট"; inst = "শিক্ষা প্রতিষ্ঠানের নাম"; dept = "বিভাগের নাম"; sess = "শিক্ষা বর্ষ";
            title = "কোর্স শিরোনাম"; code = "কোর্স কোড"; sup = "তত্ত্বাবধায়নে :"; sub = "জমাদানকারী :";
            tName = "শিক্ষকের নাম :"; tDes = "পদবী :"; sName = "শিক্ষার্থীর নাম :"; reg = "রেজিস্ট্রেশন নম্বর :";
            roll = "ক্লাস রোল :"; date = "জমাদানের তারিখ :";
        } else if (lang.equals("Hindi")) {
            header = "असाइनमेंट"; inst = "संस्थान का नाम"; dept = "विभाग का নাম"; sess = "सत्र";
            title = "कोर्स का शीर्षक"; code = "कोर्स कोड"; sup = "के पर्यवेक्षण में :"; sub = "द्वारा प्रस्तुत :";
            tName = "शिक्षक का नाम :"; tDes = "पद :"; sName = "छात्र का नाम :"; reg = "पंजीकरण संख्या :";
            roll = "रोल नंबर :"; date = "जमा करने की तिथि :";
        } else if (lang.equals("Arabic")) {
            header = "المهمة الدراسية"; inst = "اسم المؤسسة"; dept = "اسم القسم"; sess = "السنة الدراسية";
            title = "عنوان الدورة"; code = "رمز الدورة"; sup = "تحت إشراف :"; sub = "مقدم من :";
            tName = "اسم المعلم :"; tDes = "المسمى الوظيفي :"; sName = "اسم الطالب :"; reg = "رقم التسجيل :";
            roll = "رقم الفصل :"; date = "تاريخ التقديم :";
        }

        ((TextView) v.findViewById(R.id.tv_label_header)).setText(header);
        ((TextView) v.findViewById(R.id.tv_label_inst_name)).setText(inst);
        ((TextView) v.findViewById(R.id.tv_label_inst_dept)).setText(dept);
        ((TextView) v.findViewById(R.id.tv_label_session)).setText(sess);
        ((TextView) v.findViewById(R.id.tv_label_course_title)).setText(title);
        ((TextView) v.findViewById(R.id.tv_label_course_code)).setText(code);
        ((TextView) v.findViewById(R.id.tv_label_supervised_by)).setText(sup);
        ((TextView) v.findViewById(R.id.tv_label_submitted_by)).setText(sub);

        ((TextView) v.findViewById(R.id.tv_template_inst_name)).setText(": " + binding.etInstName.getText().toString());
        ((TextView) v.findViewById(R.id.tv_template_inst_dept)).setText(": " + binding.etInstDept.getText().toString());
        ((TextView) v.findViewById(R.id.tv_template_session)).setText(": " + binding.etSession.getText().toString());
        ((TextView) v.findViewById(R.id.tv_template_course_title)).setText(": " + binding.etCourseTitle.getText().toString());
        ((TextView) v.findViewById(R.id.tv_template_course_code)).setText(": " + binding.etCourseCode.getText().toString());
        
        ((TextView) v.findViewById(R.id.tv_template_teacher_name)).setText(tName + " " + binding.etTeacherName.getText().toString());
        ((TextView) v.findViewById(R.id.tv_template_teacher_desig)).setText(tDes + " " + binding.etTeacherInfo.getText().toString());
        
        ((TextView) v.findViewById(R.id.tv_template_student_name)).setText(sName + " " + binding.etStudentName.getText().toString());
        ((TextView) v.findViewById(R.id.tv_template_reg_no)).setText(reg + " " + binding.etRegNo.getText().toString());
        ((TextView) v.findViewById(R.id.tv_template_roll)).setText(roll + " " + binding.etRoll.getText().toString());
        ((TextView) v.findViewById(R.id.tv_template_submit_date_line)).setText(date + " " + binding.etSubmitDate.getText().toString());
    }

    private void createPdfFromView(View templateView) {
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();
        templateView.measure(View.MeasureSpec.makeMeasureSpec(595, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(842, View.MeasureSpec.EXACTLY));
        templateView.layout(0, 0, 595, 842);
        templateView.draw(canvas);
        document.finishPage(page);
        savePdfFile(document);
    }

    private void applyTypefaceToViewHierarchy(View view, Typeface typeface) {
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) applyTypefaceToViewHierarchy(group.getChildAt(i), typeface);
        } else if (view instanceof TextView) ((TextView) view).setTypeface(typeface);
    }

    private void savePdfFile(PdfDocument document) {
        String fileName = "Assignment_Cover_" + System.currentTimeMillis() + ".pdf";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentValues contentValues = new ContentValues();
            contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
            contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            Uri uri = getContext().getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues);
            if (uri != null) {
                try (OutputStream outputStream = getContext().getContentResolver().openOutputStream(uri)) {
                    document.writeTo(outputStream);
                    Toast.makeText(getContext(), "PDF saved to Downloads", Toast.LENGTH_LONG).show();
                    sharePdf(uri);
                } catch (IOException e) { e.printStackTrace(); }
            }
        } else {
            File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName);
            try {
                document.writeTo(new FileOutputStream(file));
                Toast.makeText(getContext(), "PDF saved to Downloads", Toast.LENGTH_LONG).show();
                Uri uri = FileProvider.getUriForFile(getContext(), getContext().getPackageName() + ".provider", file);
                sharePdf(uri);
            } catch (IOException e) { e.printStackTrace(); }
        }
        document.close();
    }

    private void sharePdf(Uri uri) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("application/pdf");
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(intent, "Share Assignment Cover Page"));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
