package com.example.kutirakushala.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.kutirakushala.R;
import com.example.kutirakushala.models.Product;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.VH> {

    public interface OnProductDelete {
        void onDelete(Product product);
    }

    private final Context context;
    private final List<Product> items;
    private final boolean showDelete;
    private final OnProductDelete deleteListener;

    public ProductAdapter(Context context, List<Product> items, boolean showDelete,
                          OnProductDelete deleteListener) {
        this.context = context;
        this.items = items;
        this.showDelete = showDelete;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_product_card, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Product p = items.get(pos);
        h.tvName.setText(p.getName());
        h.tvDescription.setText(p.getDescription());
        h.tvPrice.setText(String.format("₹ %.2f %s", p.getWholesalePrice(),
                p.getUnit() == null ? "" : p.getUnit()));
        h.tvMinOrder.setText("Min order: " + p.getMinOrderQty());

        if (p.getImageUrl() != null && !p.getImageUrl().isEmpty()) {
            Glide.with(context).load(p.getImageUrl())
                    .placeholder(R.drawable.ic_product_placeholder)
                    .into(h.ivProduct);
        } else {
            h.ivProduct.setImageResource(R.drawable.ic_product_placeholder);
        }

        if (showDelete) {
            h.btnDelete.setVisibility(View.VISIBLE);
            h.btnDelete.setOnClickListener(v -> {
                if (deleteListener != null) deleteListener.onDelete(p);
            });
        } else {
            h.btnDelete.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView ivProduct;
        TextView tvName, tvDescription, tvPrice, tvMinOrder;
        ImageButton btnDelete;

        VH(@NonNull View v) {
            super(v);
            ivProduct = v.findViewById(R.id.ivProduct);
            tvName = v.findViewById(R.id.tvProductName);
            tvDescription = v.findViewById(R.id.tvProductDescription);
            tvPrice = v.findViewById(R.id.tvProductPrice);
            tvMinOrder = v.findViewById(R.id.tvMinOrder);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}
