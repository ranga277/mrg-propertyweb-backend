/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataobject;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;

/**
 *
 * @author Suranga
 */
public class DOProperty {

    private String pid;
    private String propertyId;
    private String referencePid;
    private String referencePropertyId;
    private String prefix;
    private String sellerId;
    private String sellerName;
    private String sellerType;
    private String sellerMobile;
    private String sellerSalutation;
    private String rentAgentId;
    private String rentAgentName;
    private String rentAgentSalutation;
    private String rentAgetMobile;
    private String sellAgentId;
    private String sellAgentName;
    private String sellAgentSalutation;
    private String sellAgentMobile;
    private String ownership;
    private String note;
    private String propertyClass;
    private ArrayList<String> categories = new ArrayList<>();
    private String dsDivision;
    private String province;
    private String district;
    private boolean isLocationCanShare;
    private String previewImageUrl;
    private String obsoleteURL;
    private double locationLatitude;
    private double locationLongitude;
    private String locationCity;
    private int managementFee;
    private boolean exclusive;
    private String rentOrSell;
    private boolean sameAsOwner;
    private boolean keyIsAvailable;
    private DORentInformation rentInformation;
    private DOSellInformation sellInformation;
    private ArrayList<DODocument> documents = new ArrayList<>();
    private String status;
    private String promotionPlanStatus;
    private String commissionAgreementStatus;
    private String caStatusType;
    private String propertyInspectionStatus;
    private String commissionAgreementInformedMethod;
    private String propertyGrade;
    private double promotionalTargetBudget;
    private boolean promotionPlanCompleteStatus;
    private long promotionDeadline;
    private JsonObject data;
    private boolean locationVerified;
    private boolean recommended;
    private boolean unaccompaniedViewingPermitted;
    private String uniqueSellingProposition;
    private String technicalBrandedFeatures;
    private String aestheticDesignFeatures;
    private String inspectionArrangements;
    private String sourceType;
    private JsonObject sourceData;
    private boolean caRequired;
    private String caType;
    private long availableAt;
    private long createdAt;
    private String createdBy;
    private long updatedAt;
    private String promotionUser;
    private String inspectionUser;
    private JsonArray owners;

    public String getPid() {
        return pid;
    }

    public void setPid(String pid) {
        this.pid = pid;
    }

    public String getPropertyId() {
        return propertyId;
    }

    public void setPropertyId(String propertyId) {
        this.propertyId = propertyId;
    }

    public String getReferencePid() {
        return referencePid;
    }

    public void setReferencePid(String referencePid) {
        this.referencePid = referencePid;
    }

    public String getReferencePropertyId() {
        return referencePropertyId;
    }

    public void setReferencePropertyId(String referencePropertyId) {
        this.referencePropertyId = referencePropertyId;
    }

    public String getPrefix() {
        return prefix;
    }

    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }

    public String getSellerId() {
        return sellerId;
    }

    public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }

    public String getSellerName() {
        return sellerName;
    }

    public void setSellerName(String sellerName) {
        this.sellerName = sellerName;
    }

    public String getSellerType() {
        return sellerType;
    }

    public void setSellerType(String sellerType) {
        this.sellerType = sellerType;
    }

    public String getSellerMobile() {
        return sellerMobile;
    }

    public void setSellerMobile(String sellerMobile) {
        this.sellerMobile = sellerMobile;
    }

    public String getSellerSalutation() {
        return sellerSalutation;
    }

    public void setSellerSalutation(String sellerSalutation) {
        this.sellerSalutation = sellerSalutation;
    }

    public String getRentAgentId() {
        return rentAgentId;
    }

    public void setRentAgentId(String rentAgentId) {
        this.rentAgentId = rentAgentId;
    }

    public String getRentAgentName() {
        return rentAgentName;
    }

    public void setRentAgentName(String rentAgentName) {
        this.rentAgentName = rentAgentName;
    }

    public String getRentAgentSalutation() {
        return rentAgentSalutation;
    }

    public void setRentAgentSalutation(String rentAgentSalutation) {
        this.rentAgentSalutation = rentAgentSalutation;
    }

    public String getRentAgetMobile() {
        return rentAgetMobile;
    }

    public void setRentAgetMobile(String rentAgetMobile) {
        this.rentAgetMobile = rentAgetMobile;
    }

    public String getSellAgentId() {
        return sellAgentId;
    }

    public void setSellAgentId(String sellAgentId) {
        this.sellAgentId = sellAgentId;
    }

    public String getSellAgentName() {
        return sellAgentName;
    }

    public void setSellAgentName(String sellAgentName) {
        this.sellAgentName = sellAgentName;
    }

    public String getSellAgentSalutation() {
        return sellAgentSalutation;
    }

    public void setSellAgentSalutation(String sellAgentSalutation) {
        this.sellAgentSalutation = sellAgentSalutation;
    }

    public String getSellAgentMobile() {
        return sellAgentMobile;
    }

    public void setSellAgentMobile(String sellAgentMobile) {
        this.sellAgentMobile = sellAgentMobile;
    }

    public String getOwnership() {
        return ownership;
    }

    public void setOwnership(String ownership) {
        this.ownership = ownership;
    }

