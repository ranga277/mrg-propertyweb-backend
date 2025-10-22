/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess.util;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.mrg.propertyweb.dataobject.*;
import com.mrg.propertyweb.util.DataUtil;
import org.neo4j.driver.Value;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Suranga
 */
public class DAODataFillUtil {

    static Gson gson = new Gson();

    public static String getAsString(Value value) {
        return value.isNull() ? null : value.asString();

    }

    public static Integer getAsInt(Value value) {
        return value.isNull() ? 0 : value.asInt();

    }

    public static Long getAsLong(Value value) {
        return value.isNull() ? 0 : value.asLong();
    }

    public static Boolean getAsBoolean(Value value) {
        return value.isNull() ? false : value.asBoolean();

    }

    public static Double getAsDouble(Value value) {
        return value.isNull() ? 0 : value.asDouble();

    }

    public static List<String> getAsListString(Value value) {
        return value.isNull() ? new ArrayList<>() : value.asList(val -> val.asString());
    }

    public static ArrayList<String> getAsArrayList(Value value) {
        if (value.isNull()) {
            return null;
        }
        List<String> list = value.asList(val -> val.asString());
        return new ArrayList<>(list);
    }

    public static com.google.gson.JsonObject getAsJsonObject(Value value) {
        if (value.isNull()) {
            return null;
        }
        return gson.fromJson(value.asString(), com.google.gson.JsonObject.class);
    }

    public static ArrayList<DODistance> getDistanceArrayList(Value value) {
        if (value.isNull()) {
            return null;
        }
        return (ArrayList<DODistance>) gson.fromJson(value.asString(),
                new TypeToken<ArrayList<DODistance>>() {
                }.getType());
    }

    public static ArrayList<DOSelect> getSelectArrayList(Value value) {
        if (value.isNull()) {
            return null;
        }
        return (ArrayList<DOSelect>) gson.fromJson(value.asString(),
                new TypeToken<ArrayList<DOSelect>>() {
                }.getType());
    }

    public static ArrayList<DOTower> getTowerArrayList(Value value) {
        if (value.isNull()) {
            return null;
        }
        return (ArrayList<DOTower>) gson.fromJson(value.asString(),
                new TypeToken<ArrayList<DOTower>>() {
                }.getType());
    }

    public static com.google.gson.JsonArray getAsJsonArray(Value value) {

        if (value.isNull()) {
            return null;
        }
        return gson.fromJson(value.asString(), com.google.gson.JsonArray.class);
    }

    public static DOAccount getAccount(Value vData) {
        DOAccount account = new DOAccount();
        account.setId(getAsString(vData.get("accountId")));
        account.setType(getAsString(vData.get("type")));
        account.setUsername(getAsString(vData.get("username")));
        //String rolesString = getAsString(vData.get("roles"));
        //JsonArray roles = gson.fromJson(rolesString, JsonArray.class);
        //account.setRoles(roles);
        account.setRoles(getAsJsonArray(vData.get("roles")));
        account.setStatus(getAsString(vData.get("status")));
        account.setCreatedAt(getAsLong(vData.get("createdAt")));
        return account;
    }

    public static DODocument getDocument(Value vData) {
        DODocument document = new DODocument();
        document.setDocumentId(getAsString(vData.get("documentId")));
        document.setReferenceId(getAsString(vData.get("referenceId")));
        document.setName(getAsString(vData.get("name")));
        document.setType(getAsString(vData.get("type")));
        document.setMediaType(getAsString(vData.get("mediaType")));
        document.setDescription(getAsString(vData.get("description")));
        document.setReceived(getAsBoolean(vData.get("received")));
        document.setAccepted(getAsBoolean(vData.get("accepted")));
        document.setPredefined(getAsBoolean(vData.get("predefined")));
        document.setRemark(getAsString(vData.get("remark")));
        document.setStatus(getAsString(vData.get("status")));
        document.setSortIndex(getAsInt(vData.get("sortIndex")));
        document.setCreatedAt(getAsLong(vData.get("createdAt")));
        document.setUpdatedAt(getAsLong(vData.get("updatedAt")));
        return document;
    }

    public static DOHouse getHouse(Value vHouse, Value vProperty) {
        DOHouse house = new DOHouse();
        house.setPid(getAsString(vProperty.get("pid")));
        house.setPropertyId(getAsString(vProperty.get("propertyId")));
        house.setReferencePid(getAsString(vProperty.get("referencePid")));
        house.setReferencePropertyId(getAsString(vProperty.get("referencePropertyId")));
        house.setSameAsOwner(getAsBoolean(vProperty.get("sameAsOwner")));
        house.setKeyIsAvailable(getAsBoolean(vProperty.get("keyIsAvailable")));
        house.setPropertyClass(getAsString(vProperty.get("propertyClass")));
        house.setCategories(getAsArrayList(vProperty.get("categories")));
        house.setLocationLatitude(getAsDouble(vProperty.get("locationLatitude")));
        house.setLocationLongitude(getAsDouble(vProperty.get("locationLongitude")));
        house.setLocationCity(getAsString(vProperty.get("locationCity")));
        house.setDsDivision(getAsString(vProperty.get("dsDivision")));
        house.setProvince(getAsString(vProperty.get("province")));
        house.setDistrict(getAsString(vProperty.get("district")));
        house.setSellerId(getAsString(vProperty.get("sellerId")));
        house.setRentAgentId(getAsString(vProperty.get("rentAgentId")));
        house.setSellAgentId(getAsString(vProperty.get("sellAgentId")));
        house.setOwnership(getAsString(vProperty.get("ownership")));
        house.setOwners(getAsJsonArray(vProperty.get("owners")));
        house.setNote(getAsString(vProperty.get("note")));
        house.setPreviewImageUrl(getAsString(vProperty.get("previewImageUrl")));
        house.setObsoleteURL(getAsString(vProperty.get("obsoleteURL")));
        house.setManagementFee(getAsInt(vProperty.get("managementFee")));
        house.setRentOrSell(getAsString(vProperty.get("rentOrSell")));
        house.setExclusive(getAsBoolean(vProperty.get("exclusive")));
        house.setIsLocationCanShare(getAsBoolean(vProperty.get("isLocationCanShare")));
        house.setData(getAsJsonObject(vProperty.get("data")));
        house.setStatus(getAsString(vProperty.get("status")));
        house.setPromotionPlanStatus(getAsString(vProperty.get("promotionPlanStatus")));
        house.setCreatedAt(getAsLong(vProperty.get("createdAt")));
        house.setCreatedBy(getAsString(vProperty.get("createdBy")));
        house.setAvailableAt(getAsLong(vProperty.get("availableAt")));
        house.setUpdatedAt(getAsLong(vProperty.get("updatedAt")));
        house.setCommissionAgreementStatus(getAsString(vProperty.get("commissionAgreementStatus")));
        house.setCaStatusType(getAsString(vProperty.get("caStatusType")));
        house.setPropertyInspectionStatus(getAsString(vProperty.get("propertyInspectionStatus")));
        house.setCommissionAgreementInformedMethod(getAsString(vProperty.get("propertyInspectionInformedMethod")));
        house.setPropertyGrade(getAsString(vProperty.get("propertyGrade")));
        house.setPromotionalTargetBudget(getAsDouble(vProperty.get("promotionalTargetBudget")));
        house.setPromotionDeadline(getAsLong(vProperty.get("promotionDeadline")));
        house.setLocationVerified(getAsBoolean(vProperty.get("locationVerified")));
        house.setRecommended(getAsBoolean(vProperty.get("recommended")));
        house.setUnaccompaniedViewingPermitted(getAsBoolean(vProperty.get("unaccompaniedViewingPermitted")));
        house.setUniqueSellingProposition(getAsString(vProperty.get("uniqueSellingProposition")));
        house.setTechnicalBrandedFeatures(getAsString(vProperty.get("technicalBrandedFeatures")));
        house.setAestheticDesignFeatures(getAsString(vProperty.get("aestheticDesignFeatures")));
        house.setInspectionArrangements(getAsString(vProperty.get("inspectionArrangements")));
        house.setSourceType(getAsString(vProperty.get("sourceType")));
        house.setSourceData(getAsJsonObject(vProperty.get("sourceData")));
        house.setCaRequired(getAsBoolean(vProperty.get("caRequired")));
        house.setCaType(getAsString(vProperty.get("caType")));
        house.setInspectionUser(getAsString(vProperty.get("inspectionUser")));
        house.setPromotionUser(getAsString(vProperty.get("promotionUser")));
        house.setPromotionPlanCompleteStatus(getAsBoolean(vProperty.get("promotionPlanCompleteStatus")));

        house.setName(getAsString(vHouse.get("name")));
        house.setAddressAssessmentNo(getAsString(vHouse.get("addressAssessmentNo")));
        house.setAddressStreetName(getAsString(vHouse.get("addressStreetName")));
        house.setAddressTown(getAsString(vHouse.get("addressTown")));
        house.setDescription(getAsString(vHouse.get("description")));
        house.setLocalAuthorityArea(getAsString(vHouse.get("localAuthorityArea")));
        house.setHouseAreaSqft(getAsDouble(vHouse.get("houseAreaSqft")));
        house.setLandAreaPerch(getAsDouble(vHouse.get("landAreaPerch")));
        house.setHouseDirection(getAsString(vHouse.get("houseDirection")));
        house.setNoOfFloors(getAsInt(vHouse.get("noOfFloors")));
        house.setNoOfBedrooms(getAsInt(vHouse.get("noOfBedrooms")));
        house.setNoOfACs(getAsInt(vHouse.get("noOfACs")));
        house.setNoOfAttachedBathrooms(getAsInt(vHouse.get("noOfAttachedBathrooms")));
        house.setNoOfCommonBathrooms(getAsInt(vHouse.get("noOfCommonBathrooms")));
        house.setNoOfOtherRooms(getAsInt(vHouse.get("noOfOtherRooms")));
        house.setPetsAllowed(getAsBoolean(vHouse.get("petsAllowed")));
        house.setPetsAllowedCondition(getAsString(vHouse.get("petsAllowedCondition")));
        house.setSolar(getAsBoolean(vHouse.get("solar")));
        house.setSolarType(getAsString(vHouse.get("solarType")));
        house.setSolarPowerValue(getAsInt(vHouse.get("solarPowerValue")));
        house.setNoOfCoveredParkings(getAsInt(vHouse.get("noOfCoveredParkings")));
        house.setNoOfUnCoveredParkings(getAsInt(vHouse.get("noOfUnCoveredParkings")));
        house.setCondition(getAsString(vHouse.get("condition")));
        house.setAccessRoad(getAsString(vHouse.get("accessRoad")));
        house.setRoadWidth(getAsDouble(vHouse.get("roadWidth")));
        house.setApplication(getAsArrayList(vHouse.get("application")));
        house.setViews(getAsArrayList(vHouse.get("views")));
        house.setFurniture(getAsString(vHouse.get("furniture")));
        house.setHouseAtLandValue(getAsBoolean(vHouse.get("houseAtLandValue")));
        house.setLandAvailable(getAsBoolean(vHouse.get("landAvailable")));

        house.setLivingAndCommonAreas(getAsJsonArray(vHouse.get("livingAndCommonAreas")));
        house.setBedroomsAndBathrooms(getAsJsonArray(vHouse.get("bedroomsAndBathrooms")));
        house.setKitchenAndDining(getAsJsonArray(vHouse.get("kitchenAndDining")));
        house.setLaundryAndStorage(getAsJsonArray(vHouse.get("laundryAndStorage")));
        house.setStaffAndServiceQuarters(getAsJsonArray(vHouse.get("staffAndServiceQuarters")));
        house.setSecurityAndSafety(getAsJsonArray(vHouse.get("securityAndSafety")));
        house.setUtilityAndTechnology(getAsJsonArray(vHouse.get("utilityAndTechnology")));
        house.setAdditionalFeatures(getAsJsonArray(vHouse.get("additionalFeatures")));
        house.setOutdoorAndInfrastructure(getAsJsonArray(vHouse.get("outdoorAndInfrastructure")));

        house.setHotWater(getAsArrayList(vHouse.get("hotWater")));
        house.setElectricity(getAsString(vHouse.get("electricity")));
        house.setInspectionPersonName(getAsString(vHouse.get("inspectionPersonName")));
        house.setInspectionPersonContact(getAsString(vHouse.get("inspectionPersonContact")));
        house.setInspectionInstruction(getAsString(vHouse.get("inspectionInstruction")));
        house.setYearOfConstruction(getAsLong(vHouse.get("yearOfConstruction")));

        return house;
    }

