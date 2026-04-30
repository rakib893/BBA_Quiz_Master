package com.rakib.bbaquizmaster;

import android.content.Context;
import android.widget.TextView;

import com.github.mikephil.charting.components.MarkerView;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.utils.MPPointF;

import java.util.ArrayList;

public class CustomMarkerView extends MarkerView {

    private final TextView tvContent;
    private final ArrayList<String> fullNames;

    public CustomMarkerView(Context context, int layoutResource, ArrayList<String> fullNames) {
        super(context, layoutResource);
        tvContent = findViewById(R.id.tvContent);
        this.fullNames = fullNames;
    }

    @Override
    public void refreshContent(Entry e, Highlight highlight) {
        int index = (int) e.getX();
        if (index >= 0 && index < fullNames.size()) {
            tvContent.setText(fullNames.get(index) + ": " + (int) e.getY() + "%");
        }
        super.refreshContent(e, highlight);
    }

    @Override
    public MPPointF getOffset() {
        return new MPPointF(-(getWidth() / 2f), -getHeight());
    }
}
