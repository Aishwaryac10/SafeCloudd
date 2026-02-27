package com.safecloud.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.safecloud.app.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for category cards on home screen (Music, Documents, Pictures).
 */
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.VH> {

    private final List<CategoryItem> items = new ArrayList<>();
    private OnCategoryClickListener listener;

    public interface OnCategoryClickListener {
        void onCategoryClick(CategoryItem item);
    }

    public void setOnCategoryClickListener(OnCategoryClickListener l) {
        this.listener = l;
    }

    public void setItems(List<CategoryItem> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        CategoryItem item = items.get(position);
        h.name.setText(item.name);
        h.count.setText(item.count + " " + h.itemView.getContext().getString(R.string.files));
        if (h.total != null) {
            h.total.setText(item.totalCount + " " + h.itemView.getContext().getString(R.string.files));
        }
        h.icon.setImageResource(item.iconRes);
        h.iconBg.setCardBackgroundColor(item.bgColor);
        h.progress.setProgress(item.progressPercent);

        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onCategoryClick(item);
        });
    }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView icon;
        final CardView iconBg;
        final TextView name, count, total;
        final ProgressBar progress;

        VH(View v) {
            super(v);
            icon = v.findViewById(R.id.categoryIcon);
            iconBg = v.findViewById(R.id.categoryIconBg);
            name = v.findViewById(R.id.categoryName);
            count = v.findViewById(R.id.categoryCount);
            total = v.findViewById(R.id.categoryTotal);
            progress = v.findViewById(R.id.categoryProgress);
        }
    }

    public static class CategoryItem {
        public String name;
        public int count;
        public int totalCount;
        public int iconRes;
        public int bgColor; // Actual color value (not resource ID)
        public int progressPercent;

        public CategoryItem(String name, int count, int totalCount, int iconRes, int bgColor, int progressPercent) {
            this.name = name;
            this.count = count;
            this.totalCount = totalCount;
            this.iconRes = iconRes;
            this.bgColor = bgColor;
            this.progressPercent = progressPercent;
        }

        // Backward compatibility constructor
        public CategoryItem(String name, int count, int iconRes, int bgColor, int progressPercent) {
            this(name, count, count, iconRes, bgColor, progressPercent);
        }
    }
}