    public static DOHouseShare getHouseShare(Value vHouse, Value vProperty, Value shareData) {
        DOHouseShare houseShare = new DOHouseShare();
        houseShare.setPid(getAsString(vProperty.get("pid")));
        houseShare.setPropertyId(getAsString(vProperty.get("propertyId")));
        houseShare.setReferencePid(getAsString(vProperty.get("referencePid")));
        houseShare.setReferencePropertyId(getAsString(vProperty.get("referencePropertyId")));
        houseShare.setSameAsOwner(getAsBoolean(vProperty.get("sameAsOwner")));
        houseShare.setKeyIsAvailable(getAsBoolean(vProperty.get("keyIsAvailable")));
        houseShare.setPropertyClass(getAsString(vProperty.get("propertyClass")));
        houseShare.setCategories(getAsArrayList(vProperty.get("categories")));
        houseShare.setLocationLatitude(getAsDouble(vProperty.get("locationLatitude")));
        houseShare.setLocationLongitude(getAsDouble(vProperty.get("locationLongitude")));
        houseShare.setLocationCity(getAsString(vProperty.get("locationCity")));
        houseShare.setDsDivision(getAsString(vProperty.get("dsDivision")));
        houseShare.setProvince(getAsString(vProperty.get("province")));
        houseShare.setDistrict(getAsString(vProperty.get("district")));
        houseShare.setSellerId(getAsString(vProperty.get("sellerId")));
        houseShare.setRentAgentId(getAsString(vProperty.get("rentAgentId")));
        houseShare.setSellAgentId(getAsString(vProperty.get("sellAgentId")));
        houseShare.setOwnership(getAsString(vProperty.get("ownership")));
        houseShare.setOwners(getAsJsonArray(vProperty.get("owners")));
        houseShare.setNote(getAsString(vProperty.get("note")));
        houseShare.setPreviewImageUrl(getAsString(vProperty.get("previewImageUrl")));
        houseShare.setObsoleteURL(getAsString(vProperty.get("obsoleteURL")));
        houseShare.setManagementFee(getAsInt(vProperty.get("managementFee")));
        houseShare.setRentOrSell(getAsString(vProperty.get("rentOrSell")));
        houseShare.setExclusive(getAsBoolean(vProperty.get("exclusive")));
        houseShare.setIsLocationCanShare(getAsBoolean(vProperty.get("isLocationCanShare")));
        houseShare.setStatus(getAsString(vProperty.get("status")));
        houseShare.setPromotionPlanStatus(getAsString(vProperty.get("promotionPlanStatus")));
        houseShare.setData(getAsJsonObject(vProperty.get("data")));
        houseShare.setCreatedAt(getAsLong(vProperty.get("createdAt")));
        houseShare.setAvailableAt(getAsLong(vProperty.get("availableAt")));
        houseShare.setCreatedBy(getAsString(vProperty.get("createdBy")));
        houseShare.setUpdatedAt(getAsLong(vProperty.get("updatedAt")));
        houseShare.setCommissionAgreementStatus(getAsString(vProperty.get("commissionAgreementStatus")));
        houseShare.setCaStatusType(getAsString(vProperty.get("caStatusType")));
        houseShare.setPropertyInspectionStatus(getAsString(vProperty.get("propertyInspectionStatus")));
        houseShare.setCommissionAgreementInformedMethod(getAsString(vProperty.get("propertyInspectionInformedMethod")));
        houseShare.setPropertyGrade(getAsString(vProperty.get("propertyGrade")));
        houseShare.setPromotionalTargetBudget(getAsDouble(vProperty.get("promotionalTargetBudget")));
        houseShare.setPromotionDeadline(getAsLong(vProperty.get("promotionDeadline")));
        houseShare.setLocationVerified(getAsBoolean(vProperty.get("locationVerified")));
        houseShare.setRecommended(getAsBoolean(vProperty.get("recommended")));
        houseShare.setUnaccompaniedViewingPermitted(getAsBoolean(vProperty.get("unaccompaniedViewingPermitted")));
        houseShare.setUniqueSellingProposition(getAsString(vProperty.get("uniqueSellingProposition")));
        houseShare.setTechnicalBrandedFeatures(getAsString(vProperty.get("technicalBrandedFeatures")));
        houseShare.setAestheticDesignFeatures(getAsString(vProperty.get("aestheticDesignFeatures")));
        houseShare.setInspectionArrangements(getAsString(vProperty.get("inspectionArrangements")));
        houseShare.setSourceType(getAsString(vProperty.get("sourceType")));
        houseShare.setSourceData(getAsJsonObject(vProperty.get("sourceData")));
        houseShare.setCaRequired(getAsBoolean(vProperty.get("caRequired")));
        houseShare.setCaType(getAsString(vProperty.get("caType")));
        houseShare.setInspectionUser(getAsString(vProperty.get("inspectionUser")));
        houseShare.setPromotionUser(getAsString(vProperty.get("promotionUser")));

        houseShare.setName(getAsString(vHouse.get("name")));
        houseShare.setAddressAssessmentNo(getAsString(vHouse.get("addressAssessmentNo")));
        houseShare.setAddressStreetName(getAsString(vHouse.get("addressStreetName")));
        houseShare.setAddressTown(getAsString(vHouse.get("addressTown")));
        houseShare.setDescription(getAsString(vHouse.get("description")));
        houseShare.setLocalAuthorityArea(getAsString(vHouse.get("localAuthorityArea")));
        houseShare.setHouseAreaSqft(getAsDouble(vHouse.get("houseAreaSqft")));
        houseShare.setLandAreaPerch(getAsDouble(vHouse.get("landAreaPerch")));
        houseShare.setHouseDirection(getAsString(vHouse.get("houseDirection")));
        houseShare.setNoOfFloors(getAsInt(vHouse.get("noOfFloors")));
        houseShare.setHouseAtLandValue(getAsBoolean(vHouse.get("houseAtLandValue")));
        houseShare.setLandAvailable(getAsBoolean(vHouse.get("landAvailable")));

        houseShare.setNoOfBedrooms(getAsInt(vHouse.get("noOfBedrooms")));
        houseShare.setNoOfACs(getAsInt(vHouse.get("noOfACs")));
        houseShare.setNoOfAttachedBathrooms(getAsInt(vHouse.get("noOfAttachedBathrooms")));
        houseShare.setNoOfCommonBathrooms(getAsInt(vHouse.get("noOfCommonBathrooms")));
        houseShare.setNoOfOtherRooms(getAsInt(vHouse.get("noOfOtherRooms")));
        houseShare.setPetsAllowed(getAsBoolean(vHouse.get("petsAllowed")));
        houseShare.setPetsAllowedCondition(getAsString(vHouse.get("petsAllowedCondition")));
        houseShare.setSolar(getAsBoolean(vHouse.get("solar")));
        houseShare.setSolarType(getAsString(vHouse.get("solarType")));
        houseShare.setSolarPowerValue(getAsInt(vHouse.get("solarPowerValue")));

        houseShare.setNoOfCoveredParkings(getAsInt(vHouse.get("noOfCoveredParkings")));
        houseShare.setNoOfUnCoveredParkings(getAsInt(vHouse.get("noOfUnCoveredParkings")));
        houseShare.setFurniture(getAsString(vHouse.get("furniture")));
        houseShare.setCondition(getAsString(vHouse.get("condition")));
        houseShare.setAccessRoad(getAsString(vHouse.get("accessRoad")));
        houseShare.setRoadWidth(getAsDouble(vHouse.get("roadWidth")));
        houseShare.setApplication(getAsArrayList(vHouse.get("application")));
        houseShare.setViews(getAsArrayList(vHouse.get("views")));
        houseShare.setLivingAndCommonAreas(getAsJsonArray(vHouse.get("livingAndCommonAreas")));
        houseShare.setBedroomsAndBathrooms(getAsJsonArray(vHouse.get("bedroomsAndBathrooms")));
        houseShare.setKitchenAndDining(getAsJsonArray(vHouse.get("kitchenAndDining")));
        houseShare.setLaundryAndStorage(getAsJsonArray(vHouse.get("laundryAndStorage")));
        houseShare.setStaffAndServiceQuarters(getAsJsonArray(vHouse.get("staffAndServiceQuarters")));
        houseShare.setSecurityAndSafety(getAsJsonArray(vHouse.get("securityAndSafety")));
        houseShare.setUtilityAndTechnology(getAsJsonArray(vHouse.get("utilityAndTechnology")));
        houseShare.setAdditionalFeatures(getAsJsonArray(vHouse.get("additionalFeatures")));
        houseShare.setOutdoorAndInfrastructure(getAsJsonArray(vHouse.get("outdoorAndInfrastructure")));
        houseShare.setHotWater(getAsArrayList(vHouse.get("hotWater")));
        houseShare.setElectricity(getAsString(vHouse.get("electricity")));
        houseShare.setInspectionPersonName(getAsString(vHouse.get("inspectionPersonName")));
        houseShare.setInspectionPersonContact(getAsString(vHouse.get("inspectionPersonContact")));
        houseShare.setInspectionInstruction(getAsString(vHouse.get("inspectionInstruction")));
        houseShare.setYearOfConstruction(getAsLong(vHouse.get("yearOfConstruction")));
        if (!shareData.isNull()) {
            houseShare.setShare(true);
            houseShare.setShareInterestStatus(getAsString(shareData.get("state")));
        }

        return houseShare;
    }

    public static DOHouseFloor getHouseFloor(Value vData) {
        DOHouseFloor houseFloor = new DOHouseFloor();
        houseFloor.setName(getAsString(vData.get("name")));
        houseFloor.setGround(getAsString(vData.get("ground")));
        houseFloor.setNoOfBedRooms(getAsInt(vData.get("noOfBedRooms")));
        houseFloor.setNoOfAttachedBathrooms(getAsInt(vData.get("noOfAttachedBathrooms")));
        houseFloor.setNoOfCommonBathrooms(getAsInt(vData.get("noOfCommonBathrooms")));
        houseFloor.setNoOfACs(getAsInt(vData.get("noOfACs")));
        houseFloor.setOthers(getAsString(vData.get("others")));
        return houseFloor;
    }

    public static DOApartmentUnit getApartmentUnit(Value vApartmentUnit, Value vProperty) {
        DOApartmentUnit apartmentUnit = new DOApartmentUnit();

        apartmentUnit.setPid(getAsString(vProperty.get("pid")));
        apartmentUnit.setPropertyId(getAsString(vProperty.get("propertyId")));
        apartmentUnit.setReferencePid(getAsString(vProperty.get("referencePid")));
        apartmentUnit.setReferencePropertyId(getAsString(vProperty.get("referencePropertyId")));
        apartmentUnit.setSameAsOwner(getAsBoolean(vProperty.get("sameAsOwner")));
        apartmentUnit.setKeyIsAvailable(getAsBoolean(vProperty.get("keyIsAvailable")));
        apartmentUnit.setPropertyClass(getAsString(vProperty.get("propertyClass")));
        apartmentUnit.setCategories(getAsArrayList(vProperty.get("categories")));
        apartmentUnit.setLocationLatitude(getAsDouble(vProperty.get("locationLatitude")));
        apartmentUnit.setLocationLongitude(getAsDouble(vProperty.get("locationLongitude")));
        apartmentUnit.setLocationCity(getAsString(vProperty.get("locationCity")));
        apartmentUnit.setDsDivision(getAsString(vProperty.get("dsDivision")));
        apartmentUnit.setProvince(getAsString(vProperty.get("province")));
        apartmentUnit.setDistrict(getAsString(vProperty.get("district")));
        apartmentUnit.setSellerId(getAsString(vProperty.get("sellerId")));
        apartmentUnit.setRentAgentId(getAsString(vProperty.get("rentAgentId")));
        apartmentUnit.setSellAgentId(getAsString(vProperty.get("sellAgentId")));
        apartmentUnit.setOwnership(getAsString(vProperty.get("ownership")));
        apartmentUnit.setOwners(getAsJsonArray(vProperty.get("owners")));
        apartmentUnit.setNote(getAsString(vProperty.get("note")));
        apartmentUnit.setPreviewImageUrl(getAsString(vProperty.get("previewImageUrl")));
        apartmentUnit.setObsoleteURL(getAsString(vProperty.get("obsoleteURL")));
        apartmentUnit.setManagementFee(getAsInt(vProperty.get("managementFee")));
        apartmentUnit.setRentOrSell(getAsString(vProperty.get("rentOrSell")));
        apartmentUnit.setExclusive(getAsBoolean(vProperty.get("exclusive")));
        apartmentUnit.setIsLocationCanShare(getAsBoolean(vProperty.get("isLocationCanShare")));
        apartmentUnit.setStatus(getAsString(vProperty.get("status")));
        apartmentUnit.setPromotionPlanStatus(getAsString(vProperty.get("promotionPlanStatus")));
        apartmentUnit.setData(getAsJsonObject(vProperty.get("data")));
        apartmentUnit.setCreatedAt(getAsLong(vProperty.get("createdAt")));
        apartmentUnit.setAvailableAt(getAsLong(vProperty.get("availableAt")));
        apartmentUnit.setCreatedBy(getAsString(vProperty.get("createdBy")));
        apartmentUnit.setUpdatedAt(getAsLong(vProperty.get("updatedAt")));
        apartmentUnit.setCommissionAgreementStatus(getAsString(vProperty.get("commissionAgreementStatus")));
        apartmentUnit.setCaStatusType(getAsString(vProperty.get("caStatusType")));
        apartmentUnit.setPropertyInspectionStatus(getAsString(vProperty.get("propertyInspectionStatus")));
        apartmentUnit.setCommissionAgreementInformedMethod(getAsString(vProperty.get("propertyInspectionInformedMethod")));
        apartmentUnit.setPropertyGrade(getAsString(vProperty.get("propertyGrade")));
        apartmentUnit.setPromotionalTargetBudget(getAsDouble(vProperty.get("promotionalTargetBudget")));
        apartmentUnit.setPromotionDeadline(getAsLong(vProperty.get("promotionDeadline")));
        apartmentUnit.setLocationVerified(getAsBoolean(vProperty.get("locationVerified")));
        apartmentUnit.setRecommended(getAsBoolean(vProperty.get("recommended")));
        apartmentUnit.setUnaccompaniedViewingPermitted(getAsBoolean(vProperty.get("unaccompaniedViewingPermitted")));
        apartmentUnit.setUniqueSellingProposition(getAsString(vProperty.get("uniqueSellingProposition")));
        apartmentUnit.setTechnicalBrandedFeatures(getAsString(vProperty.get("technicalBrandedFeatures")));
        apartmentUnit.setAestheticDesignFeatures(getAsString(vProperty.get("aestheticDesignFeatures")));
        apartmentUnit.setInspectionArrangements(getAsString(vProperty.get("inspectionArrangements")));
        apartmentUnit.setSourceType(getAsString(vProperty.get("sourceType")));
        apartmentUnit.setSourceData(getAsJsonObject(vProperty.get("sourceData")));
        apartmentUnit.setCaRequired(getAsBoolean(vProperty.get("caRequired")));
        apartmentUnit.setCaType(getAsString(vProperty.get("caType")));
        apartmentUnit.setInspectionUser(getAsString(vProperty.get("inspectionUser")));
        apartmentUnit.setPromotionUser(getAsString(vProperty.get("promotionUser")));
        apartmentUnit.setPromotionPlanCompleteStatus(getAsBoolean(vProperty.get("promotionPlanCompleteStatus")));

        apartmentUnit.setProjectId(getAsString(vApartmentUnit.get("projectId")));
        apartmentUnit.setAddressTown(getAsString(vApartmentUnit.get("addressTown")));
        apartmentUnit.setDescription(getAsString(vApartmentUnit.get("description")));
        apartmentUnit.setLocalAuthorityArea(getAsString(vApartmentUnit.get("localAuthorityArea")));
        apartmentUnit.setUnitNo(getAsString(vApartmentUnit.get("unitNo")));
        apartmentUnit.setNoOfUnitsOnFloor(getAsInt(vApartmentUnit.get("noOfUnitsOnFloor")));
        apartmentUnit.setTowerNoOrName(getAsString(vApartmentUnit.get("towerNoOrName")));
        apartmentUnit.setFloorNo(getAsString(vApartmentUnit.get("floorNo")));
        apartmentUnit.setNoOfRooms(getAsInt(vApartmentUnit.get("noOfRooms")));
        apartmentUnit.setNoOfACs(getAsInt(vApartmentUnit.get("noOfACs")));
        apartmentUnit.setNoOfAttachedBathrooms(getAsInt(vApartmentUnit.get("noOfAttachedBathrooms")));
        apartmentUnit.setNoOfCommonBathrooms(getAsInt(vApartmentUnit.get("noOfCommonBathrooms")));
        apartmentUnit.setUnitAreaSqft(getAsInt(vApartmentUnit.get("unitAreaSqft")));
        apartmentUnit.setNoOfBalconies(getAsInt(vApartmentUnit.get("noOfBalconies")));
        apartmentUnit.setFurniture(getAsString(vApartmentUnit.get("furniture")));
        apartmentUnit.setNoOfParkings(getAsInt(vApartmentUnit.get("noOfParkings")));
        apartmentUnit.setUnitDirection(getAsString(vApartmentUnit.get("unitDirection")));
        apartmentUnit.setCondition(getAsString(vApartmentUnit.get("condition")));
        List<String> views = vApartmentUnit.get("views").asList(val -> val.asString());
        apartmentUnit.setViews(new ArrayList<>(views));
        apartmentUnit.setMaidRoom(getAsBoolean(vApartmentUnit.get("maidRoom")));
        apartmentUnit.setMaidToiletAndBathroom(getAsBoolean(vApartmentUnit.get("maidToiletAndBathroom")));
        apartmentUnit.setInspectionPersonName(getAsString(vApartmentUnit.get("inspectionPersonName")));
        apartmentUnit.setInspectionPersonContact(getAsString(vApartmentUnit.get("inspectionPersonContact")));
        apartmentUnit.setInspectionInstruction(getAsString(vApartmentUnit.get("inspectionInstruction")));
        apartmentUnit.setOccupation(getAsString(vApartmentUnit.get("occupation")));
        apartmentUnit.setYearOfConstruction(getAsLong(vApartmentUnit.get("yearOfConstruction")));

        return apartmentUnit;
    }

