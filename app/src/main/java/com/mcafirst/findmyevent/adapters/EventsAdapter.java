package com.mcafirst.findmyevent.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.mcafirst.findmyevent.R;
import com.mcafirst.findmyevent.models.Event;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class EventsAdapter extends RecyclerView.Adapter<EventsAdapter.VH> {

    public interface OnEventClickListener { void onEventClick(Event event); }
    private final List<Event> items;
    private final OnEventClickListener listener;
    private final SimpleDateFormat sdfDate = new SimpleDateFormat("dd MMM", Locale.getDefault());
    private final SimpleDateFormat sdfTime = new SimpleDateFormat("hh:mm a", Locale.getDefault());

    public EventsAdapter(List<Event> items, OnEventClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @Override
    public VH onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(VH holder, int position) {
        Event e = items.get(position);
        holder.tvTitle.setText(e.getTitle() == null ? "No title" : e.getTitle());
        if (e.getEventTimestamp() > 0) {
            Date eventDate = new Date(e.getEventTimestamp());
            holder.tvDate.setText(sdfDate.format(eventDate));
            holder.tvTime.setText(sdfTime.format(eventDate));
        } else {
            holder.tvDate.setText("");
            holder.tvTime.setText("");
        }

        boolean isEventClosed = e.getEventTimestamp() > 0 && e.getEventTimestamp() < System.currentTimeMillis();

        if (isEventClosed) {
            holder.tvTitle.setTextColor(Color.GRAY);
            holder.tvDate.setTextColor(Color.GRAY);
            holder.tvTime.setTextColor(Color.GRAY);
            holder.upvoteCountText.setVisibility(View.GONE);
        } else {
            holder.tvTitle.setTextColor(Color.BLACK);
            holder.tvDate.setTextColor(Color.BLACK);
            holder.tvTime.setTextColor(Color.BLACK);
            holder.upvoteCountText.setVisibility(View.VISIBLE);
            holder.upvoteCountText.setText("🔥 " + e.getUpvoteCount());
        }

        // Load image
        if (e.getImageUrl() != null && !e.getImageUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext()).load(e.getImageUrl()).into(holder.imgCover);
        } else {
            loadRandomImage(holder.imgCover, e.getCategory());
        }

        holder.itemView.setOnClickListener(v -> listener.onEventClick(e));
    }

    @Override
    public int getItemCount() { return items.size(); }

    private void loadRandomImage(ImageView imageView, String category) {
        List<String> images;
        if (category == null) {
            category = "General";
        }
        switch (category.toLowerCase()) {
            case "tech":
                images = Arrays.asList(
                        "https://images.pexels.com/photos/256541/pexels-photo-256541.jpeg",
                        "https://images.pexels.com/photos/92904/pexels-photo-92904.jpeg",
                        "https://images.pexels.com/photos/3861969/pexels-photo-3861969.jpeg"
                );
                break;
            case "cultural":
                images = Arrays.asList(
                        "https://images.pexels.com/photos/1190298/pexels-photo-1190298.jpeg",
                        "https://images.pexels.com/photos/2263436/pexels-photo-2263436.jpeg",
                        "https://images.pexels.com/photos/2747449/pexels-photo-2747449.jpeg"
                );
                break;
            case "club":
                images = Arrays.asList(
                        "https://images.pexels.com/photos/1105666/pexels-photo-1105666.jpeg",
                        "https://images.pexels.com/photos/1763075/pexels-photo-1763075.jpeg",
                        "https://images.pexels.com/photos/2111015/pexels-photo-2111015.jpeg"
                );
                break;
            default:
                images = Arrays.asList(
                        "https://images.pexels.com/photos/2774556/pexels-photo-2774556.jpeg",
                        "https://images.pexels.com/photos/3171837/pexels-photo-3171837.jpeg",
                        "https://images.pexels.com/photos/20787/pexels-photo.jpg"
                );
                break;
        }

        String randomImageUrl = images.get(new Random().nextInt(images.size()));

        Glide.with(imageView.getContext())
                .load(randomImageUrl)
                .into(imageView);
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView imgCover;
        TextView tvTitle, tvDate, tvTime, upvoteCountText;
        VH(View itemView) {
            super(itemView);
            imgCover = itemView.findViewById(R.id.imgCover);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvTime = itemView.findViewById(R.id.tvTime);
            upvoteCountText = itemView.findViewById(R.id.upvote_count_text);
        }
    }
}
