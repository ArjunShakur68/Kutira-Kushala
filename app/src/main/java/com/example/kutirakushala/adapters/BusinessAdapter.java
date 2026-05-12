package com.example.kutirakushala.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.kutirakushala.R;
import com.example.kutirakushala.activities.BusinessDetailActivity;
import com.example.kutirakushala.models.Business;
import com.example.kutirakushala.utils.Constants;

import java.util.List;

public class BusinessAdapter extends RecyclerView.Adapter<BusinessAdapter.VH> {

    private final Context context;
    private final List<Business> items;

    public BusinessAdapter(Context context, List<Business> items) {
        this.context = context;
        this.items = items;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_business_card, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Business b = items.get(position);
        h.tvBusinessName.setText(b.getBusinessName());
        h.tvSkill.setText(b.getSkillArea());
        h.tvLocation.setText("📍 " + b.getLocation());
        h.tvCategory.setText(b.getCategory());
        h.tvCapacity.setText("Capacity: " + b.getDailyCapacity() + " " +
                (b.getCapacityUnit() == null ? "" : b.getCapacityUnit()));
        if (b.isTakingOrders()) {
            h.tvStatus.setText("● Accepting Orders");
            h.tvStatus.setTextColor(context.getResources().getColor(R.color.green_700));
        } else {
            h.tvStatus.setText("● Paused");
            h.tvStatus.setTextColor(context.getResources().getColor(R.color.red_700));
        }

        if (b.getTeamPhotoUrl() != null && !b.getTeamPhotoUrl().isEmpty()) {
            Glide.with(context).load(b.getTeamPhotoUrl())
                    .placeholder(R.drawable.ic_business_placeholder)
                    .into(h.ivPhoto);
        } else {
            h.ivPhoto.setImageResource(R.drawable.ic_business_placeholder);
        }

        h.card.setOnClickListener(v -> {
            Intent i = new Intent(context, BusinessDetailActivity.class);
            i.putExtra(Constants.EXTRA_BUSINESS_ID, b.getId());
            i.putExtra(Constants.EXTRA_BUSINESS_NAME, b.getBusinessName());
            context.startActivity(i);
        });
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        CardView card;
        ImageView ivPhoto;
        TextView tvBusinessName, tvSkill, tvLocation, tvCategory, tvCapacity, tvStatus;

        VH(@NonNull View v) {
            super(v);
            card = v.findViewById(R.id.card);
            ivPhoto = v.findViewById(R.id.ivPhoto);
            tvBusinessName = v.findViewById(R.id.tvBusinessName);
            tvSkill = v.findViewById(R.id.tvSkill);
            tvLocation = v.findViewById(R.id.tvLocation);
            tvCategory = v.findViewById(R.id.tvCategory);
            tvCapacity = v.findViewById(R.id.tvCapacity);
            tvStatus = v.findViewById(R.id.tvStatus);
        }
    }
}