    public static DOApartmentUnitShare getApartmentUnitShare(Value vApartmentUnit, Value vProperty, Value shareData) {
        DOApartmentUnitShare apartmentUnit = new DOApartmentUnitShare();

        apartmentUnit.setPid(getAsString(vProperty.get("pid")));
        apartmentUnit.setPropertyId(getAsString(vProperty.get("propertyId")));
        apartmentUnit.setReferencePid(getAsString(vProperty.get("referencePid")));
        apartmentUnit.setReferencePropertyId(getAsString(vProperty.get("referencePropertyId")));
        apartmentUnit.setSameAsOwner(getAsBoolean(vProperty.get("sameAsOwner")));
        apartmentUnit.setKeyIsAvailable(getAsBoolean(vProperty.get("keyIsAvailable")));
        apartmentUnit.setPropertyClass(getAsString(vProperty.get("propertyClass")));
        apartmentUnit.setCategories(getAsArrayList(vProperty.get("categories")));
        apartmentUnit.setLocationLatitude(getAsDouble(vProperty.get("locationLatitude")));
        apartmentUnit.setLocationLongitude(getAsDouble(vProperty.get("locationLongitude")));
        apartmentUnit.setLocationCity(getAsString(vProperty.get("locationCity")));
        apartmentUnit.setSellerId(getAsString(vProperty.get("sellerId")));
        apartmentUnit.setRentAgentId(getAsString(vProperty.get("rentAgentId")));
        apartmentUnit.setSellAgentId(getAsString(vProperty.get("sellAgentId")));
        apartmentUnit.setOwnership(getAsString(vProperty.get("ownership")));
        apartmentUnit.setOwners(getAsJsonArray(vProperty.get("owners")));
        apartmentUnit.setNote(getAsString(vProperty.get("note")));
        apartmentUnit.setPreviewImageUrl(getAsString(vProperty.get("previewImageUrl")));
        apartmentUnit.setObsoleteURL(getAsString(vProperty.get("obsoleteURL")));
        apartmentUnit.setManagementFee(getAsInt(vProperty.get("managementFee")));
        apartmentUnit.setRentOrSell(getAsString(vProperty.get("rentOrSell")));
        apartmentUnit.setExclusive(getAsBoolean(vProperty.get("exclusive")));
        apartmentUnit.setIsLocationCanShare(getAsBoolean(vProperty.get("isLocationCanShare")));
        apartmentUnit.setStatus(getAsString(vProperty.get("status")));
        apartmentUnit.setPromotionPlanStatus(getAsString(vProperty.get("promotionPlanStatus")));
        apartmentUnit.setData(getAsJsonObject(vProperty.get("data")));
        apartmentUnit.setCreatedAt(getAsLong(vProperty.get("createdAt")));
        apartmentUnit.setAvailableAt(getAsLong(vProperty.get("availableAt")));
        apartmentUnit.setCreatedBy(getAsString(vProperty.get("createdBy")));
        apartmentUnit.setUpdatedAt(getAsLong(vProperty.get("updatedAt")));
        apartmentUnit.setCommissionAgreementStatus(getAsString(vProperty.get("commissionAgreementStatus")));
        apartmentUnit.setCaStatusType(getAsString(vProperty.get("caStatusType")));
        apartmentUnit.setPropertyInspectionStatus(getAsString(vProperty.get("propertyInspectionStatus")));
        apartmentUnit.setCommissionAgreementInformedMethod(getAsString(vProperty.get("propertyInspectionInformedMethod")));
        apartmentUnit.setPropertyGrade(getAsString(vProperty.get("propertyGrade")));
        apartmentUnit.setPromotionalTargetBudget(getAsDouble(vProperty.get("promotionalTargetBudget")));
        apartmentUnit.setPromotionDeadline(getAsLong(vProperty.get("promotionDeadline")));
        apartmentUnit.setLocationVerified(getAsBoolean(vProperty.get("locationVerified")));
        apartmentUnit.setRecommended(getAsBoolean(vProperty.get("recommended")));
        apartmentUnit.setUnaccompaniedViewingPermitted(getAsBoolean(vProperty.get("unaccompaniedViewingPermitted")));
        apartmentUnit.setUniqueSellingProposition(getAsString(vProperty.get("uniqueSellingProposition")));
        apartmentUnit.setTechnicalBrandedFeatures(getAsString(vProperty.get("technicalBrandedFeatures")));
        apartmentUnit.setAestheticDesignFeatures(getAsString(vProperty.get("aestheticDesignFeatures")));
        apartmentUnit.setInspectionArrangements(getAsString(vProperty.get("inspectionArrangements")));
        apartmentUnit.setSourceType(getAsString(vProperty.get("sourceType")));
        apartmentUnit.setSourceData(getAsJsonObject(vProperty.get("sourceData")));
        apartmentUnit.setCaRequired(getAsBoolean(vProperty.get("caRequired")));
        apartmentUnit.setCaType(getAsString(vProperty.get("caType")));
        apartmentUnit.setInspectionUser(getAsString(vProperty.get("inspectionUser")));
        apartmentUnit.setPromotionUser(getAsString(vProperty.get("promotionUser")));

        apartmentUnit.setProjectId(getAsString(vApartmentUnit.get("projectId")));
        apartmentUnit.setAddressTown(getAsString(vApartmentUnit.get("addressTown")));
        apartmentUnit.setDescription(getAsString(vApartmentUnit.get("description")));
        apartmentUnit.setLocalAuthorityArea(getAsString(vApartmentUnit.get("localAuthorityArea")));
        apartmentUnit.setUnitNo(getAsString(vApartmentUnit.get("unitNo")));
        apartmentUnit.setNoOfUnitsOnFloor(getAsInt(vApartmentUnit.get("noOfUnitsOnFloor")));
        apartmentUnit.setTowerNoOrName(getAsString(vApartmentUnit.get("towerNoOrName")));
        apartmentUnit.setFloorNo(getAsString(vApartmentUnit.get("floorNo")));
        apartmentUnit.setNoOfRooms(getAsInt(vApartmentUnit.get("noOfRooms")));
        apartmentUnit.setNoOfACs(getAsInt(vApartmentUnit.get("noOfACs")));
        apartmentUnit.setNoOfAttachedBathrooms(getAsInt(vApartmentUnit.get("noOfAttachedBathrooms")));
        apartmentUnit.setNoOfCommonBathrooms(getAsInt(vApartmentUnit.get("noOfCommonBathrooms")));
        apartmentUnit.setUnitAreaSqft(getAsInt(vApartmentUnit.get("unitAreaSqft")));
        apartmentUnit.setNoOfBalconies(getAsInt(vApartmentUnit.get("noOfBalconies")));
        apartmentUnit.setFurniture(getAsString(vApartmentUnit.get("furniture")));
        apartmentUnit.setNoOfParkings(getAsInt(vApartmentUnit.get("noOfParkings")));
        apartmentUnit.setUnitDirection(getAsString(vApartmentUnit.get("unitDirection")));
        apartmentUnit.setCondition(getAsString(vApartmentUnit.get("condition")));
        List<String> views = vApartmentUnit.get("views").asList(val -> val.asString());
        apartmentUnit.setViews(new ArrayList<>(views));
        apartmentUnit.setMaidRoom(getAsBoolean(vApartmentUnit.get("maidRoom")));
        apartmentUnit.setMaidToiletAndBathroom(getAsBoolean(vApartmentUnit.get("maidToiletAndBathroom")));
        apartmentUnit.setInspectionPersonName(getAsString(vApartmentUnit.get("inspectionPersonName")));
        apartmentUnit.setInspectionPersonContact(getAsString(vApartmentUnit.get("inspectionPersonContact")));
        apartmentUnit.setInspectionInstruction(getAsString(vApartmentUnit.get("inspectionInstruction")));
        apartmentUnit.setOccupation(getAsString(vApartmentUnit.get("occupation")));
        apartmentUnit.setYearOfConstruction(getAsLong(vApartmentUnit.get("yearOfConstruction")));
        if (!shareData.isNull()) {
            apartmentUnit.setShare(true);
            apartmentUnit.setShareInterestStatus(getAsString(shareData.get("state")));
        }
        return apartmentUnit;
    }

    public static DOBuyer getBuyer(Value vData) {
        DOBuyer buyer = new DOBuyer();
        buyer.setBuyerId(getAsString(vData.get("buyerId")));
        buyer.setSalutation(getAsString(vData.get("salutation")));
        buyer.setFullName(getAsString(vData.get("fullName")));
        buyer.setMobileNumber(getAsString(vData.get("mobileNumber")));
        buyer.setSameAsMobile(getAsBoolean(vData.get("sameAsMobile")));
        buyer.setWhatsAppNumber(getAsString(vData.get("whatsAppNumber")));
        buyer.setEmails(getAsJsonArray(vData.get("emails")));
        buyer.setOtherContactNumbers(getAsJsonArray(vData.get("otherContactNumbers")));
        buyer.setOverseasNumber(getAsJsonObject(vData.get("overseasNumber")));
        buyer.setAddress(getAsString(vData.get("address")));
        buyer.setCity(getAsString(vData.get("city")));
        buyer.setCountry(getAsString(vData.get("country")));
        buyer.setIdNumber(getAsString(vData.get("idNumber")));
        buyer.setIsIdNumberAvailable(getAsBoolean(vData.get("isIdNumberAvailable")));
        buyer.setIdType(getAsString(vData.get("idType")));
        buyer.setStatus(getAsString(vData.get("status")));
        buyer.setCreatedAt(getAsLong(vData.get("createdAt")));
        buyer.setUpdatedAt(getAsLong(vData.get("updatedAt")));
        return buyer;
    }

    public static DOBuyerListItem getBuyerListItem(Value vData) {
        DOBuyerListItem buyer = new DOBuyerListItem();
        buyer.setBuyerId(getAsString(vData.get("buyerId")));
        buyer.setSalutation(getAsString(vData.get("salutation")));
        buyer.setFullName(getAsString(vData.get("fullName")));
        buyer.setMobileNumber(getAsString(vData.get("mobileNumber")));
        buyer.setSameAsMobile(getAsBoolean(vData.get("sameAsMobile")));
        buyer.setWhatsAppNumber(getAsString(vData.get("whatsAppNumber")));
        buyer.setEmails(getAsJsonArray(vData.get("emails")));
        buyer.setOtherContactNumbers(getAsJsonArray(vData.get("otherContactNumbers")));
        buyer.setOverseasNumber(getAsJsonObject(vData.get("overseasNumber")));
        buyer.setAddress(getAsString(vData.get("address")));
        buyer.setCity(getAsString(vData.get("city")));
        buyer.setCountry(getAsString(vData.get("country")));
        buyer.setIdNumber(getAsString(vData.get("idNumber")));
        buyer.setIsIdNumberAvailable(getAsBoolean(vData.get("isIdNumberAvailable")));
        buyer.setIdType(getAsString(vData.get("idType")));
        buyer.setStatus(getAsString(vData.get("status")));
        buyer.setCreatedAt(getAsLong(vData.get("createdAt")));
        buyer.setUpdatedAt(getAsLong(vData.get("updatedAt")));
        return buyer;
    }

    public static DOSeller getSeller(Value vData) {
        DOSeller seller = new DOSeller();
        seller.setSellerId(getAsString(vData.get("sellerId")));
        seller.setType(getAsString(vData.get("type")));
        seller.setSalutation(getAsString(vData.get("salutation")));
        seller.setAuthorizedPerson(getAsString(vData.get("authorizedPerson")));
        seller.setFullName(getAsString(vData.get("fullName")));
        seller.setSameAsMobile(getAsBoolean(vData.get("sameAsMobile")));
        seller.setEmails(getAsJsonArray(vData.get("emails")));
        seller.setPrimaryContactNumber(getAsString(vData.get("primaryContactNumber")));
        seller.setOtherContactNumbers(getAsJsonArray(vData.get("otherContactNumbers")));
        seller.setWhatsAppNumber(getAsString(vData.get("whatsAppNumber")));
        seller.setAddress(getAsString(vData.get("address")));
        seller.setCity(getAsString(vData.get("city")));
        seller.setCountry(getAsString(vData.get("country")));
        seller.setIsIdNumberAvailable(getAsBoolean(vData.get("isIdNumberAvailable")));
        seller.setIdNumber(getAsString(vData.get("idNumber")));
        seller.setIdType(getAsString(vData.get("idType")));
        seller.setOverseasNumber(getAsJsonObject(vData.get("overseasNumber")));
        seller.setSourceType(getAsString(vData.get("sourceType")));
        seller.setSourceData(getAsJsonObject(vData.get("sourceData")));
        seller.setDateOfAdvertisement(getAsLong(vData.get("dateOfAdvertisement")));
        seller.setDirectContact(getAsBoolean(vData.get("directContact")));
        seller.setBroker(getAsBoolean(vData.get("broker")));
        seller.setNote(getAsString(vData.get("note")));
        seller.setRemark(getAsString(vData.get("remark")));
        seller.setStatus(getAsString(vData.get("status")));
        seller.setCreatedAt(getAsLong(vData.get("createdAt")));
        seller.setUpdatedAt(getAsLong(vData.get("updatedAt")));
        return seller;
    }

