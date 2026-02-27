package com.safecloud.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.safecloud.app.R;
import com.safecloud.app.models.FileMetadata;
import com.safecloud.app.utils.FileUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter for file list.
 */
public class FileListAdapter extends RecyclerView.Adapter<FileListAdapter.VH> {

    private final List<FileMetadata> items = new ArrayList<>();
    private OnItemClickListener onItemClick;
    private OnMoreClickListener onMoreClick;

    public interface OnItemClickListener {
        void onItemClick(FileMetadata m);
    }

    public interface OnMoreClickListener {
        void onMoreClick(FileMetadata m);
    }

    public void setOnItemClickListener(OnItemClickListener l) {
        onItemClick = l;
    }

    public void setOnMoreClickListener(OnMoreClickListener l) {
        onMoreClick = l;
    }

    public void setItems(List<FileMetadata> list) {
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
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_file, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        FileMetadata m = items.get(position);
        h.fileName.setText(m.getOriginalFileName() != null ? m.getOriginalFileName() : "file");
        h.fileSize.setText(formatBytes(m.getFileSize()));

        // Set icon and background color based on file type
        String ext = FileUtils.getExtension(m.getOriginalFileName()).toLowerCase();
        int iconRes;
        int bgColor;

        // Determine icon and color based on file extension
        if (ext.equals(".mp4") || ext.equals(".avi") || ext.equals(".mov") || ext.equals(".mkv") || ext.equals(".webm")) {
            // Video files - red/coral
            iconRes = R.drawable.ic_video;
            bgColor = 0xFFE74C3C; // Red
        } else if (ext.equals(".mp3") || ext.equals(".wav") || ext.equals(".flac") || ext.equals(".aac") || ext.equals(".m4a")) {
            // Music files - teal/cyan
            iconRes = R.drawable.ic_music;
            bgColor = 0xFF26A69A; // Teal
        } else if (ext.equals(".png") || ext.equals(".jpg") || ext.equals(".jpeg") || ext.equals(".gif") || ext.equals(".webp") || ext.equals(".bmp")) {
            // Image files - pink/magenta
            iconRes = R.drawable.ic_image;
            bgColor = 0xFFE91E63; // Pink
        } else if (ext.equals(".pdf") || ext.equals(".doc") || ext.equals(".docx") || ext.equals(".txt") || ext.equals(".xls") || ext.equals(".xlsx")) {
            // Document files - orange
            iconRes = R.drawable.ic_document;
            bgColor = 0xFFFF9800; // Orange
        } else if (m.getOriginalFileName() != null && !m.getOriginalFileName().contains(".")) {
            // Folders - teal
            iconRes = R.drawable.ic_folder;
            bgColor = 0xFF26A69A; // Teal
        } else {
            // Other files - purple
            iconRes = R.drawable.ic_file;
            bgColor = 0xFF9B5DE5; // Purple
        }

        h.fileIcon.setImageResource(iconRes);
        h.fileIconBg.setCardBackgroundColor(bgColor);

        h.itemView.setOnClickListener(v -> {
            if (onItemClick != null) onItemClick.onItemClick(m);
        });
        h.btnMore.setOnClickListener(v -> {
            if (onMoreClick != null) onMoreClick.onMoreClick(m);
        });
    }

    private static String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView fileName, fileSize;
        final ImageButton btnMore;
        final ImageView fileIcon;
        final CardView fileIconBg;

        VH(View v) {
            super(v);
            fileName = v.findViewById(R.id.fileName);
            fileSize = v.findViewById(R.id.fileSize);
            btnMore = v.findViewById(R.id.btnMore);
            fileIcon = v.findViewById(R.id.fileIcon);
            fileIconBg = v.findViewById(R.id.fileIconBg);
        }
    }
}
