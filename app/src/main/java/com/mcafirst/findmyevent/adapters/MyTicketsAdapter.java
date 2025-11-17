package com.mcafirst.findmyevent.adapters;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.mcafirst.findmyevent.R;
import com.mcafirst.findmyevent.activities.TicketActivity;
import com.mcafirst.findmyevent.models.Registration;

import java.util.List;

public class MyTicketsAdapter extends RecyclerView.Adapter<MyTicketsAdapter.VH> {
    private final List<Registration> items;

    public MyTicketsAdapter(List<Registration> items) { this.items = items; }

    @Override
    public VH onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(VH holder, int position) {
        Registration r = items.get(position);
        holder.title.setText("Ticket: " + r.getTicketId());
        holder.subtitle.setText("Event: " + r.getEventId());
        holder.itemView.setOnClickListener(v -> {
            Intent i = new Intent(v.getContext(), TicketActivity.class);
            i.putExtra("ticketId", r.getTicketId());
            i.putExtra("eventId", r.getEventId());
            v.getContext().startActivity(i);
        });
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, subtitle;
        VH(View itemView) {
            super(itemView);
            title = itemView.findViewById(android.R.id.text1);
            subtitle = itemView.findViewById(android.R.id.text2);
        }
    }
}