    public static DOSellerListItem getSellerListItem(Value vData) {
        DOSellerListItem seller = new DOSellerListItem();
        seller.setSellerId(getAsString(vData.get("sellerId")));
        seller.setType(getAsString(vData.get("type")));
        seller.setSalutation(getAsString(vData.get("salutation")));
        seller.setAuthorizedPerson(getAsString(vData.get("authorizedPerson")));
        seller.setFullName(getAsString(vData.get("fullName")));
        seller.setSameAsMobile(getAsBoolean(vData.get("sameAsMobile")));
        seller.setEmails(getAsJsonArray(vData.get("emails")));
        seller.setPrimaryContactNumber(getAsString(vData.get("primaryContactNumber")));
        seller.setOtherContactNumbers(getAsJsonArray(vData.get("otherContactNumbers")));
        seller.setWhatsAppNumber(getAsString(vData.get("whatsAppNumber")));
        seller.setAddress(getAsString(vData.get("address")));
        seller.setCity(getAsString(vData.get("city")));
        seller.setCountry(getAsString(vData.get("country")));
        seller.setIsIdNumberAvailable(getAsBoolean(vData.get("isIdNumberAvailable")));
        seller.setIdNumber(getAsString(vData.get("idNumber")));
        seller.setIdType(getAsString(vData.get("idType")));
        seller.setOverseasNumber(getAsJsonObject(vData.get("overseasNumber")));
        seller.setSourceType(getAsString(vData.get("sourceType")));
        seller.setSourceData(getAsJsonObject(vData.get("sourceData")));
        seller.setDateOfAdvertisement(getAsLong(vData.get("dateOfAdvertisement")));
        seller.setDirectContact(getAsBoolean(vData.get("directContact")));
        seller.setBroker(getAsBoolean(vData.get("broker")));
        seller.setNote(getAsString(vData.get("note")));
        seller.setRemark(getAsString(vData.get("remark")));
        seller.setStatus(getAsString(vData.get("status")));
        seller.setCreatedAt(getAsLong(vData.get("createdAt")));
        seller.setUpdatedAt(getAsLong(vData.get("updatedAt")));
        return seller;
    }

    public static DOAgent getAgent(Value vData) {
        DOAgent agent = new DOAgent();
        agent.setAgentId(getAsString(vData.get("agentId")));
        agent.setSalutation(getAsString(vData.get("salutation")));
        agent.setFullName(getAsString(vData.get("fullName")));
        agent.setMobileNumber(getAsString(vData.get("mobileNumber")));
        agent.setSameAsMobile(getAsBoolean(vData.get("sameAsMobile")));
        agent.setWhatsAppNumber(getAsString(vData.get("whatsAppNumber")));
        agent.setOtherContactNumbers(getAsJsonArray(vData.get("otherContactNumbers")));
        agent.setEmails(getAsJsonArray(vData.get("emails")));
        agent.setAddress(getAsString(vData.get("address")));
        agent.setWholeCountry(getAsBoolean(vData.get("wholeCountry")));
        agent.setIdType(getAsString(vData.get("idType")));
        agent.setIdNumber(getAsString(vData.get("idNumber")));
        agent.setPriceRangeMin(getAsDouble(vData.get("priceRangeMin")));
        agent.setPriceRangeMax(getAsDouble(vData.get("priceRangeMax")));
        agent.setSameAsMobile(getAsBoolean(vData.get("sameAsMobile")));
        agent.setPropertyClass(getAsString(vData.get("propertyClass")));
        agent.setCategories(getAsArrayList(vData.get("categories")));
        agent.setTransactionType(getAsString(vData.get("transactionType")));
        agent.setStatus(getAsString(vData.get("status")));
        agent.setStaff(getAsBoolean(vData.get("staff")));
        agent.setFieldOfficer(getAsBoolean(vData.get("fieldOfficer")));
        agent.setCreatedAt(getAsLong(vData.get("createdAt")));
        agent.setUpdatedAt(getAsLong(vData.get("updatedAt")));
        agent.setAllocateAreas(getAsJsonArray(vData.get("allocateAreas")));
        return agent;
    }

    public static DOAgentListItem getAgentListItem(Value vData) {
        DOAgentListItem agent = new DOAgentListItem();
        agent.setAgentId(getAsString(vData.get("agentId")));
        agent.setSalutation(getAsString(vData.get("salutation")));
        agent.setFullName(getAsString(vData.get("fullName")));
        agent.setMobileNumber(getAsString(vData.get("mobileNumber")));
        agent.setSameAsMobile(getAsBoolean(vData.get("sameAsMobile")));
        agent.setWhatsAppNumber(getAsString(vData.get("whatsAppNumber")));
        agent.setOtherContactNumbers(getAsJsonArray(vData.get("otherContactNumbers")));
        agent.setEmails(getAsJsonArray(vData.get("emails")));
        agent.setAddress(getAsString(vData.get("address")));
        agent.setWholeCountry(getAsBoolean(vData.get("wholeCountry")));
        agent.setIdType(getAsString(vData.get("idType")));
        agent.setIdNumber(getAsString(vData.get("idNumber")));
        agent.setPriceRangeMin(getAsDouble(vData.get("priceRangeMin")));
        agent.setPriceRangeMax(getAsDouble(vData.get("priceRangeMax")));
        agent.setSameAsMobile(getAsBoolean(vData.get("sameAsMobile")));
        agent.setPropertyClass(getAsString(vData.get("propertyClass")));
        agent.setCategories(getAsArrayList(vData.get("categories")));
        agent.setTransactionType(getAsString(vData.get("transactionType")));
        agent.setStatus(getAsString(vData.get("status")));
        agent.setStaff(getAsBoolean(vData.get("staff")));
        agent.setFieldOfficer(getAsBoolean(vData.get("fieldOfficer")));
        agent.setCreatedAt(getAsLong(vData.get("createdAt")));
        agent.setUpdatedAt(getAsLong(vData.get("updatedAt")));
        return agent;
    }

    public static DOStaff getStaff(Value vData, boolean isList) {
        DOStaff staff = new DOStaff();
        staff.setStaffId(getAsString(vData.get("staffId")));
        staff.setSalutation(getAsString(vData.get("salutation")));
        staff.setFullName(getAsString(vData.get("fullName")));
        staff.setMobileNumber(getAsString(vData.get("mobileNumber")));
        staff.setSameAsMobile(getAsBoolean(vData.get("sameAsMobile")));
        staff.setWhatsAppNumber(getAsString(vData.get("whatsAppNumber")));
        staff.setOtherContactNumbers(getAsJsonArray(vData.get("otherContactNumbers")));
        staff.setEmails(getAsJsonArray(vData.get("emails")));
        staff.setAddress(getAsString(vData.get("address")));
        staff.setWholeCountry(getAsBoolean(vData.get("wholeCountry")));
        staff.setIdType(getAsString(vData.get("idType")));
        staff.setType(getAsString(vData.get("type")));
        staff.setIdNumber(getAsString(vData.get("idNumber")));
        staff.setPriceRangeMin(getAsDouble(vData.get("priceRangeMin")));
        staff.setPriceRangeMax(getAsDouble(vData.get("priceRangeMax")));
        staff.setSameAsMobile(getAsBoolean(vData.get("sameAsMobile")));
        staff.setPropertyClass(getAsString(vData.get("propertyClass")));
        staff.setCategories(getAsArrayList(vData.get("categories")));
        staff.setTransactionType(getAsString(vData.get("transactionType")));
        staff.setStatus(getAsString(vData.get("status")));
        staff.setFieldOfficer(getAsBoolean(vData.get("fieldOfficer")));
        if (!isList) {
            staff.setAllocateAreas(getAsJsonArray(vData.get("allocateAreas")));
        }
        staff.setCreatedAt(getAsLong(vData.get("createdAt")));
        staff.setUpdatedAt(getAsLong(vData.get("updatedAt")));
        return staff;
    }

    public static DOAllocateArea getAllocateArea(Value vData) {
        DOAllocateArea allocateArea = new DOAllocateArea();
        allocateArea.setId(getAsString(vData.get("allocateAreaId")));
        allocateArea.setDistrict(getAsString(vData.get("district")));
        allocateArea.setCity(getAsString(vData.get("city")));
        allocateArea.setArea(getAsString(vData.get("area")));
        return allocateArea;
    }

    public static DOCommunicationTrail getCommunicationTrail(Value vData) {
        DOCommunicationTrail communicationTrail = new DOCommunicationTrail();
        communicationTrail.setCommunicationTrailId(getAsString(vData.get("communicationTrailId")));
        communicationTrail.setPropertyId(getAsString(vData.get("propertyId")));
        communicationTrail.setOwnerId(getAsString(vData.get("ownerId")));
        communicationTrail.setOwnerName(getAsString(vData.get("ownerName")));
        communicationTrail.setType(getAsString(vData.get("type")));
        communicationTrail.setAction(getAsString(vData.get("action")));
        communicationTrail.setActionAt(getAsLong(vData.get("actionAt")));
        communicationTrail.setComment(getAsString(vData.get("comment")));
        communicationTrail.setReferenceId(getAsString(vData.get("referenceId")));
        communicationTrail.setCreatedAt(getAsLong(vData.get("createdAt")));
        communicationTrail.setUpdatedAt(getAsLong(vData.get("updatedAt")));
        return communicationTrail;
    }

    public static DOProject getProject(Value vData) {
        DOProject project = new DOProject();
        project.setProjectId(getAsString(vData.get("projectId")));
        project.setType(getAsString(vData.get("type")));
        project.setCompany(getAsString(vData.get("company")));
        project.setAddress(getAsString(vData.get("address")));
        project.setAddressTown(getAsString(vData.get("addressTown")));
        project.setName(getAsString(vData.get("name")));
        project.setLocationLatitude(getAsDouble(vData.get("locationLatitude")));
        project.setLocationLongitude(getAsDouble(vData.get("locationLongitude")));
        project.setLocationCity(getAsString(vData.get("locationCity")));
        project.setDsDivision(getAsString(vData.get("dsDivision")));
        project.setProvince(getAsString(vData.get("province")));
        project.setDistrict(getAsString(vData.get("district")));
        project.setStatus(getAsString(vData.get("status")));
        project.setCreatedAt(getAsLong(vData.get("createdAt")));
        project.setUpdatedAt(getAsLong(vData.get("updatedAt")));
        return project;
    }

    public static DOApartmentProject getApartmentProject(Value vData) {
        DOApartmentProject project = new DOApartmentProject();
        project.setProjectId(getAsString(vData.get("projectId")));
        project.setType(getAsString(vData.get("type")));
        project.setCompany(getAsString(vData.get("company")));
        project.setAddress(getAsString(vData.get("address")));
        project.setAddressTown(getAsString(vData.get("addressTown")));
        project.setLocalAuthorityArea(getAsString(vData.get("localAuthorityArea")));
        project.setName(getAsString(vData.get("name")));
        project.setLocationLatitude(getAsDouble(vData.get("locationLatitude")));
        project.setLocationLongitude(getAsDouble(vData.get("locationLongitude")));
        project.setLocationCity(getAsString(vData.get("locationCity")));
        project.setDsDivision(getAsString(vData.get("dsDivision")));
        project.setProvince(getAsString(vData.get("province")));
        project.setDistrict(getAsString(vData.get("district")));
        project.setStatus(getAsString(vData.get("status")));
        project.setCreatedAt(getAsLong(vData.get("createdAt")));
        project.setUpdatedAt(getAsLong(vData.get("updatedAt")));
        project.setContractor(getAsString(vData.get("contractor")));
        project.setAdditionalNotes(getAsString(vData.get("additionalNotes")));
        project.setGarbageCollection(getAsString(vData.get("garbageCollection")));
        project.setPetFriendly(getAsString(vData.get("petFriendly")));
        project.setStandByGenerator(getAsString(vData.get("standByGenerator")));
        project.setWaterSump(getAsBoolean(vData.get("waterSump")));
        project.setPressurePump(getAsBoolean(vData.get("pressurePump")));
        project.setLandmarks(getDistanceArrayList(vData.get("landmarks")));
        project.setTowns(getDistanceArrayList(vData.get("towns")));
        project.setBusStops(getDistanceArrayList(vData.get("busStops")));
        project.setRailwayStations(getDistanceArrayList(vData.get("railwayStations")));
        project.setMetroStations(getDistanceArrayList(vData.get("metroStations")));
        project.setTowers(getTowerArrayList(vData.get("towers")));
        project.setParking(getSelectArrayList(vData.get("parking")));
        project.setCommonFacilities(getSelectArrayList(vData.get("commonFacilities")));
        project.setAdditionalFeatures(getSelectArrayList(vData.get("additionalFeatures")));

        return project;
    }

    public static DOApartmentProjectListItem getApartmentProjectListItem(Value vData) {
        DOApartmentProjectListItem project = new DOApartmentProjectListItem();
        project.setProjectId(getAsString(vData.get("projectId")));
        project.setType(getAsString(vData.get("type")));
        project.setCompany(getAsString(vData.get("company")));
        project.setAddress(getAsString(vData.get("address")));
        project.setLocalAuthorityArea(getAsString(vData.get("localAuthorityArea")));
        project.setAddressTown(getAsString(vData.get("addressTown")));
        project.setName(getAsString(vData.get("name")));
        project.setLocationLatitude(getAsDouble(vData.get("locationLatitude")));
        project.setLocationLongitude(getAsDouble(vData.get("locationLongitude")));
        project.setLocationCity(getAsString(vData.get("locationCity")));
        project.setDsDivision(getAsString(vData.get("dsDivision")));
        project.setProvince(getAsString(vData.get("province")));
        project.setDistrict(getAsString(vData.get("district")));
        project.setStatus(getAsString(vData.get("status")));
        project.setCreatedAt(getAsLong(vData.get("createdAt")));
        project.setUpdatedAt(getAsLong(vData.get("updatedAt")));

        project.setContractor(getAsString(vData.get("contractor")));

        return project;
    }

    public static DODistance getDistance(Value vData) {
        DODistance distance = new DODistance();
        distance.setName(getAsString(vData.get("name")));
        distance.setDistance(getAsDouble(vData.get("distance")));
        return distance;
    }

    public static DOTower getTower(Value vData) {
        DOTower tower = new DOTower();
        tower.setName(getAsString(vData.get("name")));
        tower.setNoOfFloors(getAsInt(vData.get("noOfFloors")));
        tower.setUnitsPerFloor(getAsInt(vData.get("unitsPerFloor")));
        tower.setNoOfElevators(getAsInt(vData.get("noOfElevators")));
        tower.setFeatures(getAsJsonArray(vData.get("features")));
        tower.setYearOfConstruction(getAsLong(vData.get("yearOfConstruction")));

        return tower;
    }

    public static DOSelect getSelect(Value vData) {
        DOSelect select = new DOSelect();
        select.setName(getAsString(vData.get("name")));
        select.setSelected(getAsBoolean(vData.get("selected")));
        select.setCheckBoxVisible(getAsBoolean(vData.get("checkBoxVisible")));
        return select;
    }