//    public String getOwners() {
//        return owners;
//    }
//    public void setOwners(String owners) {
//        this.owners = owners;
//    }
    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getPropertyClass() {
        return propertyClass;
    }

    public void setPropertyClass(String propertyClass) {
        this.propertyClass = propertyClass;
    }

    public ArrayList<String> getCategories() {
        return categories;
    }

    public void setCategories(ArrayList<String> categories) {
        this.categories = categories;
    }

    public String getDsDivision() {
        return dsDivision;
    }

    public void setDsDivision(String dsDivision) {
        this.dsDivision = dsDivision;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public boolean isIsLocationCanShare() {
        return isLocationCanShare;
    }

    public void setIsLocationCanShare(boolean isLocationCanShare) {
        this.isLocationCanShare = isLocationCanShare;
    }

    public String getPreviewImageUrl() {
        return previewImageUrl;
    }

    public void setPreviewImageUrl(String previewImageUrl) {
        this.previewImageUrl = previewImageUrl;
    }

    public String getObsoleteURL() {
        return obsoleteURL;
    }

    public void setObsoleteURL(String obsoleteURL) {
        this.obsoleteURL = obsoleteURL;
    }

    public double getLocationLatitude() {
        return locationLatitude;
    }

    public void setLocationLatitude(double locationLatitude) {
        this.locationLatitude = locationLatitude;
    }

    public double getLocationLongitude() {
        return locationLongitude;
    }

    public void setLocationLongitude(double locationLongitude) {
        this.locationLongitude = locationLongitude;
    }

    public String getLocationCity() {
        return locationCity;
    }

    public void setLocationCity(String locationCity) {
        this.locationCity = locationCity;
    }

    public int getManagementFee() {
        return managementFee;
    }

    public void setManagementFee(int managementFee) {
        this.managementFee = managementFee;
    }

    public boolean isExclusive() {
        return exclusive;
    }

    public void setExclusive(boolean exclusive) {
        this.exclusive = exclusive;
    }

    public String getRentOrSell() {
        return rentOrSell;
    }

    public void setRentOrSell(String rentOrSell) {
        this.rentOrSell = rentOrSell;
    }

    public boolean isSameAsOwner() {
        return sameAsOwner;
    }

    public void setSameAsOwner(boolean sameAsOwner) {
        this.sameAsOwner = sameAsOwner;
    }

    public boolean isKeyIsAvailable() {
        return keyIsAvailable;
    }

    public void setKeyIsAvailable(boolean keyIsAvailable) {
        this.keyIsAvailable = keyIsAvailable;
    }

    public DORentInformation getRentInformation() {
        return rentInformation;
    }

    public void setRentInformation(DORentInformation rentInformation) {
        this.rentInformation = rentInformation;
    }

    public DOSellInformation getSellInformation() {
        return sellInformation;
    }

    public void setSellInformation(DOSellInformation sellInformation) {
        this.sellInformation = sellInformation;
    }

    public ArrayList<DODocument> getDocuments() {
        return documents;
    }

    public void setDocuments(ArrayList<DODocument> documents) {
        this.documents = documents;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPromotionPlanStatus() {
        return promotionPlanStatus;
    }

    public void setPromotionPlanStatus(String promotionPlanStatus) {
        this.promotionPlanStatus = promotionPlanStatus;
    }

    public boolean isPromotionPlanCompleteStatus() {
        return promotionPlanCompleteStatus;
    }

    public void setPromotionPlanCompleteStatus(boolean promotionPlanCompleteStatus) {
        this.promotionPlanCompleteStatus = promotionPlanCompleteStatus;
    }

    public String getCommissionAgreementStatus() {
        return commissionAgreementStatus;
    }

    public void setCommissionAgreementStatus(String commissionAgreementStatus) {
        this.commissionAgreementStatus = commissionAgreementStatus;
    }

    public String getCaStatusType() {
        return caStatusType;
    }

    public void setCaStatusType(String caStatusType) {
        this.caStatusType = caStatusType;
    }

    public String getPropertyInspectionStatus() {
        return propertyInspectionStatus;
    }

    public void setPropertyInspectionStatus(String propertyInspectionStatus) {
        this.propertyInspectionStatus = propertyInspectionStatus;
    }

    public String getCommissionAgreementInformedMethod() {
        return commissionAgreementInformedMethod;
    }

    public void setCommissionAgreementInformedMethod(String commissionAgreementInformedMethod) {
        this.commissionAgreementInformedMethod = commissionAgreementInformedMethod;
    }

    public String getPropertyGrade() {
        return propertyGrade;
    }

    public void setPropertyGrade(String propertyGrade) {
        this.propertyGrade = propertyGrade;
    }

    public double getPromotionalTargetBudget() {
        return promotionalTargetBudget;
    }

    public void setPromotionalTargetBudget(double promotionalTargetBudget) {
        this.promotionalTargetBudget = promotionalTargetBudget;
    }

    public long getPromotionDeadline() {
        return promotionDeadline;
    }

    public void setPromotionDeadline(long promotionDeadline) {
        this.promotionDeadline = promotionDeadline;
    }

    public JsonObject getData() {
        return data;
    }

    public void setData(JsonObject data) {
        this.data = data;
    }

    public boolean isLocationVerified() {
        return locationVerified;
    }

    public void setLocationVerified(boolean locationVerified) {
        this.locationVerified = locationVerified;
    }

    public boolean isRecommended() {
        return recommended;
    }

    public void setRecommended(boolean recommended) {
        this.recommended = recommended;
    }

    public boolean isUnaccompaniedViewingPermitted() {
        return unaccompaniedViewingPermitted;
    }

    public void setUnaccompaniedViewingPermitted(boolean unaccompaniedViewingPermitted) {
        this.unaccompaniedViewingPermitted = unaccompaniedViewingPermitted;
    }

    public String getUniqueSellingProposition() {
        return uniqueSellingProposition;
    }

    public void setUniqueSellingProposition(String uniqueSellingProposition) {
        this.uniqueSellingProposition = uniqueSellingProposition;
    }

    public String getTechnicalBrandedFeatures() {
        return technicalBrandedFeatures;
    }

    public void setTechnicalBrandedFeatures(String technicalBrandedFeatures) {
        this.technicalBrandedFeatures = technicalBrandedFeatures;
    }

    public String getAestheticDesignFeatures() {
        return aestheticDesignFeatures;
    }

    public void setAestheticDesignFeatures(String aestheticDesignFeatures) {
        this.aestheticDesignFeatures = aestheticDesignFeatures;
    }

    public String getInspectionArrangements() {
        return inspectionArrangements;
    }

    public void setInspectionArrangements(String inspectionArrangements) {
        this.inspectionArrangements = inspectionArrangements;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public JsonObject getSourceData() {
        return sourceData;
    }

    public void setSourceData(JsonObject sourceData) {
        this.sourceData = sourceData;
    }

    public boolean isCaRequired() {
        return caRequired;
    }

    public void setCaRequired(boolean caRequired) {
        this.caRequired = caRequired;
    }

    public String getCaType() {
        return caType;
    }

    public void setCaType(String caType) {
        this.caType = caType;
    }

    public long getAvailableAt() {
        return availableAt;
    }

    public void setAvailableAt(long availableAt) {
        this.availableAt = availableAt;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getPromotionUser() {
        return promotionUser;
    }

    public String getInspectionUser() {
        return inspectionUser;
    }

    public JsonArray getOwners() {
        return owners;
    }

    public void setOwners(JsonArray owners) {
        this.owners = owners;
    }

    public void setPromotionUser(String promotionUser) {
        this.promotionUser = promotionUser;
    }

    public void setInspectionUser(String inspectionUser) {
        this.inspectionUser = inspectionUser;
    }

}
