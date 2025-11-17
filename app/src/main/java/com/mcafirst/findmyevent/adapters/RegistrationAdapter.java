package com.mcafirst.findmyevent.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.mcafirst.findmyevent.R;
import com.mcafirst.findmyevent.models.Registration;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class RegistrationAdapter extends RecyclerView.Adapter<RegistrationAdapter.VH> {
    private final List<Registration> items;

    public RegistrationAdapter(List<Registration> items) { this.items = items; }

    @Override
    public VH onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_registration, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(VH holder, int position) {
        Registration r = items.get(position);
        holder.tvUser.setText(r.getUserId());
        holder.tvTicket.setText(r.getTicketId());
        holder.btnCheckin.setOnClickListener(v -> {
            FirebaseDatabase.getInstance().getReference("registrations").child(r.getId())
                    .child("checkedIn").setValue(true)
                    .addOnSuccessListener(aVoid -> holder.btnCheckin.setEnabled(false));
        });
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvUser, tvTicket;
        Button btnCheckin;
        VH(View itemView) {
            super(itemView);
            tvUser = itemView.findViewById(R.id.tvUser);
            tvTicket = itemView.findViewById(R.id.tvTicket);
            btnCheckin = itemView.findViewById(R.id.btnCheckin);
        }
    }
}