    public static DOApartmentUnitParking getApartmentUnitParking(Value vData) {
        DOApartmentUnitParking apartmentUnitParking = new DOApartmentUnitParking();
        apartmentUnitParking.setCovered(getAsString(vData.get("covered")));
        apartmentUnitParking.setIdentification(getAsString(vData.get("identification")));
        return apartmentUnitParking;
    }

    public static DOSellInformation getSellInformation(Value vData) {
        DOSellInformation sellInformation = new DOSellInformation();
        sellInformation.setDeedStatus(getAsString(vData.get("deedStatus")));
        sellInformation.setPaymentStatus(getAsString(vData.get("paymentStatus")));
        sellInformation.setPrice(getAsDouble(vData.get("price")));
        sellInformation.setIncludeManagementFee(getAsBoolean(vData.get("includeManagementFee")));
        sellInformation.setNegotiable(getAsBoolean(vData.get("negotiable")));
        sellInformation.setManagementFee(getAsInt(vData.get("managementFee")));
        sellInformation.setIncludingSinkingFund(getAsBoolean(vData.get("includingSinkingFund")));
        sellInformation.setSinkingFund(getAsInt(vData.get("sinkingFund")));
        sellInformation.setManagementFeeType(getAsString(vData.get("managementFeeType")));
        sellInformation.setCurrencyType(getAsString(vData.get("currencyType")));
        sellInformation.setCurrencyValue(getAsDouble(vData.get("currencyValue")));
        return sellInformation;
    }

    public static DORentInformation getRentInformation(Value vData) {
        DORentInformation rentInformation = new DORentInformation();
        rentInformation.setPaymentStatus(getAsString(vData.get("paymentStatus")));
        rentInformation.setIncludeManagementFee(getAsBoolean(vData.get("includeManagementFee")));
        rentInformation.setManagementFee(getAsInt(vData.get("managementFee")));
        rentInformation.setMinimumTermMonths(getAsInt(vData.get("minimumTermMonths")));
        rentInformation.setOnlyForeigners(getAsBoolean(vData.get("onlyForeigners")));
        rentInformation.setRentFee(getAsInt(vData.get("rentFee")));
        rentInformation.setInvoiceFee(getAsDouble(vData.get("invoiceFee")));
        rentInformation.setRentInAdvanceMonth(getAsInt(vData.get("rentInAdvanceMonth")));
        rentInformation.setSecurityDeposit(getAsInt(vData.get("securityDeposit")));
        rentInformation.setSecurityDepositMonths(getAsInt(vData.get("securityDepositMonths")));
        rentInformation.setNegotiable(getAsBoolean(vData.get("negotiable")));
        rentInformation.setIncludingSinkingFund(getAsBoolean(vData.get("includingSinkingFund")));
        rentInformation.setSinkingFund(getAsInt(vData.get("sinkingFund")));
        rentInformation.setManagementFeeType(getAsString(vData.get("managementFeeType")));
        return rentInformation;
    }

    public static DOBuyerRequirement getBuyerRequirement(Value vData) {
        DOBuyerRequirement buyerRequirement = new DOBuyerRequirement();
        buyerRequirement.setBuyerRequirementId(getAsString(vData.get("buyerRequirementId")));
        buyerRequirement.setBuyerId(getAsString(vData.get("buyerId")));
        buyerRequirement.setName(getAsString(vData.get("name")));
        buyerRequirement.setPropertyClass(getAsString(vData.get("propertyClass")));
        buyerRequirement.setCategories(getAsArrayList(vData.get("categories")));
        buyerRequirement.setTransactionType(getAsString(vData.get("transactionType")));
        buyerRequirement.setLocationVerified(getAsBoolean(vData.get("locationVerified")));
        buyerRequirement.setRecommended(getAsBoolean(vData.get("recommended")));
        buyerRequirement.setCreatedAt(getAsLong(vData.get("createdAt")));
        buyerRequirement.setUpdatedAt(getAsLong(vData.get("updatedAt")));
        return buyerRequirement;
    }

    public static DOApartmentBuyerRequirement getApartmentBuyerRequirement(Value vDataBuyerRequirement, Value vDataApartmentBuyerRequirement) {
        DOApartmentBuyerRequirement apartmentBuyerRequirement = new DOApartmentBuyerRequirement();
        apartmentBuyerRequirement.setBuyerRequirementId(getAsString(vDataBuyerRequirement.get("buyerRequirementId")));
        apartmentBuyerRequirement.setBuyerId(getAsString(vDataBuyerRequirement.get("buyerId")));
        apartmentBuyerRequirement.setName(getAsString(vDataBuyerRequirement.get("name")));
        apartmentBuyerRequirement.setPropertyClass(getAsString(vDataBuyerRequirement.get("propertyClass")));
        apartmentBuyerRequirement.setCategories(getAsArrayList(vDataBuyerRequirement.get("categories")));
        apartmentBuyerRequirement.setTransactionType(getAsString(vDataBuyerRequirement.get("transactionType")));
        apartmentBuyerRequirement.setLocationVerified(getAsBoolean(vDataBuyerRequirement.get("locationVerified")));
        apartmentBuyerRequirement.setRecommended(getAsBoolean(vDataBuyerRequirement.get("recommended")));
        apartmentBuyerRequirement.setCreatedAt(getAsLong(vDataBuyerRequirement.get("createdAt")));
        apartmentBuyerRequirement.setUpdatedAt(getAsLong(vDataBuyerRequirement.get("updatedAt")));

        apartmentBuyerRequirement.setPreferedProjectId(getAsString(vDataApartmentBuyerRequirement.get("preferedProjectId")));
        apartmentBuyerRequirement.setLookForOther(getAsBoolean(vDataApartmentBuyerRequirement.get("lookForOther")));
        apartmentBuyerRequirement.setBudgetFilter(getAsBoolean(vDataApartmentBuyerRequirement.get("budgetFilter")));
        apartmentBuyerRequirement.setBudgetMin(getAsDouble(vDataApartmentBuyerRequirement.get("budgetMin")));
        apartmentBuyerRequirement.setBudgetMax(getAsDouble(vDataApartmentBuyerRequirement.get("budgetMax")));
        apartmentBuyerRequirement.setExpectedBudget(getAsDouble(vDataApartmentBuyerRequirement.get("expectedBudget")));
        apartmentBuyerRequirement.setAge(getAsString(vDataApartmentBuyerRequirement.get("age")));
        apartmentBuyerRequirement.setSqftAreaFilter(getAsBoolean(vDataApartmentBuyerRequirement.get("sqftAreaFilter")));
        apartmentBuyerRequirement.setSqftAreaMin(getAsDouble(vDataApartmentBuyerRequirement.get("sqftAreaMin")));
        apartmentBuyerRequirement.setSqftAreaMax(getAsDouble(vDataApartmentBuyerRequirement.get("sqftAreaMax")));

        apartmentBuyerRequirement.setForeignersOnly(getAsBoolean(vDataApartmentBuyerRequirement.get("foreignersOnly")));

        List<String> condition = vDataApartmentBuyerRequirement.get("condition").asList(val -> val.asString());
        apartmentBuyerRequirement.setCondition(new ArrayList<>(condition));

        List<String> unitDirection = vDataApartmentBuyerRequirement.get("unitDirection").asList(val -> val.asString());
        apartmentBuyerRequirement.setUnitDirection(new ArrayList<>(unitDirection));

        List<String> furnishing = vDataApartmentBuyerRequirement.get("furnishing").asList(val -> val.asString());
        apartmentBuyerRequirement.setFurnishing(new ArrayList<>(furnishing));

        List<String> occupation = vDataApartmentBuyerRequirement.get("occupation").asList(val -> val.asString());
        apartmentBuyerRequirement.setOccupation(new ArrayList<>(occupation));

        List<String> views = vDataApartmentBuyerRequirement.get("views").asList(val -> val.asString());
        apartmentBuyerRequirement.setViews(new ArrayList<>(views));

        List<String> addressTowns = vDataApartmentBuyerRequirement.get("addressTowns").asList(val -> val.asString());
        apartmentBuyerRequirement.setAddressTowns(new ArrayList<>(addressTowns));

        apartmentBuyerRequirement.setNoOfRoomsFilter(getAsBoolean(vDataApartmentBuyerRequirement.get("noOfRoomsFilter")));
        apartmentBuyerRequirement.setNoOfRooms(getAsInt(vDataApartmentBuyerRequirement.get("noOfRooms")));
        apartmentBuyerRequirement.setNoOfAttachedBathroomsFilter(getAsBoolean(vDataApartmentBuyerRequirement.get("noOfAttachedBathroomsFilter")));
        apartmentBuyerRequirement.setNoOfAttachedBathrooms(getAsInt(vDataApartmentBuyerRequirement.get("noOfAttachedBathrooms")));
        apartmentBuyerRequirement.setNoOfParkingsFilter(getAsBoolean(vDataApartmentBuyerRequirement.get("noOfParkingsFilter")));
        apartmentBuyerRequirement.setNoOfParkings(getAsInt(vDataApartmentBuyerRequirement.get("noOfParkings")));
        apartmentBuyerRequirement.setMaidsRoom(getAsBoolean(vDataApartmentBuyerRequirement.get("maidsRoom")));
        apartmentBuyerRequirement.setMaidToiletAndBathroom(getAsBoolean(vDataApartmentBuyerRequirement.get("maidToiletAndBathroom")));

        return apartmentBuyerRequirement;
    }

    public static DOLocation getLocation(Value vData) {
        DOLocation location = new DOLocation();
        location.setLatitude(getAsDouble(vData.get("latitude")));
        location.setLongitude(getAsDouble(vData.get("longitude")));
        location.setRadius(getAsDouble(vData.get("radius")));
        List<String> cities = vData.get("cities").asList(val -> val.asString());
        location.setCities(new ArrayList<>(cities));
        location.setDsDivision(getAsString(vData.get("dsDivision")));
        location.setProvince(getAsString(vData.get("province")));
        location.setDistrict(getAsString(vData.get("district")));
        location.setName(getAsString(vData.get("name")));

        return location;
    }

    public static DOProperty getProperty(Value vProperty) {

        DOProperty property = new DOProperty();
        property.setPid(getAsString(vProperty.get("pid")));
        property.setPropertyId(getAsString(vProperty.get("propertyId")));
        property.setReferencePid(getAsString(vProperty.get("referencePid")));
        property.setReferencePropertyId(getAsString(vProperty.get("referencePropertyId")));
        property.setSameAsOwner(getAsBoolean(vProperty.get("sameAsOwner")));
        property.setKeyIsAvailable(getAsBoolean(vProperty.get("keyIsAvailable")));
        property.setPropertyClass(getAsString(vProperty.get("propertyClass")));
        property.setCategories(getAsArrayList(vProperty.get("categories")));
        property.setLocationLatitude(getAsDouble(vProperty.get("locationLatitude")));
        property.setLocationLongitude(getAsDouble(vProperty.get("locationLongitude")));
        property.setLocationCity(getAsString(vProperty.get("locationCity")));
        property.setDsDivision(getAsString(vProperty.get("dsDivision")));
        property.setProvince(getAsString(vProperty.get("province")));
        property.setDistrict(getAsString(vProperty.get("district")));
        property.setSellerId(getAsString(vProperty.get("sellerId")));
        property.setRentAgentId(getAsString(vProperty.get("rentAgentId")));
        property.setSellAgentId(getAsString(vProperty.get("sellAgentId")));
        property.setOwnership(getAsString(vProperty.get("ownership")));
        property.setOwners(getAsJsonArray(vProperty.get("owners")));
        property.setNote(getAsString(vProperty.get("note")));
        property.setPreviewImageUrl(getAsString(vProperty.get("previewImageUrl")));
        property.setObsoleteURL(getAsString(vProperty.get("obsoleteURL")));
        property.setManagementFee(getAsInt(vProperty.get("managementFee")));
        property.setRentOrSell(getAsString(vProperty.get("rentOrSell")));
        property.setExclusive(getAsBoolean(vProperty.get("exclusive")));
        property.setIsLocationCanShare(getAsBoolean(vProperty.get("isLocationCanShare")));
        property.setStatus(getAsString(vProperty.get("status")));
        property.setPromotionPlanStatus(getAsString(vProperty.get("promotionPlanStatus")));
        property.setData(getAsJsonObject(vProperty.get("data")));
        property.setCreatedAt(getAsLong(vProperty.get("createdAt")));
        property.setAvailableAt(getAsLong(vProperty.get("availableAt")));
        property.setCreatedBy(getAsString(vProperty.get("createdBy")));
        property.setUpdatedAt(getAsLong(vProperty.get("updatedAt")));

        property.setCommissionAgreementStatus(getAsString(vProperty.get("commissionAgreementStatus")));
        property.setCaStatusType(getAsString(vProperty.get("caStatusType")));
        property.setPropertyInspectionStatus(getAsString(vProperty.get("propertyInspectionStatus")));
        property.setCommissionAgreementInformedMethod(getAsString(vProperty.get("propertyInspectionInformedMethod")));
        property.setPropertyGrade(getAsString(vProperty.get("propertyGrade")));
        property.setPromotionalTargetBudget(getAsDouble(vProperty.get("promotionalTargetBudget")));
        property.setPromotionDeadline(getAsLong(vProperty.get("promotionDeadline")));
        property.setLocationVerified(getAsBoolean(vProperty.get("locationVerified")));
        property.setRecommended(getAsBoolean(vProperty.get("recommended")));
        property.setUnaccompaniedViewingPermitted(getAsBoolean(vProperty.get("unaccompaniedViewingPermitted")));
        property.setUniqueSellingProposition(getAsString(vProperty.get("uniqueSellingProposition")));
        property.setTechnicalBrandedFeatures(getAsString(vProperty.get("technicalBrandedFeatures")));
        property.setAestheticDesignFeatures(getAsString(vProperty.get("aestheticDesignFeatures")));
        property.setInspectionArrangements(getAsString(vProperty.get("inspectionArrangements")));
        property.setSourceType(getAsString(vProperty.get("sourceType")));
        property.setSourceData(getAsJsonObject(vProperty.get("sourceData")));
        property.setCaRequired(getAsBoolean(vProperty.get("caRequired")));
        property.setCaType(getAsString(vProperty.get("caType")));
        property.setInspectionUser(getAsString(vProperty.get("inspectionUser")));
        property.setPromotionUser(getAsString(vProperty.get("promotionUser")));
        return property;
    }

