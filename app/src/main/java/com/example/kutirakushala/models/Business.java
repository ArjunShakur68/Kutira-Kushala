package com.example.kutirakushala.models;

import com.google.firebase.firestore.DocumentId;

import java.util.HashMap;
import java.util.Map;

public class Business {
    @DocumentId
    private String id;
    private String ownerUid;
    private String businessName;
    private String ownerName;
    private String skillArea;       // e.g. "Basket Weaving", "Agarbatti", "Papad"
    private String category;        // "Food" / "Craft" / "Other"
    private String location;        // City, State
    private String description;
    private String phoneNumber;
    private String teamPhotoUrl;
    private long dailyCapacity;     // e.g. 500
    private String capacityUnit;    // "baskets/day"
    private long currentWeekCapacity; // Capacity Meter "Ready to take orders for X units this week"
    private boolean takingOrders;
    private long createdAt;

    public Business() {
        // Required empty constructor for Firestore
    }

    public Business(String ownerUid, String businessName, String ownerName, String skillArea,
                    String category, String location, String description, String phoneNumber,
                    String teamPhotoUrl, long dailyCapacity, String capacityUnit,
                    long currentWeekCapacity, boolean takingOrders) {
        this.ownerUid = ownerUid;
        this.businessName = businessName;
        this.ownerName = ownerName;
        this.skillArea = skillArea;
        this.category = category;
        this.location = location;
        this.description = description;
        this.phoneNumber = phoneNumber;
        this.teamPhotoUrl = teamPhotoUrl;
        this.dailyCapacity = dailyCapacity;
        this.capacityUnit = capacityUnit;
        this.currentWeekCapacity = currentWeekCapacity;
        this.takingOrders = takingOrders;
        this.createdAt = System.currentTimeMillis();
    }

    public Map<String, Object> toMap() {
        Map<String, Object> m = new HashMap<>();
        m.put("ownerUid", ownerUid);
        m.put("businessName", businessName);
        m.put("ownerName", ownerName);
        m.put("skillArea", skillArea);
        m.put("category", category);
        m.put("location", location);
        m.put("description", description);
        m.put("phoneNumber", phoneNumber);
        m.put("teamPhotoUrl", teamPhotoUrl);
        m.put("dailyCapacity", dailyCapacity);
        m.put("capacityUnit", capacityUnit);
        m.put("currentWeekCapacity", currentWeekCapacity);
        m.put("takingOrders", takingOrders);
        m.put("createdAt", createdAt);
        return m;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getOwnerUid() { return ownerUid; }
    public void setOwnerUid(String ownerUid) { this.ownerUid = ownerUid; }
    public String getBusinessName() { return businessName; }
    public void setBusinessName(String businessName) { this.businessName = businessName; }
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public String getSkillArea() { return skillArea; }
    public void setSkillArea(String skillArea) { this.skillArea = skillArea; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getTeamPhotoUrl() { return teamPhotoUrl; }
    public void setTeamPhotoUrl(String teamPhotoUrl) { this.teamPhotoUrl = teamPhotoUrl; }
    public long getDailyCapacity() { return dailyCapacity; }
    public void setDailyCapacity(long dailyCapacity) { this.dailyCapacity = dailyCapacity; }
    public String getCapacityUnit() { return capacityUnit; }
    public void setCapacityUnit(String capacityUnit) { this.capacityUnit = capacityUnit; }
    public long getCurrentWeekCapacity() { return currentWeekCapacity; }
    public void setCurrentWeekCapacity(long currentWeekCapacity) { this.currentWeekCapacity = currentWeekCapacity; }
    public boolean isTakingOrders() { return takingOrders; }
    public void setTakingOrders(boolean takingOrders) { this.takingOrders = takingOrders; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
