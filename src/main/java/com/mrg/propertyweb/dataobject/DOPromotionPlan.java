package com.mrg.propertyweb.dataobject;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

/**
 *
 * @author suranga
 */
public class DOPromotionPlan {

    private String pid;
    private String promotionPlanId;
    private long promotionDeadline;
    private double promotionBudget;
    private double totalCost;
    private JsonObject promotionTypes;
    private String status;
    private long createdAt;
    private long updatedAt;
    private JsonArray promotions;

    public String getPid() {
        return pid;
    }

    public void setPid(String pid) {
        this.pid = pid;
    }

    public String getPromotionPlanId() {
        return promotionPlanId;
    }

    public void setPromotionPlanId(String promotionPlanId) {
        this.promotionPlanId = promotionPlanId;
    }

    public long getPromotionDeadline() {
        return promotionDeadline;
    }

    public void setPromotionDeadline(long promotionDeadline) {
        this.promotionDeadline = promotionDeadline;
    }

    public double getPromotionBudget() {
        return promotionBudget;
    }

    public void setPromotionBudget(double promotionBudget) {
        this.promotionBudget = promotionBudget;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(double totalCost) {
        this.totalCost = totalCost;
    }

    public JsonObject getPromotionTypes() {
        return promotionTypes;
    }

    public void setPromotionTypes(JsonObject promotionTypes) {
        this.promotionTypes = promotionTypes;
    }

    public JsonArray getPromotions() {
        return promotions;
    }

    public void setPromotions(JsonArray promotions) {
        this.promotions = promotions;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

}
