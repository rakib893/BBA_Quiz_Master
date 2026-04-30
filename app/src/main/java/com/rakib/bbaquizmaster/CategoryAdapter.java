package com.rakib.bbaquizmaster;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    private final Context context;
    private final List<Category> categories;

    public CategoryAdapter(Context context, List<Category> categories) {
        this.context = context;
        this.categories = categories;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = categories.get(position);
        
        holder.tvName.setText(category.getName());
        holder.tvSubjectCode.setText("Code: " + category.getSubjectCode());
        
        if (category.getIconUrl() != null && !category.getIconUrl().isEmpty()) {
            Glide.with(context)
                    .load(category.getIconUrl())
                    .placeholder(R.drawable.ic_certificate)
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .into(holder.ivIcon);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, SubjectDetailActivity.class);
            // ID পাস করার সময় long ব্যবহার করা হচ্ছে
            intent.putExtra("category_id", category.getId());
            intent.putExtra("name", category.getName());
            intent.putExtra("code", category.getSubjectCode());
            intent.putExtra("image", category.getIconUrl());
            intent.putExtra("about", category.getAbout());
            intent.putExtra("slogan", category.getSlogan());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return categories != null ? categories.size() : 0;
    }

    public static class CategoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvSubjectCode;
        ImageView ivIcon;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_category_name);
            tvSubjectCode = itemView.findViewById(R.id.tv_quiz_count);
            ivIcon = itemView.findViewById(R.id.iv_category_icon);
        }
    }
}
