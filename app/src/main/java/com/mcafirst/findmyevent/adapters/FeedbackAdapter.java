package com.mcafirst.findmyevent.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mcafirst.findmyevent.R;
import com.mcafirst.findmyevent.models.Feedback;

import java.util.List;

public class FeedbackAdapter extends RecyclerView.Adapter<FeedbackAdapter.ViewHolder> {

    private List<Feedback> feedbackList;

    public FeedbackAdapter(List<Feedback> feedbackList) {
        this.feedbackList = feedbackList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_feedback, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Feedback feedback = feedbackList.get(position);
        holder.feedbackUser.setText(feedback.getUserName());
        holder.feedbackText.setText(feedback.getFeedbackText());
    }

    @Override
    public int getItemCount() {
        return feedbackList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView feedbackUser;
        public TextView feedbackText;

        public ViewHolder(View itemView) {
            super(itemView);
            feedbackUser = itemView.findViewById(R.id.feedback_user);
            feedbackText = itemView.findViewById(R.id.feedback_text);
        }
    }
}
