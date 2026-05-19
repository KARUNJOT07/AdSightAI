package com.adsight.ai.ui.dashboard;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.adsight.ai.R;
import com.adsight.ai.data.model.Campaign;

import java.util.ArrayList;
import java.util.List;

public class CampaignAdapter extends RecyclerView.Adapter<CampaignAdapter.ViewHolder> {

    public interface OnCampaignClickListener {
        void onCampaignClick(Campaign campaign);
    }

    private List<Campaign> campaigns = new ArrayList<>();
    private final OnCampaignClickListener listener;

    public CampaignAdapter(OnCampaignClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Campaign> list) {
        campaigns = (list != null) ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_campaign, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(campaigns.get(position), listener);
    }

    @Override
    public int getItemCount() { return campaigns.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvName, tvPlatform, tvRoas, tvCtr, tvSpend, tvHealth, tvStatus;

        ViewHolder(View v) {
            super(v);
            cardView   = v.findViewById(R.id.cardView);
            tvName     = v.findViewById(R.id.tvCampaignName);
            tvPlatform = v.findViewById(R.id.tvPlatform);
            tvRoas     = v.findViewById(R.id.tvRoas);
            tvCtr      = v.findViewById(R.id.tvCtr);
            tvSpend    = v.findViewById(R.id.tvSpend);
            tvHealth   = v.findViewById(R.id.tvHealth);
            tvStatus   = v.findViewById(R.id.tvStatus);
        }

        void bind(Campaign c, OnCampaignClickListener listener) {
            Context ctx = itemView.getContext();

            tvName.setText(c.name);
            tvPlatform.setText(c.platform);
            tvRoas.setText(String.format("%.2fx", c.getRoas()));
            tvCtr.setText(String.format("%.2f%%", c.getCtr()));
            tvSpend.setText(String.format("$%,.0f / $%,.0f", c.spend, c.budget));
            tvStatus.setText(c.status);

            // Health badge colour
            String health = c.getHealthStatus();
            tvHealth.setText(health);
            int colorRes;
            switch (health) {
                case "Good":     colorRes = R.color.health_good;     break;
                case "Warning":  colorRes = R.color.health_warning;  break;
                default:         colorRes = R.color.health_critical; break;
            }
            tvHealth.setBackgroundTintList(
                    ContextCompat.getColorStateList(ctx, colorRes));

            // Platform text colour
            tvPlatform.setTextColor(
                    c.platform.contains("Google")
                    ? ContextCompat.getColor(ctx, R.color.google_blue)
                    : ContextCompat.getColor(ctx, R.color.meta_blue));

            itemView.setOnClickListener(v -> listener.onCampaignClick(c));
        }
    }
}