    public static com.google.gson.JsonObject getPromotionListItem(Value vData) {
        com.google.gson.JsonObject promotion = new com.google.gson.JsonObject();
        String promotionType = getAsString(vData.get("promotionType"));
        //promotion.addProperty("pid", getAsString(vData.get("pid")));
        // promotion.addProperty("promotionPlanId", getAsString(vData.get("promotionPlanId")));
        promotion.addProperty("promotionId", getAsString(vData.get("promotionId")));
        promotion.addProperty("promotionType", promotionType);
        promotion.addProperty("designCost", getAsDouble(vData.get("designCost")));
        promotion.addProperty("publisingCost", getAsDouble(vData.get("publisingCost")));
        promotion.addProperty("comment", getAsString(vData.get("comment")));

        switch (promotionType) {
            case DataUtil.PROMOTION_PAPER_ADVERTISEMENT: {
                promotion.addProperty("paperName", getAsString(vData.get("paperName")));
                promotion.addProperty("durationWeeks", getAsInt(vData.get("durationWeeks")));
                promotion.add("adSchedule", getAsJsonArray(vData.get("adSchedule")));
                promotion.addProperty("adSize", getAsString(vData.get("adSize")));
            }
            break;
            case DataUtil.PROMOTION_WEBSITE_ADVERTISEMENT: {
                promotion.addProperty("siteName", getAsString(vData.get("siteName")));
                promotion.addProperty("adLink", getAsString(vData.get("adLink")));
            }
            break;
            case DataUtil.PROMOTION_SOCIAL_MEDIA: {
                promotion.addProperty("platformName", getAsString(vData.get("platformName")));
                promotion.add("duration", getAsJsonObject(vData.get("duration")));
                promotion.addProperty("frequency", getAsString(vData.get("frequency")));
                promotion.add("demographics", getAsJsonArray(vData.get("demographics")));
                promotion.add("socialMediaFrequency", getAsJsonArray(vData.get("socialMediaFrequency")));
                promotion.addProperty("adLink", getAsString(vData.get("adLink")));
            }
            break;
            case DataUtil.PROMOTION_ONSITE_SIGN_BOARD: {
                promotion.addProperty("boardNumber", getAsInt(vData.get("boardNumber")));
                promotion.addProperty("adSize", getAsString(vData.get("adSize")));
            }
            break;

            case DataUtil.PROMOTION_BROCHURE: {
                promotion.addProperty("adSize", getAsString(vData.get("adSize")));
                promotion.addProperty("destributionMethod", getAsString(vData.get("destributionMethod")));
                promotion.addProperty("targetAudience", getAsString(vData.get("targetAudience")));
                promotion.addProperty("quantity", getAsInt(vData.get("quantity")));
            }
            break;
            case DataUtil.PROMOTION_E_FLYER: {
                promotion.add("adSchedule", getAsJsonArray(vData.get("adSchedule")));
                promotion.addProperty("publishTime", getAsLong(vData.get("publishTime")));
                promotion.add("carrier", getAsJsonArray(vData.get("carrier")));
                promotion.addProperty("adLink", getAsString(vData.get("adLink")));
            }
            break;

            case DataUtil.PROMOTION_WEBSITE_ADVERTISEMENT_PROMOTIONS: {
                promotion.addProperty("siteName", getAsString(vData.get("siteName")));
                promotion.add("duration", getAsJsonObject(vData.get("duration")));
                promotion.addProperty("frequency", getAsString(vData.get("frequency")));
            }
            break;
            case DataUtil.PROMOTION_GOOGLE_ADS: {

                promotion.addProperty("adLink", getAsString(vData.get("adLink")));
            }
            break;
            default:

        }

        promotion.addProperty("createdAt", getAsLong(vData.get("createdAt")));
        promotion.addProperty("updatedAt", getAsLong(vData.get("updatedAt")));
        System.out.println("--------------------------------------------------");
        System.out.println(promotion.toString());
        return promotion;
    }

    public static com.google.gson.JsonObject getPromotion(Value vData) {
        com.google.gson.JsonObject promotion = getPromotionListItem(vData);
        promotion.addProperty("pid", getAsString(vData.get("pid")));
        promotion.addProperty("promotionPlanId", getAsString(vData.get("promotionPlanId")));
        promotion.add("checklist", getAsJsonObject(vData.get("checklist")));
        promotion.add("adContent", getAsJsonObject(vData.get("adContent")));
        promotion.add("finalAdImages", getAsJsonArray(vData.get("finalAdImages")));
        return promotion;
    }

    public static DOActivity getActivity(Value vData) {
        DOActivity activity = new DOActivity();
        activity.setActivityId(getAsString(vData.get("activityId")));
        activity.setName(getAsString(vData.get("name")));
        activity.setDescription(getAsString(vData.get("description")));
        activity.setStatus(getAsString(vData.get("status")));
        activity.setCreatedAt(getAsLong(vData.get("createdAt")));
        activity.setUpdatedAt(getAsLong(vData.get("updatedAt")));
        return activity;
    }

    public static DOPredefinedDocument getPredefinedDocument(Value vData) {
        DOPredefinedDocument predefinedDocument = new DOPredefinedDocument();
        predefinedDocument.setPredefinedDocumentId(getAsString(vData.get("predefinedDocumentId")));
        predefinedDocument.setPropertyClass(getAsString(vData.get("propertyClass")));
        predefinedDocument.setTransactionType(getAsString(vData.get("transactionType")));
        predefinedDocument.setDocumentName(getAsString(vData.get("documentName")));
        predefinedDocument.setDocumentType(getAsString(vData.get("documentType")));
        predefinedDocument.setDocumentDescription(getAsString(vData.get("documentDescription")));
        predefinedDocument.setCreatedAt(getAsLong(vData.get("createdAt")));
        return predefinedDocument;
    }

    public static DOHouseBuyerRequirement getHouseBuyerRequirement(Value vDataBuyerRequirement, Value vDataHouseBuyerRequirement) {
        DOHouseBuyerRequirement houseBuyerRequirement = new DOHouseBuyerRequirement();
        houseBuyerRequirement.setBuyerRequirementId(getAsString(vDataBuyerRequirement.get("buyerRequirementId")));
        houseBuyerRequirement.setBuyerId(getAsString(vDataBuyerRequirement.get("buyerId")));
        houseBuyerRequirement.setName(getAsString(vDataBuyerRequirement.get("name")));
        houseBuyerRequirement.setPropertyClass(getAsString(vDataBuyerRequirement.get("propertyClass")));
        houseBuyerRequirement.setCategories(getAsArrayList(vDataBuyerRequirement.get("categories")));
        houseBuyerRequirement.setTransactionType(getAsString(vDataBuyerRequirement.get("transactionType")));
        houseBuyerRequirement.setLocationVerified(getAsBoolean(vDataBuyerRequirement.get("locationVerified")));
        houseBuyerRequirement.setRecommended(getAsBoolean(vDataBuyerRequirement.get("recommended")));
        houseBuyerRequirement.setCreatedAt(getAsLong(vDataBuyerRequirement.get("createdAt")));
        houseBuyerRequirement.setUpdatedAt(getAsLong(vDataBuyerRequirement.get("updatedAt")));

        houseBuyerRequirement.setSqftAreaFilter(getAsBoolean(vDataHouseBuyerRequirement.get("sqftAreaFilter")));
        houseBuyerRequirement.setSqftAreaMin(getAsDouble(vDataHouseBuyerRequirement.get("sqftAreaMin")));
        houseBuyerRequirement.setSqftAreaMax(getAsDouble(vDataHouseBuyerRequirement.get("sqftAreaMax")));
        houseBuyerRequirement.setLandAreaPerchFilter(getAsBoolean(vDataHouseBuyerRequirement.get("landAreaPerchFilter")));
        houseBuyerRequirement.setLandAreaPerchMin(getAsDouble(vDataHouseBuyerRequirement.get("landAreaPerchMin")));
        houseBuyerRequirement.setLandAreaPerchMax(getAsDouble(vDataHouseBuyerRequirement.get("landAreaPerchMax")));
        houseBuyerRequirement.setBudgetFilter(getAsBoolean(vDataHouseBuyerRequirement.get("budgetFilter")));
        houseBuyerRequirement.setBudgetMax(getAsDouble(vDataHouseBuyerRequirement.get("budgetMax")));
        houseBuyerRequirement.setBudgetMin(getAsDouble(vDataHouseBuyerRequirement.get("budgetMin")));
        houseBuyerRequirement.setExpectedBudget(getAsDouble(vDataHouseBuyerRequirement.get("expectedBudget")));
        houseBuyerRequirement.setAge(getAsString(vDataHouseBuyerRequirement.get("age")));
        houseBuyerRequirement.setForeignersOnly(getAsBoolean(vDataHouseBuyerRequirement.get("foreignersOnly")));
        List<String> electricity = vDataHouseBuyerRequirement.get("electricity").asList(val -> val.asString());
        houseBuyerRequirement.setElectricity(new ArrayList<>(electricity));
        List<String> condition = vDataHouseBuyerRequirement.get("condition").asList(val -> val.asString());
        houseBuyerRequirement.setCondition(new ArrayList<>(condition));
        List<String> application = vDataHouseBuyerRequirement.get("application").asList(val -> val.asString());
        houseBuyerRequirement.setApplication(new ArrayList<>(application));
        List<String> houseDirection = vDataHouseBuyerRequirement.get("houseDirection").asList(val -> val.asString());
        houseBuyerRequirement.setHouseDirection(new ArrayList<>(houseDirection));
        List<String> views = vDataHouseBuyerRequirement.get("views").asList(val -> val.asString());
        houseBuyerRequirement.setViews(new ArrayList<>(views));
        List<String> addressTowns = vDataHouseBuyerRequirement.get("addressTowns").asList(val -> val.asString());
        houseBuyerRequirement.setAddressTowns(new ArrayList<>(addressTowns));
        List<String> accessRoad = vDataHouseBuyerRequirement.get("accessRoad").asList(val -> val.asString());
        houseBuyerRequirement.setAccessRoad(new ArrayList<>(accessRoad));
        List<String> furnishing = vDataHouseBuyerRequirement.get("furnishing").asList(val -> val.asString());
        houseBuyerRequirement.setFurnishing(new ArrayList<>(furnishing));
        houseBuyerRequirement.setHotWater(getAsBoolean(vDataHouseBuyerRequirement.get("hotWater")));
        houseBuyerRequirement.setMaidsRoom(getAsBoolean(vDataHouseBuyerRequirement.get("maidsRoom")));
        houseBuyerRequirement.setMaidToiletAndBathroom(getAsBoolean(vDataHouseBuyerRequirement.get("maidToiletAndBathroom")));
        houseBuyerRequirement.setNoOfFloorsFilter(getAsBoolean(vDataHouseBuyerRequirement.get("noOfFloorsFilter")));
        houseBuyerRequirement.setNoOfFloors(getAsInt(vDataHouseBuyerRequirement.get("noOfFloors")));
        houseBuyerRequirement.setNoOfRoomsFilter(getAsBoolean(vDataHouseBuyerRequirement.get("noOfRoomsFilter")));
        houseBuyerRequirement.setNoOfRooms(getAsInt(vDataHouseBuyerRequirement.get("noOfRooms")));
        houseBuyerRequirement.setNoOfAttachedBathroomsFilter(getAsBoolean(vDataHouseBuyerRequirement.get("noOfAttachedBathroomsFilter")));
        houseBuyerRequirement.setNoOfAttachedBathrooms(getAsInt(vDataHouseBuyerRequirement.get("noOfAttachedBathrooms")));
        houseBuyerRequirement.setNoOfParkingsFilter(getAsBoolean(vDataHouseBuyerRequirement.get("noOfParkingsFilter")));
        houseBuyerRequirement.setNoOfCoveredParkings(getAsInt(vDataHouseBuyerRequirement.get("noOfCoveredParkings")));
        houseBuyerRequirement.setNoOfUnCoveredParkings(getAsInt(vDataHouseBuyerRequirement.get("noOfUnCoveredParkings")));
        houseBuyerRequirement.setHouseDirection(new ArrayList<>(houseDirection));

        return houseBuyerRequirement;
    }

