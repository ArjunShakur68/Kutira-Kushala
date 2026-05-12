package com.example.kutirakushala.models;

import com.google.firebase.firestore.DocumentId;

import java.util.HashMap;
import java.util.Map;

public class Product {
    @DocumentId
    private String id;
    private String businessId;
    private String name;
    private String description;
    private double wholesalePrice;
    private String unit;            // e.g., "per piece", "per kg", "per dozen"
    private long minOrderQty;
    private String imageUrl;
    private long createdAt;

    public Product() {}

    public Product(String businessId, String name, String description, double wholesalePrice,
                   String unit, long minOrderQty, String imageUrl) {
        this.businessId = businessId;
        this.name = name;
        this.description = description;
        this.wholesalePrice = wholesalePrice;
        this.unit = unit;
        this.minOrderQty = minOrderQty;
        this.imageUrl = imageUrl;
        this.createdAt = System.currentTimeMillis();
    }

    public Map<String, Object> toMap() {
        Map<String, Object> m = new HashMap<>();
        m.put("businessId", businessId);
        m.put("name", name);
        m.put("description", description);
        m.put("wholesalePrice", wholesalePrice);
        m.put("unit", unit);
        m.put("minOrderQty", minOrderQty);
        m.put("imageUrl", imageUrl);
        m.put("createdAt", createdAt);
        return m;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getBusinessId() { return businessId; }
    public void setBusinessId(String businessId) { this.businessId = businessId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getWholesalePrice() { return wholesalePrice; }
    public void setWholesalePrice(double wholesalePrice) { this.wholesalePrice = wholesalePrice; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public long getMinOrderQty() { return minOrderQty; }
    public void setMinOrderQty(long minOrderQty) { this.minOrderQty = minOrderQty; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
