package com.mcafirst.findmyevent.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mcafirst.findmyevent.R;

import java.util.List;

public class RegisteredUserAdapter extends RecyclerView.Adapter<RegisteredUserAdapter.UserViewHolder> {

    private List<String> userNames;

    public RegisteredUserAdapter(List<String> userNames) {
        this.userNames = userNames;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_registered_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        holder.userName.setText(userNames.get(position));
    }

    @Override
    public int getItemCount() {
        return userNames.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView userName;

        UserViewHolder(@NonNull View itemView) {
            super(itemView);
            userName = itemView.findViewById(R.id.user_name_text);
        }
    }
}