    public static DOLand getLand(Value vLand, Value vProperty) {
        DOLand land = new DOLand();
        land.setPid(getAsString(vProperty.get("pid")));
        land.setPropertyId(getAsString(vProperty.get("propertyId")));
        land.setReferencePid(getAsString(vProperty.get("referencePid")));
        land.setReferencePropertyId(getAsString(vProperty.get("referencePropertyId")));
        land.setSameAsOwner(getAsBoolean(vProperty.get("sameAsOwner")));
        land.setKeyIsAvailable(getAsBoolean(vProperty.get("keyIsAvailable")));
        land.setPropertyClass(getAsString(vProperty.get("propertyClass")));
        land.setCategories(getAsArrayList(vProperty.get("categories")));
        land.setLocationLatitude(getAsDouble(vProperty.get("locationLatitude")));
        land.setLocationLongitude(getAsDouble(vProperty.get("locationLongitude")));
        land.setLocationCity(getAsString(vProperty.get("locationCity")));
        land.setDsDivision(getAsString(vProperty.get("dsDivision")));
        land.setProvince(getAsString(vProperty.get("province")));
        land.setDistrict(getAsString(vProperty.get("district")));
        land.setSellerId(getAsString(vProperty.get("sellerId")));
        land.setRentAgentId(getAsString(vProperty.get("rentAgentId")));
        land.setSellAgentId(getAsString(vProperty.get("sellAgentId")));
        land.setOwnership(getAsString(vProperty.get("ownership")));
        land.setOwners(getAsJsonArray(vProperty.get("owners")));
        land.setNote(getAsString(vProperty.get("note")));
        land.setPreviewImageUrl(getAsString(vProperty.get("previewImageUrl")));
        land.setObsoleteURL(getAsString(vProperty.get("obsoleteURL")));
        land.setManagementFee(getAsInt(vProperty.get("managementFee")));
        land.setRentOrSell(getAsString(vProperty.get("rentOrSell")));
        land.setExclusive(getAsBoolean(vProperty.get("exclusive")));
        land.setIsLocationCanShare(getAsBoolean(vProperty.get("isLocationCanShare")));
        land.setStatus(getAsString(vProperty.get("status")));
        land.setPromotionPlanStatus(getAsString(vProperty.get("promotionPlanStatus")));
        land.setData(getAsJsonObject(vProperty.get("data")));
        land.setCreatedAt(getAsLong(vProperty.get("createdAt")));
        land.setAvailableAt(getAsLong(vProperty.get("availableAt")));
        land.setCreatedBy(getAsString(vProperty.get("createdBy")));
        land.setUpdatedAt(getAsLong(vProperty.get("updatedAt")));

        land.setCommissionAgreementStatus(getAsString(vProperty.get("commissionAgreementStatus")));
        land.setCaStatusType(getAsString(vProperty.get("caStatusType")));
        land.setPropertyInspectionStatus(getAsString(vProperty.get("propertyInspectionStatus")));
        land.setCommissionAgreementInformedMethod(getAsString(vProperty.get("propertyInspectionInformedMethod")));
        land.setPropertyGrade(getAsString(vProperty.get("propertyGrade")));
        land.setPromotionalTargetBudget(getAsDouble(vProperty.get("promotionalTargetBudget")));
        land.setPromotionDeadline(getAsLong(vProperty.get("promotionDeadline")));
        land.setLocationVerified(getAsBoolean(vProperty.get("locationVerified")));
        land.setRecommended(getAsBoolean(vProperty.get("recommended")));
        land.setUnaccompaniedViewingPermitted(getAsBoolean(vProperty.get("unaccompaniedViewingPermitted")));
        land.setUniqueSellingProposition(getAsString(vProperty.get("uniqueSellingProposition")));
        land.setTechnicalBrandedFeatures(getAsString(vProperty.get("technicalBrandedFeatures")));
        land.setAestheticDesignFeatures(getAsString(vProperty.get("aestheticDesignFeatures")));
        land.setInspectionArrangements(getAsString(vProperty.get("inspectionArrangements")));
        land.setSourceType(getAsString(vProperty.get("sourceType")));
        land.setSourceData(getAsJsonObject(vProperty.get("sourceData")));
        land.setCaRequired(getAsBoolean(vProperty.get("caRequired")));
        land.setCaType(getAsString(vProperty.get("caType")));
        land.setInspectionUser(getAsString(vProperty.get("inspectionUser")));
        land.setPromotionUser(getAsString(vProperty.get("promotionUser")));
        land.setPromotionPlanCompleteStatus(getAsBoolean(vProperty.get("promotionPlanCompleteStatus")));

        land.setName(getAsString(vLand.get("name")));
        land.setAddressAssessmentNo(getAsString(vLand.get("addressAssessmentNo")));
        land.setAddressStreetName(getAsString(vLand.get("addressStreetName")));
        land.setAddressTown(getAsString(vLand.get("addressTown")));
        land.setDescription(getAsString(vLand.get("description")));
        land.setLocalAuthorityArea(getAsString(vLand.get("localAuthorityArea")));
        land.setApprovedSurveyPlan(getAsBoolean(vLand.get("approvedSurveyPlan")));
        land.setApprovedDate(getAsLong(vLand.get("approvedDate")));
        land.setLandAreaPerch(getAsDouble(vLand.get("landAreaPerch")));
        land.setDirection(getAsString(vLand.get("direction")));
        land.setLandShape(getAsString(vLand.get("landShape")));
        land.setSoilCondition(getAsString(vLand.get("soilCondition")));
        land.setAccessRoad(getAsString(vLand.get("accessRoad")));
        land.setRoadWidth(getAsDouble(vLand.get("roadWidth")));
        land.setApplication(getAsArrayList(vLand.get("application")));
        land.setMainRoadFacing(getAsBoolean(vLand.get("mainRoadFacing")));
        land.setNeighbourhood(getAsString(vLand.get("neighbourhood")));
        land.setNoiseAndPopulation(getAsString(vLand.get("noiseAndPopulation")));
        land.setLevel(getAsString(vLand.get("level")));
        land.setLevelDifference(getAsInt(vLand.get("levelDifference")));

        land.setFloodRisk(getAsBoolean(vLand.get("floodRisk")));
        List<String> views = getAsListString(vLand.get("views"));
        land.setViews(new ArrayList<>(views));

        String boundariesJson = getAsString(vLand.get("boundaries"));
        List<DOSelect> boundaries = (boundariesJson != null && !boundariesJson.isEmpty())
                ? gson.fromJson(boundariesJson, new TypeToken<ArrayList<DOSelect>>() {
                }.getType())
                : new ArrayList<>();
        land.setBoundaries(new ArrayList<>(boundaries));
        land.setComment(getAsString(vLand.get("comment")));

        String utilitiesAndInfrastructureJson = getAsString(vLand.get("utilitiesAndInfrastructure"));
        List<DOSelect> utilitiesAndInfrastructure = (utilitiesAndInfrastructureJson != null && !utilitiesAndInfrastructureJson.isEmpty())
                ? gson.fromJson(utilitiesAndInfrastructureJson, new TypeToken<ArrayList<DOSelect>>() {
                }.getType())
                : new ArrayList<>();
        land.setUtilitiesAndInfrastructure(new ArrayList<>(utilitiesAndInfrastructure));

        land.setInspectionPersonName(getAsString(vLand.get("inspectionPersonName")));
        land.setInspectionPersonContact(getAsString(vLand.get("inspectionPersonContact")));
        land.setInspectionInstruction(getAsString(vLand.get("inspectionInstruction")));

        land.setPermittedUse(getAsString(vLand.get("permittedUse")));
        land.setRoadFrontage(getAsString(vLand.get("roadFrontage")));
        land.setPricePerPerch(getAsDouble(vLand.get("pricePerPerch")));
        land.setTotalValue(getAsDouble(vLand.get("totalValue")));
        land.setHouseAtLandValue(getAsBoolean(vLand.get("houseAtLandValue")));
        land.setHouseAvailable(getAsBoolean(vLand.get("houseAvailable")));

        return land;
    }

    public static DOLandShare getLandShare(Value vLand, Value vProperty, Value shareData) {
        DOLandShare land = new DOLandShare();
        land.setPid(getAsString(vProperty.get("pid")));
        land.setPropertyId(getAsString(vProperty.get("propertyId")));
        land.setReferencePid(getAsString(vProperty.get("referencePid")));
        land.setReferencePropertyId(getAsString(vProperty.get("referencePropertyId")));
        land.setSameAsOwner(getAsBoolean(vProperty.get("sameAsOwner")));
        land.setKeyIsAvailable(getAsBoolean(vProperty.get("keyIsAvailable")));
        land.setPropertyClass(getAsString(vProperty.get("propertyClass")));
        land.setCategories(getAsArrayList(vProperty.get("categories")));
        land.setLocationLatitude(getAsDouble(vProperty.get("locationLatitude")));
        land.setLocationLongitude(getAsDouble(vProperty.get("locationLongitude")));
        land.setLocationCity(getAsString(vProperty.get("locationCity")));
        land.setDsDivision(getAsString(vProperty.get("dsDivision")));
        land.setProvince(getAsString(vProperty.get("province")));
        land.setDistrict(getAsString(vProperty.get("district")));
        land.setSellerId(getAsString(vProperty.get("sellerId")));
        land.setRentAgentId(getAsString(vProperty.get("rentAgentId")));
        land.setSellAgentId(getAsString(vProperty.get("sellAgentId")));
        land.setOwnership(getAsString(vProperty.get("ownership")));
        land.setOwners(getAsJsonArray(vProperty.get("owners")));
        land.setNote(getAsString(vProperty.get("note")));
        land.setPreviewImageUrl(getAsString(vProperty.get("previewImageUrl")));
        land.setObsoleteURL(getAsString(vProperty.get("obsoleteURL")));
        land.setManagementFee(getAsInt(vProperty.get("managementFee")));
        land.setRentOrSell(getAsString(vProperty.get("rentOrSell")));
        land.setExclusive(getAsBoolean(vProperty.get("exclusive")));
        land.setIsLocationCanShare(getAsBoolean(vProperty.get("isLocationCanShare")));
        land.setData(getAsJsonObject(vProperty.get("data")));
        land.setStatus(getAsString(vProperty.get("status")));
        land.setPromotionPlanStatus(getAsString(vProperty.get("promotionPlanStatus")));
        land.setCreatedAt(getAsLong(vProperty.get("createdAt")));
        land.setAvailableAt(getAsLong(vProperty.get("availableAt")));
        land.setCreatedBy(getAsString(vProperty.get("createdBy")));
        land.setUpdatedAt(getAsLong(vProperty.get("updatedAt")));
        land.setCommissionAgreementStatus(getAsString(vProperty.get("commissionAgreementStatus")));
        land.setCaStatusType(getAsString(vProperty.get("caStatusType")));
        land.setPropertyInspectionStatus(getAsString(vProperty.get("propertyInspectionStatus")));
        land.setCommissionAgreementInformedMethod(getAsString(vProperty.get("propertyInspectionInformedMethod")));
        land.setPropertyGrade(getAsString(vProperty.get("propertyGrade")));
        land.setPromotionalTargetBudget(getAsDouble(vProperty.get("promotionalTargetBudget")));
        land.setPromotionDeadline(getAsLong(vProperty.get("promotionDeadline")));
        land.setLocationVerified(getAsBoolean(vProperty.get("locationVerified")));
        land.setRecommended(getAsBoolean(vProperty.get("recommended")));
        land.setUnaccompaniedViewingPermitted(getAsBoolean(vProperty.get("unaccompaniedViewingPermitted")));
        land.setUniqueSellingProposition(getAsString(vProperty.get("uniqueSellingProposition")));
        land.setTechnicalBrandedFeatures(getAsString(vProperty.get("technicalBrandedFeatures")));
        land.setAestheticDesignFeatures(getAsString(vProperty.get("aestheticDesignFeatures")));
        land.setInspectionArrangements(getAsString(vProperty.get("inspectionArrangements")));
        land.setSourceType(getAsString(vProperty.get("sourceType")));
        land.setSourceData(getAsJsonObject(vProperty.get("sourceData")));
        land.setCaRequired(getAsBoolean(vProperty.get("caRequired")));
        land.setCaType(getAsString(vProperty.get("caType")));
        land.setInspectionUser(getAsString(vProperty.get("inspectionUser")));
        land.setPromotionUser(getAsString(vProperty.get("promotionUser")));

        land.setName(getAsString(vLand.get("name")));
        land.setAddressAssessmentNo(getAsString(vLand.get("addressAssessmentNo")));
        land.setAddressStreetName(getAsString(vLand.get("addressStreetName")));
        land.setAddressTown(getAsString(vLand.get("addressTown")));
        land.setDescription(getAsString(vLand.get("description")));
        land.setLocalAuthorityArea(getAsString(vLand.get("localAuthorityArea")));
        land.setApprovedSurveyPlan(getAsBoolean(vLand.get("approvedSurveyPlan")));
        land.setApprovedDate(getAsLong(vLand.get("approvedDate")));
        land.setLandAreaPerch(getAsDouble(vLand.get("landAreaPerch")));
        land.setDirection(getAsString(vLand.get("direction")));
        land.setLandShape(getAsString(vLand.get("landShape")));
        land.setSoilCondition(getAsString(vLand.get("soilCondition")));
        land.setAccessRoad(getAsString(vLand.get("accessRoad")));
        land.setRoadWidth(getAsDouble(vLand.get("roadWidth")));
        land.setApplication(getAsArrayList(vLand.get("application")));
        land.setMainRoadFacing(getAsBoolean(vLand.get("mainRoadFacing")));
        land.setNeighbourhood(getAsString(vLand.get("neighbourhood")));
        land.setNoiseAndPopulation(getAsString(vLand.get("noiseAndPopulation")));
        land.setLevel(getAsString(vLand.get("level")));
        land.setLevelDifference(getAsInt(vLand.get("levelDifference")));

        land.setFloodRisk(getAsBoolean(vLand.get("floodRisk")));
        List<String> views = getAsListString(vLand.get("views"));
        land.setViews(new ArrayList<>(views));

        String boundariesJson = getAsString(vLand.get("boundaries"));
        List<DOSelect> boundaries = (boundariesJson != null && !boundariesJson.isEmpty())
                ? gson.fromJson(boundariesJson, new TypeToken<ArrayList<DOSelect>>() {
                }.getType())
                : new ArrayList<>();
        land.setBoundaries(new ArrayList<>(boundaries));
        land.setComment(getAsString(vLand.get("comment")));

        String utilitiesAndInfrastructureJson = getAsString(vLand.get("utilitiesAndInfrastructure"));
        List<DOSelect> utilitiesAndInfrastructure = (utilitiesAndInfrastructureJson != null && !utilitiesAndInfrastructureJson.isEmpty())
                ? gson.fromJson(utilitiesAndInfrastructureJson, new TypeToken<ArrayList<DOSelect>>() {
                }.getType())
                : new ArrayList<>();
        land.setUtilitiesAndInfrastructure(new ArrayList<>(utilitiesAndInfrastructure));

        land.setInspectionPersonName(getAsString(vLand.get("inspectionPersonName")));
        land.setInspectionPersonContact(getAsString(vLand.get("inspectionPersonContact")));
        land.setInspectionInstruction(getAsString(vLand.get("inspectionInstruction")));

        land.setPermittedUse(getAsString(vLand.get("permittedUse")));
        land.setRoadFrontage(getAsString(vLand.get("roadFrontage")));
        land.setPricePerPerch(getAsDouble(vLand.get("pricePerPerch")));
        land.setTotalValue(getAsDouble(vLand.get("totalValue")));
        land.setHouseAtLandValue(getAsBoolean(vLand.get("houseAtLandValue")));
        land.setHouseAvailable(getAsBoolean(vLand.get("houseAvailable")));
        if (!shareData.isNull()) {
            land.setShare(true);
            land.setShareInterestStatus(getAsString(shareData.get("state")));
        }

        return land;
    }

