package com.rakib.bbaquizmaster;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.imageview.ShapeableImageView;
import java.util.List;

public class AboutUsAdapter extends RecyclerView.Adapter<AboutUsAdapter.ViewHolder> {

    private Context context;
    private List<AboutUsItem> items;
    private boolean isBengali = false;

    public AboutUsAdapter(Context context, List<AboutUsItem> items) {
        this.context = context;
        this.items = items;
    }

    public void setBengali(boolean bengali) {
        isBengali = bengali;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_about_us, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AboutUsItem item = items.get(position);
        
        holder.tvTitle.setText(isBengali ? item.getTitleBn() : item.getTitleEn());
        holder.tvDescription.setText(isBengali ? item.getDescBn() : item.getDescEn());
        holder.ivIcon.setImageResource(item.getIconRes());
        
        int color = ContextCompat.getColor(context, item.getColorRes());
        holder.ivIcon.setBackgroundTintList(ColorStateList.valueOf(color));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ShapeableImageView ivIcon;
        TextView tvTitle, tvDescription;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.iv_icon);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvDescription = itemView.findViewById(R.id.tv_description);
        }
    }
}