    public static DOLandBuyerRequirement getLandBuyerRequirement(Value vDataBuyerRequirement, Value vDataLandBuyerRequirement) {
        DOLandBuyerRequirement landBuyerRequirement = new DOLandBuyerRequirement();
        landBuyerRequirement.setBuyerRequirementId(getAsString(vDataBuyerRequirement.get("buyerRequirementId")));
        landBuyerRequirement.setBuyerId(getAsString(vDataBuyerRequirement.get("buyerId")));
        landBuyerRequirement.setName(getAsString(vDataBuyerRequirement.get("name")));
        landBuyerRequirement.setPropertyClass(getAsString(vDataBuyerRequirement.get("propertyClass")));
        landBuyerRequirement.setCategories(getAsArrayList(vDataBuyerRequirement.get("categories")));
        landBuyerRequirement.setTransactionType(getAsString(vDataBuyerRequirement.get("transactionType")));
        landBuyerRequirement.setLocationVerified(getAsBoolean(vDataBuyerRequirement.get("locationVerified")));
        landBuyerRequirement.setRecommended(getAsBoolean(vDataBuyerRequirement.get("recommended")));
        landBuyerRequirement.setCreatedAt(getAsLong(vDataBuyerRequirement.get("createdAt")));
        landBuyerRequirement.setUpdatedAt(getAsLong(vDataBuyerRequirement.get("updatedAt")));

        landBuyerRequirement.setLandAreaPerchFilter(getAsBoolean(vDataLandBuyerRequirement.get("landAreaPerchFilter")));
        landBuyerRequirement.setLandAreaPerchMin(getAsDouble(vDataLandBuyerRequirement.get("landAreaPerchMin")));
        landBuyerRequirement.setLandAreaPerchMax(getAsDouble(vDataLandBuyerRequirement.get("landAreaPerchMax")));
        landBuyerRequirement.setBudgetFilter(getAsBoolean(vDataLandBuyerRequirement.get("budgetFilter")));
        landBuyerRequirement.setBudgetMax(getAsDouble(vDataLandBuyerRequirement.get("budgetMax")));
        landBuyerRequirement.setBudgetMin(getAsDouble(vDataLandBuyerRequirement.get("budgetMin")));
        landBuyerRequirement.setExpectedBudget(getAsDouble(vDataLandBuyerRequirement.get("expectedBudget")));

        landBuyerRequirement.setApprovedSurveyPlan(getAsBoolean(vDataLandBuyerRequirement.get("approvedSurveyPlan")));
        List<String> landShapes = vDataLandBuyerRequirement.get("landShapes").asList(val -> val.asString());
        landBuyerRequirement.setLandShapes(new ArrayList<>(landShapes));
        landBuyerRequirement.setFloodRisk(getAsBoolean(vDataLandBuyerRequirement.get("floodRisk")));
        List<String> application = vDataLandBuyerRequirement.get("application").asList(val -> val.asString());
        landBuyerRequirement.setApplication(new ArrayList<>(application));
        List<String> neighbourhood = vDataLandBuyerRequirement.get("neighbourhood").asList(val -> val.asString());
        landBuyerRequirement.setNeighbourhood(new ArrayList<>(neighbourhood));
        List<String> direction = vDataLandBuyerRequirement.get("direction").asList(val -> val.asString());
        landBuyerRequirement.setDirection(new ArrayList<>(direction));
        List<String> noiseAndPopulation = vDataLandBuyerRequirement.get("noiseAndPopulation").asList(val -> val.asString());
        landBuyerRequirement.setNoiseAndPopulation(new ArrayList<>(noiseAndPopulation));
        List<String> level = vDataLandBuyerRequirement.get("level").asList(val -> val.asString());
        landBuyerRequirement.setLevel(new ArrayList<>(level));
        List<String> views = vDataLandBuyerRequirement.get("views").asList(val -> val.asString());
        landBuyerRequirement.setViews(new ArrayList<>(views));
        List<String> addressTowns = vDataLandBuyerRequirement.get("addressTowns").asList(val -> val.asString());
        landBuyerRequirement.setAddressTowns(new ArrayList<>(addressTowns));
        List<String> accessRoad = vDataLandBuyerRequirement.get("accessRoad").asList(val -> val.asString());
        landBuyerRequirement.setAccessRoad(new ArrayList<>(accessRoad));
        List<String> utilitiesAndInfrastructure = vDataLandBuyerRequirement.get("utilitiesAndInfrastructure").asList(val -> val.asString());
        landBuyerRequirement.setUtilitiesAndInfrastructure(new ArrayList<>(utilitiesAndInfrastructure));
        List<String> boundaries = vDataLandBuyerRequirement.get("boundaries").asList(val -> val.asString());
        landBuyerRequirement.setBoundaries(new ArrayList<>(boundaries));
        List<String> soilCondition = vDataLandBuyerRequirement.get("soilCondition").asList(val -> val.asString());
        landBuyerRequirement.setSoilCondition(new ArrayList<>(soilCondition));

        return landBuyerRequirement;
    }

    public static DOCommercial getCommercial(Value vCommercial, Value vProperty) {
        DOCommercial commercial = new DOCommercial();
        commercial.setPid(getAsString(vProperty.get("pid")));
        commercial.setPropertyId(getAsString(vProperty.get("propertyId")));
        commercial.setSameAsOwner(getAsBoolean(vProperty.get("sameAsOwner")));
        commercial.setKeyIsAvailable(getAsBoolean(vProperty.get("keyIsAvailable")));
        commercial.setPropertyClass(getAsString(vProperty.get("propertyClass")));
        commercial.setCategories(getAsArrayList(vProperty.get("categories")));
        commercial.setLocationLatitude(getAsDouble(vProperty.get("locationLatitude")));
        commercial.setLocationLongitude(getAsDouble(vProperty.get("locationLongitude")));
        commercial.setLocationCity(getAsString(vProperty.get("locationCity")));
        commercial.setDsDivision(getAsString(vProperty.get("dsDivision")));
        commercial.setProvince(getAsString(vProperty.get("province")));
        commercial.setDistrict(getAsString(vProperty.get("district")));
        commercial.setSellerId(getAsString(vProperty.get("sellerId")));
        commercial.setRentAgentId(getAsString(vProperty.get("rentAgentId")));
        commercial.setSellAgentId(getAsString(vProperty.get("sellAgentId")));
        commercial.setOwnership(getAsString(vProperty.get("ownership")));
        commercial.setOwners(getAsJsonArray(vProperty.get("owners")));
        commercial.setNote(getAsString(vProperty.get("note")));
        commercial.setPreviewImageUrl(getAsString(vProperty.get("previewImageUrl")));
        commercial.setObsoleteURL(getAsString(vProperty.get("obsoleteURL")));
        commercial.setManagementFee(getAsInt(vProperty.get("managementFee")));
        commercial.setRentOrSell(getAsString(vProperty.get("rentOrSell")));
        commercial.setExclusive(getAsBoolean(vProperty.get("exclusive")));
        commercial.setIsLocationCanShare(getAsBoolean(vProperty.get("isLocationCanShare")));
        commercial.setStatus(getAsString(vProperty.get("status")));
        commercial.setData(getAsJsonObject(vProperty.get("data")));
        commercial.setCreatedAt(getAsLong(vProperty.get("createdAt")));
        commercial.setCreatedBy(getAsString(vProperty.get("createdBy")));
        commercial.setUpdatedAt(getAsLong(vProperty.get("updatedAt")));
        commercial.setInspectionUser(getAsString(vProperty.get("inspectionUser")));
        commercial.setPromotionUser(getAsString(vProperty.get("promotionUser")));

        commercial.setName(getAsString(vCommercial.get("name")));
        commercial.setAddress(getAsString(vCommercial.get("address")));
        commercial.setDescription(getAsString(vCommercial.get("description")));
        commercial.setLocalAuthorityArea(getAsString(vCommercial.get("localAuthorityArea")));
        commercial.setApprovedSurveyPlan(getAsBoolean(vCommercial.get("approvedSurveyPlan")));
        commercial.setApprovedDate(getAsLong(vCommercial.get("approvedDate")));
        commercial.setLandAreaPerch(getAsDouble(vCommercial.get("landAreaPerch")));
        commercial.setDirection(getAsString(vCommercial.get("direction")));
        commercial.setLandShape(getAsString(vCommercial.get("landShape")));
        commercial.setSoilCondition(getAsString(vCommercial.get("soilCondition")));
        commercial.setAccessRoad(getAsString(vCommercial.get("accessRoad")));
        commercial.setRoadWidth(getAsDouble(vCommercial.get("roadWidth")));
        commercial.setApplication(getAsString(vCommercial.get("application")));
        commercial.setMainRoadFacing(getAsBoolean(vCommercial.get("mainRoadFacing")));
        commercial.setNeighbourhood(getAsString(vCommercial.get("neighbourhood")));
        commercial.setNoiseAndPopulation(getAsString(vCommercial.get("noiseAndPopulation")));
        commercial.setLevel(getAsString(vCommercial.get("level")));
        commercial.setLevelDifference(getAsInt(vCommercial.get("levelDifference")));

        commercial.setFloodRisk(getAsBoolean(vCommercial.get("floodRisk")));
        commercial.setViews(getAsArrayList(vCommercial.get("views")));
        commercial.setBoundaries(getSelectArrayList(vCommercial.get("boundaries")));
        commercial.setComment(getAsString(vCommercial.get("comment")));
        commercial.setUtilitiesAndInfrastructure(getSelectArrayList(vCommercial.get("utilitiesAndInfrastructure")));
        commercial.setInspectionPersonName(getAsString(vCommercial.get("inspectionPersonName")));
        commercial.setInspectionPersonContact(getAsString(vCommercial.get("inspectionPersonContact")));
        commercial.setInspectionInstruction(getAsString(vCommercial.get("inspectionInstruction")));

        return commercial;
    }

    public static DOAgentCallRecording getAgentCallRecording(Value vData) {
        DOAgentCallRecording callRecording = new DOAgentCallRecording();
        callRecording.setRecordingId(getAsString(vData.get("recordingId")));
        callRecording.setAgentId(getAsString(vData.get("agentId")));
        callRecording.setContactName(getAsString(vData.get("contactName")));
        callRecording.setMobileNumber(getAsString(vData.get("mobileNumber")));
        callRecording.setNote(getAsString(vData.get("note")));
        callRecording.setType(getAsString(vData.get("type")));
        callRecording.setRecording(getAsString(vData.get("recording")));
        callRecording.setIgnored(getAsBoolean(vData.get("ignored")));
        callRecording.setAttached(getAsBoolean(vData.get("attached")));
        callRecording.setCallDuration(getAsInt(vData.get("callDuration")));
        callRecording.setCreatedAt(getAsLong(vData.get("createdAt")));
        callRecording.setCallEndedAt(getAsLong(vData.get("callEndedAt")));
        return callRecording;
    }

    public static DOWorkflow getWorkflow(Value vData) {
        DOWorkflow workflow = new DOWorkflow();
        workflow.setId(getAsString(vData.get("id")));
        workflow.setPid(getAsString(vData.get("pid")));
        workflow.setBuyerId(getAsString(vData.get("buyerId")));
        workflow.setSellerId(getAsString(vData.get("sellerId")));
        workflow.setName(getAsString(vData.get("name")));
        workflow.setData(getAsJsonObject(vData.get("data")));
        workflow.setCreatedAt(getAsLong(vData.get("createdAt")));
        workflow.setCreatedBy(getAsString(vData.get("createdBy")));
        workflow.setUpdatedAt(getAsLong(vData.get("updatedAt")));
        workflow.setUpdatedBy(getAsString(vData.get("updatedBy")));
        return workflow;
    }

    public static DOPromotionPlan getPromotionPlan(Value vData) {
        DOPromotionPlan promotionPlan = new DOPromotionPlan();
        promotionPlan.setPid(getAsString(vData.get("pid")));
        promotionPlan.setPromotionPlanId(getAsString(vData.get("promotionPlanId")));
        promotionPlan.setPromotionBudget(getAsDouble(vData.get("promotionBudget")));
        promotionPlan.setPromotionTypes(getAsJsonObject(vData.get("promotionTypes")));
        promotionPlan.setPromotionDeadline(getAsLong(vData.get("promotionDeadline")));
        promotionPlan.setStatus(getAsString(vData.get("status")));
        promotionPlan.setCreatedAt(getAsLong(vData.get("createdAt")));
        promotionPlan.setUpdatedAt(getAsLong(vData.get("updatedAt")));
        return promotionPlan;
    }

    public static DOAppointment getAppointment(Value vData) {
        DOAppointment appointment = new DOAppointment();
        appointment.setAppointmentId(getAsString(vData.get("appointmentId")));
        appointment.setCalendarId(getAsString(vData.get("calendarId")));
        appointment.setPropertyId(getAsString(vData.get("propertyId")));
        appointment.setSummary(getAsString(vData.get("summary")));
        appointment.setIsAllDay(getAsBoolean(vData.get("isAllDay")));
        appointment.setDescription(getAsString(vData.get("description")));
        appointment.setTimeZone(getAsString(vData.get("timeZone")));
        appointment.setStartDateTime(getAsLong(vData.get("startDateTime")));
        appointment.setEndDateTime(getAsLong(vData.get("endDateTime")));
        appointment.setLocation(getAsString(vData.get("location")));
        appointment.setAttendees(getAsJsonArray(vData.get("attendees")));
        appointment.setEventType(getAsString(vData.get("eventType")));
        appointment.setCreator(getAsString(vData.get("creator")));
        appointment.setOrganizer(getAsString(vData.get("organizer")));
        appointment.setRoleType(getAsString(vData.get("roleType")));
        appointment.setAppointmentType(getAsString(vData.get("appointmentType")));
        appointment.setBuyerMsg(getAsString(vData.get("buyerMsg")));
        appointment.setSellerMsg(getAsString(vData.get("sellerMsg")));
        return appointment;
    }

    public static DOTask getTask(Value vData) {
        DOTask task = new DOTask();
        task.setTaskId(getAsString(vData.get("taskId")));
        task.setTid(getAsString(vData.get("tid")));
        task.setPid(getAsString(vData.get("pid")));
        task.setTaskName(getAsString(vData.get("taskName")));
        task.setTaskAssignee(getAsString(vData.get("taskAssignee")));
        task.setTaskAssignor(getAsString(vData.get("taskAssignor")));
        task.setTaskAssignDate(getAsLong(vData.get("taskAssignDate")));
        task.setTaskEndDate(getAsLong(vData.get("taskEndDate")));
        task.setTaskAction(getAsString(vData.get("taskAction")));
        task.setTaskComment(getAsString(vData.get("taskComment")));
        task.setTaskAssigneeComment(getAsString(vData.get("taskAssigneeComment")));
        task.setCreateEvent(getAsBoolean(vData.get("createEvent")));
        task.setCalendar(getAsString(vData.get("calendar")));
        task.setEventStartAt(getAsLong(vData.get("eventStartAt")));
        task.setParentTaskId(getAsString(vData.get("parentTaskId")));
        task.setCreatedAt(getAsLong(vData.get("createdAt")));
        task.setIsAllDay(getAsBoolean(vData.get("isAllDay")));
        task.setLocationLatitude(getAsDouble(vData.get("locationLatitude")));
        task.setLocationLongitude(getAsDouble(vData.get("locationLongitude")));
        task.setLocation(getAsString(vData.get("location")));
        task.setEventNote(getAsString(vData.get("eventNote")));
        task.setCreatedAt(getAsLong(vData.get("createdAt")));
        task.setUpdatedAt(getAsLong(vData.get("updatedAt")));

        return task;
    }

    public static DOTaskLabel getLabel(Value vData) {
        DOTaskLabel label = new DOTaskLabel();
        label.setLabel(getAsString(vData.get("label")));
        label.setColor(getAsString(vData.get("color")));

        return label;
    }

    public static DOStaffTaskLabel getstaffTaskLabel(Value vData) {
        DOStaffTaskLabel staffTaskLabel = new DOStaffTaskLabel();
        staffTaskLabel.setStaffId(getAsString(vData.get("staffId")));
        staffTaskLabel.setLabels(getAsJsonArray(vData.get("labels")));
        staffTaskLabel.setCreatedAt(getAsLong(vData.get("createdAt")));
        staffTaskLabel.setUpdatedAt(getAsLong(vData.get("updatedAt")));

        return staffTaskLabel;
    }
}
