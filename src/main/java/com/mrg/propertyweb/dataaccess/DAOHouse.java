/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.google.gson.Gson;
import com.mrg.propertyweb.dataaccess.util.DAOCommonDataUtil;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.DatabaseException;
import com.mrg.propertyweb.dataaccess.util.DAODataFillUtil;
import com.mrg.propertyweb.dataobject.DODistance;
import com.mrg.propertyweb.dataobject.DODocument;
import com.mrg.propertyweb.dataobject.DOHouse;
import com.mrg.propertyweb.dataobject.DOHouseFloor;
import com.mrg.propertyweb.dataobject.DOPredefinedDocument;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.filters.AdvancedFilterUtil;
import com.mrg.propertyweb.filters.FilterUtil;
import com.mrg.propertyweb.util.DataUtil;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.neo4j.driver.Value;
import org.neo4j.driver.Record;

/**
 *
 * @author Suranga
 */
public class DAOHouse implements IDAOHouse {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    IDbFactory dbFactory;
    Gson gson;

    DAOHouse(IDbFactory db) {
        dbFactory = db;
        gson = new Gson();
    }

    /**
     * House create
     *
     * @param userId
     * @param house
     * @param predefinedDocuments
     * @param noOfRooms
     * @param noOfBathrooms
     * @return id
     * @throws CustomException
     */
    @Override
    public String create(String userId, DOHouse house, ArrayList<DOPredefinedDocument> predefinedDocuments, int noOfRooms, int noOfBathrooms) throws CustomException {

        try {

            long currentTime = Instant.now().getEpochSecond();

            if (house.getAvailableAt() == 0) {
                house.setAvailableAt(currentTime);
            }

            String id = UUID.randomUUID().toString();

            Map<String, Object> params = new HashMap<>();
            params.put("pid", id);
            params.put("propertyId", house.getPropertyId());
            params.put("referencePid", house.getReferencePid());
            params.put("referencePropertyId", house.getReferencePropertyId());
            params.put("name", house.getName());
            params.put("addressAssessmentNo", house.getAddressAssessmentNo());
            params.put("addressStreetName", house.getAddressStreetName());
            params.put("addressTown", house.getAddressTown());
            params.put("description", house.getDescription());
            params.put("localAuthorityArea", house.getLocalAuthorityArea());
            params.put("houseAreaSqft", house.getHouseAreaSqft());
            params.put("landAreaPerch", house.getLandAreaPerch());
            params.put("houseDirection", house.getHouseDirection());
            params.put("noOfFloors", house.getNoOfFloors());
            params.put("noOfBedrooms", house.getNoOfBedrooms());
            params.put("noOfACs", house.getNoOfACs());
            params.put("noOfAttachedBathrooms", house.getNoOfAttachedBathrooms());
            params.put("noOfCommonBathrooms", house.getNoOfCommonBathrooms());
            params.put("noOfOtherRooms", house.getNoOfOtherRooms());
            params.put("noOfCoveredParkings", house.getNoOfCoveredParkings());
            params.put("noOfUnCoveredParkings", house.getNoOfUnCoveredParkings());
            params.put("furniture", house.getFurniture());
            params.put("inspectionPersonName", house.getInspectionPersonName());
            params.put("hotWater", house.getHotWater());
            params.put("electricity", house.getElectricity());
            params.put("condition", house.getCondition());
            params.put("petsAllowed", house.isPetsAllowed());
            params.put("petsAllowedCondition", house.getPetsAllowedCondition());
            params.put("solar", house.isSolar());
            params.put("solarType", house.getSolarType());
            params.put("solarPowerValue", house.getSolarPowerValue());
            params.put("keyIsAvailable", house.isKeyIsAvailable());
            params.put("accessRoad", house.getAccessRoad());
            params.put("roadWidth", house.getRoadWidth());
            params.put("application", house.getApplication());
            params.put("views", house.getViews());
            params.put("noOfRooms", noOfRooms);
            params.put("noOfBathrooms", noOfBathrooms);
            params.put("houseAtLandValue", house.isHouseAtLandValue());
            params.put("landAvailable", house.isLandAvailable());
            params.put("livingAndCommonAreas", gson.toJson(house.getLivingAndCommonAreas()));
            params.put("bedroomsAndBathrooms", gson.toJson(house.getBedroomsAndBathrooms()));
            params.put("kitchenAndDining", gson.toJson(house.getKitchenAndDining()));
            params.put("laundryAndStorage", gson.toJson(house.getLaundryAndStorage()));
            params.put("staffAndServiceQuarters", gson.toJson(house.getStaffAndServiceQuarters()));
            params.put("securityAndSafety", gson.toJson(house.getSecurityAndSafety()));
            params.put("utilityAndTechnology", gson.toJson(house.getUtilityAndTechnology()));
            params.put("additionalFeatures", gson.toJson(house.getAdditionalFeatures()));
            params.put("outdoorAndInfrastructure", gson.toJson(house.getOutdoorAndInfrastructure()));

            params.put("inspectionPersonContact", house.getInspectionPersonContact());
            params.put("inspectionInstruction", house.getInspectionInstruction());
            params.put("locationLatitude", house.getLocationLatitude());
            params.put("locationLongitude", house.getLocationLongitude());
            params.put("locationCity", house.getLocationCity());
            params.put("dsDivision", house.getDsDivision());
            params.put("province", house.getProvince());
            params.put("district", house.getDistrict());
            params.put("status", house.getStatus());
            params.put("promotionPlanStatus", DataUtil.STATUS_NEW);
            params.put("propertyClass", house.getPropertyClass());
            params.put("categories", house.getCategories());
            params.put("sellerId", house.getSellerId());
            params.put("rentAgentId", house.getRentAgentId());
            params.put("sellAgentId", house.getSellAgentId());
            params.put("ownership", house.getOwnership());
            params.put("owners", gson.toJson(house.getOwners()));
            params.put("note", house.getNote());
            params.put("previewImageUrl", house.getPreviewImageUrl());
            params.put("managementFee", house.getManagementFee());
            params.put("rentOrSell", house.getRentOrSell());
            params.put("exclusive", house.isExclusive());
            params.put("sameAsOwner", house.isSameAsOwner());
            params.put("isLocationCanShare", house.isIsLocationCanShare());
            params.put("commissionAgreementStatus", house.getCommissionAgreementStatus());
            params.put("caStatusType", house.getCaStatusType());
            params.put("propertyInspectionStatus", house.getPropertyInspectionStatus());
            params.put("propertyInspectionInformedMethod", house.getCommissionAgreementInformedMethod());
            params.put("propertyGrade", house.getPropertyGrade());
            params.put("promotionalTargetBudget", house.getPromotionalTargetBudget());
            params.put("promotionDeadline", house.getPromotionDeadline());
            params.put("data", gson.toJson(house.getData()));
            params.put("locationVerified", house.isLocationVerified());
            params.put("recommended", house.isRecommended());
            params.put("unaccompaniedViewingPermitted", house.isUnaccompaniedViewingPermitted());
            params.put("uniqueSellingProposition", house.getUniqueSellingProposition());
            params.put("technicalBrandedFeatures", house.getTechnicalBrandedFeatures());
            params.put("aestheticDesignFeatures", house.getAestheticDesignFeatures());
            params.put("inspectionArrangements", house.getInspectionArrangements());
            params.put("createdAt", currentTime);
            params.put("availableAt", house.getAvailableAt());
            params.put("createdBy", userId);
            params.put("yearOfConstruction", house.getYearOfConstruction());
            params.put("sourceType", house.getSourceType());
            params.put("sourceData", gson.toJson(house.getSourceData()));
            params.put("caRequired", house.isCaRequired());
            params.put("caType", house.getCaType());
            params.put("promotionUser", house.getPromotionUser());
            params.put("inspectionUser", house.getInspectionUser());
            params.put("promotionPlanCompleteStatus", false);

            String qString = "CREATE (h:House {"
                    + "pid:$pid, "
                    + "name:$name, "
                    + "addressAssessmentNo:$addressAssessmentNo,"
                    + "addressStreetName:$addressStreetName,"
                    + "addressTown:$addressTown,"
                    + "description:$description,"
                    + "localAuthorityArea:$localAuthorityArea,"
                    + "houseAreaSqft:$houseAreaSqft,"
                    + "landAreaPerch:$landAreaPerch,"
                    + "houseDirection:$houseDirection,"
                    + "noOfBedrooms:$noOfBedrooms,"
                    + "noOfFloors:$noOfFloors,"
                    + "noOfACs:$noOfACs,"
                    + "noOfAttachedBathrooms:$noOfAttachedBathrooms,"
                    + "noOfCommonBathrooms:$noOfCommonBathrooms,"
                    + "noOfOtherRooms:$noOfOtherRooms,"
                    + "petsAllowed:$petsAllowed,"
                    + "petsAllowedCondition:$petsAllowedCondition,"
                    + "solar:$solar,"
                    + "solarType:$solarType,"
                    + "solarPowerValue:$solarPowerValue,"
                    + "noOfCoveredParkings:$noOfCoveredParkings, "
                    + "noOfUnCoveredParkings:$noOfUnCoveredParkings, "
                    + "furniture:$furniture, "
                    + "inspectionPersonName:$inspectionPersonName, "
                    + "hotWater:$hotWater, "
                    + "electricity:$electricity, "
                    + "condition:$condition, "
                    + "accessRoad:$accessRoad, "
                    + "roadWidth:$roadWidth, "
                    + "application:$application, "
                    + "houseAtLandValue:$houseAtLandValue, "
                    + "landAvailable:$landAvailable, "
                    + "views:$views, "
                    + "yearOfConstruction:$yearOfConstruction, "
                    + "noOfRooms:$noOfRooms, "
                    + "noOfBathrooms:$noOfBathrooms, "
                    + "livingAndCommonAreas:$livingAndCommonAreas, "
                    + "bedroomsAndBathrooms:$bedroomsAndBathrooms, "
                    + "kitchenAndDining:$kitchenAndDining, "
                    + "laundryAndStorage:$laundryAndStorage, "
                    + "staffAndServiceQuarters:$staffAndServiceQuarters, "
                    + "securityAndSafety:$securityAndSafety, "
                    + "utilityAndTechnology:$utilityAndTechnology, "
                    + "additionalFeatures:$additionalFeatures, "
                    + "outdoorAndInfrastructure:$outdoorAndInfrastructure, "
                    + "inspectionPersonContact:$inspectionPersonContact, "
                    + "inspectionInstruction:$inspectionInstruction"
                    + "})"
                    + " -[:HAS_PROPERTY]->(p:Property  {"
                    + "pid:$pid, "
                    + "propertyId:$propertyId,"
                    + "referencePid:$referencePid,"
                    + "referencePropertyId:$referencePropertyId,"
                    + "locationLatitude:$locationLatitude, "
                    + "locationLongitude:$locationLongitude, "
                    + "locationCity:$locationCity, "
                    + "province:$province,"
                    + "district:$district,"
                    + "dsDivision:$dsDivision,"
                    + "status:$status, "
                    + "promotionPlanStatus:$promotionPlanStatus,"
                    + "propertyClass:$propertyClass, "
                    + "categories:$categories, "
                    + "sellerId:$sellerId, "
                    + "rentAgentId:$rentAgentId, "
                    + "sellAgentId:$sellAgentId, "
                    + "ownership:$ownership, "
                    + "owners:$owners, "
                    + "note:$note, "
                    + "previewImageUrl:$previewImageUrl, "
                    + "managementFee:$managementFee, "
                    + "rentOrSell:$rentOrSell, "
                    + "exclusive:$exclusive, "
                    + "sameAsOwner: $sameAsOwner,"
                    + "keyIsAvailable:$keyIsAvailable,"
                    + "isLocationCanShare: $isLocationCanShare,"
                    + "commissionAgreementStatus:$commissionAgreementStatus, "
                    + "caStatusType:$caStatusType, "
                    + "propertyInspectionStatus:$propertyInspectionStatus, "
                    + "propertyInspectionInformedMethod:$propertyInspectionInformedMethod, "
                    + "propertyGrade:$propertyGrade, "
                    + "promotionalTargetBudget:$promotionalTargetBudget, "
                    + "promotionDeadline:$promotionDeadline, "
                    + "data:$data, "
                    + "locationVerified:$locationVerified, "
                    + "recommended:$recommended, "
                    + "unaccompaniedViewingPermitted:$unaccompaniedViewingPermitted, "
                    + "uniqueSellingProposition:$uniqueSellingProposition, "
                    + "technicalBrandedFeatures:$technicalBrandedFeatures, "
                    + "aestheticDesignFeatures:$aestheticDesignFeatures, "
                    + "inspectionArrangements:$inspectionArrangements, "
                    + "sourceType:$sourceType,"
                    + "sourceData:$sourceData,"
                    + "caRequired:$caRequired,"
                    + "caType:$caType,"
                    + "availableAt:$availableAt, "
                    + "promotionUser:$promotionUser, "
                    + "inspectionUser:$inspectionUser, "
                    + "promotionPlanCompleteStatus:$promotionPlanCompleteStatus, "
                    + "createdAt:$createdAt, "
                    + "createdBy:$createdBy, "
                    + "updatedAt:0, "
                    + "deleted:false"
                    + "})";

            if ((house.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_SELL)) && house.getSellInformation() != null) {

                params.put("paymentStatusSI", house.getSellInformation().getPaymentStatus());
                params.put("deedStatusSI", house.getSellInformation().getDeedStatus());
                params.put("priceSI", house.getSellInformation().getPrice());
                params.put("includeManagementFeeSI", house.getSellInformation().isIncludeManagementFee());
                params.put("managementFeeSI", house.getSellInformation().getManagementFee());
                params.put("includingSinkingFundSI", house.getSellInformation().isIncludingSinkingFund());
                params.put("negotiableSI", house.getSellInformation().isNegotiable());
                params.put("sinkingFundSI", house.getSellInformation().getSinkingFund());
                params.put("managementFeeTypeSI", house.getSellInformation().getManagementFeeType());
                params.put("currencyTypeSI", house.getSellInformation().getCurrencyType());
                params.put("currencyValueSI", house.getSellInformation().getCurrencyValue());

                qString += " ,(p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(s:SellInformation  {"
                        + "paymentStatus:$paymentStatusSI,"
                        + "deedStatus:$deedStatusSI,"
                        + "price:$priceSI,"
                        + "includeManagementFee:$includeManagementFeeSI,"
                        + "managementFee:$managementFeeSI,"
                        + "negotiable:$negotiableSI,"
                        + "includingSinkingFund:$includingSinkingFundSI,"
                        + "sinkingFund:$sinkingFundSI,"
                        + "managementFeeType:$managementFeeTypeSI,"
                        + "currencyType:$currencyTypeSI,"
                        + "currencyValue:$currencyValueSI"
                        + "} )";
            }

            if ((house.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_RENT)) && house.getRentInformation() != null) {

                params.put("paymentStatusRI", house.getRentInformation().getPaymentStatus());
                params.put("onlyForeignersRI", house.getRentInformation().isOnlyForeigners());
                params.put("minimumTermMonthsRI", house.getRentInformation().getMinimumTermMonths());
                params.put("rentInAdvanceMonthRI", house.getRentInformation().getRentInAdvanceMonth());
                params.put("securityDepositRI", house.getRentInformation().getSecurityDeposit());
                params.put("securityDepositMonthsRI", house.getRentInformation().getSecurityDepositMonths());
                params.put("rentFeeRI", house.getRentInformation().getRentFee());
                params.put("invoiceFeeRI", house.getRentInformation().getInvoiceFee());
                params.put("includeManagementFeeRI", house.getRentInformation().isIncludeManagementFee());
                params.put("managementFeeRI", house.getRentInformation().getManagementFee());
                params.put("negotiableRI", house.getRentInformation().isNegotiable());
                params.put("includingSinkingFundRI", house.getRentInformation().isIncludingSinkingFund());
                params.put("sinkingFundRI", house.getRentInformation().getSinkingFund());
                params.put("managementFeeTypeFI", house.getRentInformation().getManagementFeeType());

                qString += " ,(p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(r:RentInformation  {"
                        + "paymentStatus:$paymentStatusRI, "
                        + "onlyForeigners:$onlyForeignersRI, "
                        + "minimumTermMonths:$minimumTermMonthsRI, "
                        + "rentInAdvanceMonth:$rentInAdvanceMonthRI, "
                        + "securityDeposit:$securityDepositRI, "
                        + "securityDepositMonths:$securityDepositMonthsRI,"
                        + "rentFee:$rentFeeRI, "
                        + "invoiceFee:$invoiceFeeRI,"
                        + "includeManagementFee:$includeManagementFeeRI, "
                        + "managementFee:$managementFeeRI, "
                        + "negotiable:$negotiableRI, "
                        + "includingSinkingFund:$includingSinkingFundRI, "
                        + "sinkingFund:$sinkingFundRI,"
                        + "managementFeeType:$managementFeeTypeFI"
                        + "} )";
            }
//            if (house.getSellerData() != null && !house.getSellerData().isEmpty()) {
//                for (DOSellerData seller : house.getSellerData()) {
//                    qString += ",(p) -[:" + DAOCommonDataUtil.R_SELLER_DATA + "]->(:Seller  {salutation:'" + seller.getSalutation() + "', name:'" + seller.getName() + "',  email:'" + seller.getEmail() + "',mobileNumber:" + seller.getMobileNumber() + "} )";
//                }
//            }
            if (!house.getSellerId().isEmpty()) {
                qString += "  WITH p,h MATCH (s:Seller {sellerId:'" + house.getSellerId() + "'}) CREATE (p)-[:" + DAOCommonDataUtil.R_SELLER + "]->(s)";
            }

            if (predefinedDocuments != null && !predefinedDocuments.isEmpty()) {
                for (int i = 0; i < predefinedDocuments.size(); i++) {
                    DOPredefinedDocument predefinedDocument = predefinedDocuments.get(i);
                    String preferedId = UUID.randomUUID().toString();
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_DOCUMENT + "]->(:Document {documentId:'" + preferedId + "', referenceId:'" + house.getPid() + "', remark:'', name:'" + predefinedDocument.getDocumentName() + "',description:'" + predefinedDocument.getDocumentDescription() + "',type:'" + predefinedDocument.getPropertyClass() + "_" + predefinedDocument.getTransactionType() + "',status:'" + DataUtil.STATUS_NEW + "',accepted: false ,received:false,predefined:true,sortIndex:" + i + ", createdAt : " + currentTime + ", updatedAt : 0}  )";
                }
            }

            if (house.getDocuments() != null && !house.getDocuments().isEmpty()) {
                for (DODocument document : house.getDocuments()) {
                    qString += " WITH h,p MATCH (dc:Document {documentId: '" + document.getDocumentId() + "'}) CREATE (h)-[:" + DAOCommonDataUtil.R_DOCUMENT + "]->(dc)";
                }
            }

            if (!house.getLandmarks().isEmpty()) {
                for (DODistance distance : house.getLandmarks()) {
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_LANDMARK + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!house.getTowns().isEmpty()) {
                for (DODistance distance : house.getTowns()) {
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_TOWN + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!house.getBusStops().isEmpty()) {
                for (DODistance distance : house.getBusStops()) {
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_BUS_STOP + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!house.getRailwayStations().isEmpty()) {
                for (DODistance distance : house.getRailwayStations()) {
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_RAILWAY_STATION + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!house.getMetroStations().isEmpty()) {
                for (DODistance distance : house.getMetroStations()) {
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_METRO_STATION + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }

            if (!house.getFloors().isEmpty()) {
                for (DOHouseFloor floor : house.getFloors()) {
                    if (floor.getOthers() == null) {
                        floor.setOthers("");
                    }
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_FLOOR + "]->(:HouseFloor  {name:'" + floor.getName() + "', ground:'" + floor.getGround() + "', noOfBedRooms:" + floor.getNoOfBedRooms() + ", noOfAttachedBathrooms:" + floor.getNoOfAttachedBathrooms() + ", noOfCommonBathrooms:" + floor.getNoOfCommonBathrooms() + ", noOfACs:" + floor.getNoOfACs() + ", others:'" + floor.getOthers() + "'} )";
                }
            }

            if (!house.getAttachedPhotos().isEmpty()) {
                for (DODocument attachedPhoto : house.getAttachedPhotos()) {
                    qString += " WITH h MATCH (ap:Document {documentId: '" + attachedPhoto.getDocumentId() + "'}) SET ap.sortIndex = " + attachedPhoto.getSortIndex() + " CREATE (h)-[:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]->(ap)";
                }
            }

            if (house.getAttachedVideos() != null && !house.getAttachedVideos().isEmpty()) {
                for (DODocument attachedVideo : house.getAttachedVideos()) {
                    qString += " WITH h MATCH (av:Document {documentId: '" + attachedVideo.getDocumentId() + "'}) SET av.sortIndex = " + attachedVideo.getSortIndex() + " CREATE (h)-[:" + DAOCommonDataUtil.R_ATTACHED_VIDEO + "]->(av)";
                }
            }

            final String queryString = qString;
            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });
            }

            return id;

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    /**
     * House update
     *
     * @param house
     * @param noOfRooms
     * @param noOfBathrooms
     * @param predefinedDocuments
     * @throws CustomException
     */
    @Override
    public void update(DOHouse house, int noOfRooms, int noOfBathrooms, ArrayList<DOPredefinedDocument> predefinedDocuments) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("pid", house.getPid());
            params.put("name", house.getName());
            params.put("propertyId", house.getPropertyId());
            params.put("referencePid", house.getReferencePid());
            params.put("referencePropertyId", house.getReferencePropertyId());
            params.put("addressAssessmentNo", house.getAddressAssessmentNo());
            params.put("addressStreetName", house.getAddressStreetName());
            params.put("addressTown", house.getAddressTown());
            params.put("description", house.getDescription());
            params.put("localAuthorityArea", house.getLocalAuthorityArea());
            params.put("houseAreaSqft", house.getHouseAreaSqft());
            params.put("landAreaPerch", house.getLandAreaPerch());
            params.put("houseDirection", house.getHouseDirection());
            params.put("noOfFloors", house.getNoOfFloors());
            params.put("noOfBedrooms", house.getNoOfBedrooms());
            params.put("noOfACs", house.getNoOfACs());
            params.put("noOfAttachedBathrooms", house.getNoOfAttachedBathrooms());
            params.put("noOfCommonBathrooms", house.getNoOfCommonBathrooms());
            params.put("noOfOtherRooms", house.getNoOfOtherRooms());
            params.put("noOfCoveredParkings", house.getNoOfCoveredParkings());
            params.put("noOfUnCoveredParkings", house.getNoOfUnCoveredParkings());
            params.put("furniture", house.getFurniture());
            params.put("inspectionPersonName", house.getInspectionPersonName());
            params.put("hotWater", house.getHotWater());
            params.put("electricity", house.getElectricity());
            params.put("condition", house.getCondition());
            params.put("petsAllowed", house.isPetsAllowed());
            params.put("petsAllowedCondition", house.getPetsAllowedCondition());
            params.put("solar", house.isSolar());
            params.put("solarType", house.getSolarType());
            params.put("solarPowerValue", house.getSolarPowerValue());
            params.put("keyIsAvailable", house.isKeyIsAvailable());
            params.put("accessRoad", house.getAccessRoad());
            params.put("roadWidth", house.getRoadWidth());
            params.put("application", house.getApplication());
            params.put("views", house.getViews());
            params.put("noOfRooms", noOfRooms);
            params.put("noOfBathrooms", noOfBathrooms);
            params.put("livingAndCommonAreas", gson.toJson(house.getLivingAndCommonAreas()));
            params.put("bedroomsAndBathrooms", gson.toJson(house.getBedroomsAndBathrooms()));
            params.put("kitchenAndDining", gson.toJson(house.getKitchenAndDining()));
            params.put("laundryAndStorage", gson.toJson(house.getLaundryAndStorage()));
            params.put("staffAndServiceQuarters", gson.toJson(house.getStaffAndServiceQuarters()));
            params.put("securityAndSafety", gson.toJson(house.getSecurityAndSafety()));
            params.put("utilityAndTechnology", gson.toJson(house.getUtilityAndTechnology()));
            params.put("additionalFeatures", gson.toJson(house.getAdditionalFeatures()));
            params.put("outdoorAndInfrastructure", gson.toJson(house.getOutdoorAndInfrastructure()));
            params.put("inspectionPersonName", house.getInspectionPersonName());
            params.put("inspectionInstruction", house.getInspectionInstruction());
            params.put("inspectionPersonContact", house.getInspectionPersonContact());
            params.put("sellerId", house.getSellerId());
            params.put("locationLatitude", house.getLocationLatitude());
            params.put("locationLongitude", house.getLocationLongitude());
            params.put("locationCity", house.getLocationCity());
            params.put("dsDivision", house.getDsDivision());
            params.put("province", house.getProvince());
            params.put("district", house.getDistrict());
            params.put("rentAgentId", house.getRentAgentId());
            params.put("sellAgentId", house.getSellAgentId());
            params.put("ownership", house.getOwnership());
            params.put("owners", gson.toJson(house.getOwners()));
            params.put("note", house.getNote());
            params.put("propertyClass", house.getPropertyClass());
            params.put("categories", house.getCategories());
            params.put("previewImageUrl", house.getPreviewImageUrl());
            params.put("managementFee", house.getManagementFee());
            params.put("rentOrSell", house.getRentOrSell());
            params.put("exclusive", house.isExclusive());
            params.put("sameAsOwner", house.isSameAsOwner());
            params.put("isLocationCanShare", house.isIsLocationCanShare());
            params.put("updatedAt", currentTime);
            params.put("commissionAgreementStatus", house.getCommissionAgreementStatus());
            params.put("caStatusType", house.getCaStatusType());
            params.put("propertyInspectionStatus", house.getPropertyInspectionStatus());
            params.put("propertyInspectionInformedMethod", house.getCommissionAgreementInformedMethod());
            params.put("propertyGrade", house.getPropertyGrade());
            params.put("promotionalTargetBudget", house.getPromotionalTargetBudget());
            params.put("promotionDeadline", house.getPromotionDeadline());
            params.put("yearOfConstruction", house.getYearOfConstruction());
            params.put("houseAtLandValue", house.isHouseAtLandValue());
            params.put("landAvailable", house.isLandAvailable());
            params.put("data", gson.toJson(house.getData()));
            params.put("locationVerified", house.isLocationVerified());
            params.put("recommended", house.isRecommended());
            params.put("unaccompaniedViewingPermitted", house.isUnaccompaniedViewingPermitted());
            params.put("uniqueSellingProposition", house.getUniqueSellingProposition());
            params.put("technicalBrandedFeatures", house.getTechnicalBrandedFeatures());
            params.put("aestheticDesignFeatures", house.getAestheticDesignFeatures());
            params.put("inspectionArrangements", house.getInspectionArrangements());
            params.put("availableAt", house.getAvailableAt());
            params.put("sourceType", house.getSourceType());
            params.put("sourceData", gson.toJson(house.getSourceData()));
            params.put("caRequired", house.isCaRequired());
            params.put("caType", house.getCaType());
            params.put("promotionUser", house.getPromotionUser());
            params.put("inspectionUser", house.getInspectionUser());
            params.put("promotionPlanCompleteStatus", house.isPromotionPlanCompleteStatus());
            String deleteQString = "MATCH (h:House {pid:$pid}) -[HAS_PROPERTY]-> (pr:Property) "
                    + "OPTIONAL MATCH (h) -[:" + DAOCommonDataUtil.R_LANDMARK + "]-(d1:Distance)"
                    + " OPTIONAL MATCH (h) -[:" + DAOCommonDataUtil.R_TOWN + "]->(d2:Distance)"
                    + " OPTIONAL MATCH (h) -[:" + DAOCommonDataUtil.R_BUS_STOP + "]->(d3:Distance)"
                    + " OPTIONAL MATCH (h) -[:" + DAOCommonDataUtil.R_RAILWAY_STATION + "]->(d4:Distance)"
                    + " OPTIONAL MATCH (h) -[:" + DAOCommonDataUtil.R_METRO_STATION + "]->(d5:Distance)"
                    + " OPTIONAL MATCH (h) -[:" + DAOCommonDataUtil.R_FLOOR + "]->(fl:HouseFloor)"
                    + " OPTIONAL MATCH (pr) -[r_s:" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller)"
                    + " OPTIONAL MATCH (h) -[r_ap:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]->(ap:Document)"
                    + " OPTIONAL MATCH (h) -[r_av:" + DAOCommonDataUtil.R_ATTACHED_VIDEO + "]->(av:Document)"
                    + " OPTIONAL MATCH (h) -[r_d:" + DAOCommonDataUtil.R_DOCUMENT + "]->(d:Document)"//(d:Document{predefined:false})"
                    + " OPTIONAL MATCH (pr) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(si:SellInformation)"
                    + " OPTIONAL MATCH (pr) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(r:RentInformation)"
                    + " DELETE r_ap,r_d,r_s,r_av "
                    + " DETACH DELETE  d1,d2,d3,d4,d5,fl,r,si";

            String qString = "MATCH (h:House {pid:$pid}), (p:Property {pid:$pid}) "
                    + "SET h.name = $name, "
                    + "h.addressAssessmentNo = $addressAssessmentNo, "
                    + "h.addressStreetName = $addressStreetName, "
                    + "h.addressTown = $addressTown, "
                    + "h.description = $description, "
                    + "h.localAuthorityArea = $localAuthorityArea, "
                    + "h.furniture = $furniture, "
                    + "h.houseAreaSqft = $houseAreaSqft, "
                    + "h.landAreaPerch = $landAreaPerch, "
                    + "h.houseDirection = $houseDirection, "
                    + "h.noOfBedrooms = $noOfBedrooms, "
                    + "h.noOfFloors = $noOfFloors, "
                    + "h.noOfCoveredParkings = $noOfCoveredParkings, "
                    + "h.noOfUnCoveredParkings = $noOfUnCoveredParkings, "
                    + "h.hotWater = $hotWater, "
                    + "h.electricity = $electricity, "
                    + "h.condition = $condition, "
                    + "h.accessRoad = $accessRoad, "
                    + "h.roadWidth = $roadWidth, "
                    + "h.application = $application, "
                    + "h.houseAtLandValue = $houseAtLandValue, "
                    + "h.landAvailable = $landAvailable, "
                    + "h.views = $views, "
                    + "h.yearOfConstruction = $yearOfConstruction, "
                    + "h.noOfRooms = $noOfRooms, "
                    + "h.noOfBathrooms = $noOfBathrooms, "
                    + "h.noOfACs = $noOfACs, "
                    + "h.noOfAttachedBathrooms = $noOfAttachedBathrooms, "
                    + "h.noOfCommonBathrooms = $noOfCommonBathrooms, "
                    + "h.noOfOtherRooms = $noOfOtherRooms, "
                    + "h.petsAllowed = $petsAllowed, "
                    + "h.petsAllowedCondition = $petsAllowedCondition, "
                    + "h.solar = $solar, "
                    + "h.solarType = $solarType, "
                    + "h.solarPowerValue = $solarPowerValue, "
                    + "h.livingAndCommonAreas = $livingAndCommonAreas, "
                    + "h.bedroomsAndBathrooms = $bedroomsAndBathrooms, "
                    + "h.kitchenAndDining = $kitchenAndDining, "
                    + "h.laundryAndStorage = $laundryAndStorage, "
                    + "h.staffAndServiceQuarters = $staffAndServiceQuarters, "
                    + "h.securityAndSafety = $securityAndSafety, "
                    + "h.utilityAndTechnology = $utilityAndTechnology, "
                    + "h.additionalFeatures = $additionalFeatures, "
                    + "h.outdoorAndInfrastructure = $outdoorAndInfrastructure, "
                    + "h.inspectionPersonName = $inspectionPersonName, "
                    + "h.inspectionInstruction = $inspectionInstruction, "
                    + "h.inspectionPersonContact = $inspectionPersonContact, "
                    + "p.sellerId = $sellerId, "
                    + "p.propertyId = $propertyId,"
                    + "p.referencePid = $referencePid,"
                    + "p.referencePropertyId = $referencePropertyId,"
                    + "p.locationLatitude = $locationLatitude, "
                    + "p.locationLongitude = $locationLongitude, "
                    + "p.locationCity = $locationCity, "
                    + "p.province = $province,"
                    + "p.district = $district,"
                    + "p.dsDivision = $dsDivision,"
                    + "p.rentAgentId = $rentAgentId, "
                    + "p.sellAgentId = $sellAgentId, "
                    + "p.ownership = $ownership, "
                    + "p.owners = $owners, "
                    + "p.note = $note, "
                    + "p.propertyClass = $propertyClass, "
                    + "p.categories = $categories,"
                    + "p.previewImageUrl = $previewImageUrl, "
                    + "p.managementFee = $managementFee, "
                    + "p.rentOrSell = $rentOrSell, "
                    + "p.exclusive = $exclusive, "
                    + "p.sameAsOwner = $sameAsOwner, "
                    + "p.keyIsAvailable = $keyIsAvailable, "
                    + "p.isLocationCanShare = $isLocationCanShare, "
                    + "p.commissionAgreementStatus = $commissionAgreementStatus, "
                    + "p.caStatusType = $caStatusType, "
                    + "p.propertyInspectionStatus = $propertyInspectionStatus, "
                    + "p.propertyInspectionInformedMethod = $propertyInspectionInformedMethod, "
                    + "p.propertyGrade = $propertyGrade, "
                    + "p.promotionalTargetBudget = $promotionalTargetBudget, "
                    + "p.promotionDeadline = $promotionDeadline, "
                    + "p.data = $data, "
                    + "p.locationVerified = $locationVerified, "
                    + "p.recommended = $recommended, "
                    + "p.unaccompaniedViewingPermitted = $unaccompaniedViewingPermitted, "
                    + "p.uniqueSellingProposition = $uniqueSellingProposition, "
                    + "p.technicalBrandedFeatures = $technicalBrandedFeatures, "
                    + "p.aestheticDesignFeatures = $aestheticDesignFeatures, "
                    + "p.inspectionArrangements = $inspectionArrangements, "
                    + "p.availableAt = $availableAt, "
                    + "p.promotionUser = $promotionUser, "
                    + "p.inspectionUser = $inspectionUser, "
                    + "p.promotionPlanCompleteStatus= $promotionPlanCompleteStatus, "
                    + "p.sourceType = $sourceType, "
                    + "p.sourceData = $sourceData, "
                    + "p.caRequired = $caRequired, "
                    + "p.caType = $caType, "
                    + "p.updatedAt = $updatedAt";

            if ((house.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_SELL)) && house.getSellInformation() != null) {
                params.put("paymentStatusSI", house.getSellInformation().getPaymentStatus());
                params.put("deedStatusSI", house.getSellInformation().getDeedStatus());
                params.put("priceSI", house.getSellInformation().getPrice());
                params.put("includeManagementFeeSI", house.getSellInformation().isIncludeManagementFee());
                params.put("managementFeeSI", house.getSellInformation().getManagementFee());
                params.put("includingSinkingFundSI", house.getSellInformation().isIncludingSinkingFund());
                params.put("negotiableSI", house.getSellInformation().isNegotiable());
                params.put("sinkingFundSI", house.getSellInformation().getSinkingFund());
                params.put("managementFeeTypeSI", house.getSellInformation().getManagementFeeType());
                params.put("currencyTypeSI", house.getSellInformation().getCurrencyType());
                params.put("currencyValueSI", house.getSellInformation().getCurrencyValue());

                qString += " CREATE (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(:SellInformation {"
                        + "paymentStatus:$paymentStatusSI,"
                        + "deedStatus:$deedStatusSI,"
                        + "price:$priceSI,"
                        + "includeManagementFee:$includeManagementFeeSI,"
                        + "managementFee:$managementFeeSI,"
                        + "negotiable:$negotiableSI,"
                        + "includingSinkingFund:$includingSinkingFundSI,"
                        + "sinkingFund:$sinkingFundSI,"
                        + "managementFeeType:$managementFeeTypeSI,"
                        + "currencyType:$currencyTypeSI,"
                        + "currencyValue:$currencyValueSI"
                        + "})";
            }

            if ((house.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_RENT)) && house.getRentInformation() != null) {
                params.put("paymentStatusRI", house.getRentInformation().getPaymentStatus());
                params.put("onlyForeignersRI", house.getRentInformation().isOnlyForeigners());
                params.put("minimumTermMonthsRI", house.getRentInformation().getMinimumTermMonths());
                params.put("rentInAdvanceMonthRI", house.getRentInformation().getRentInAdvanceMonth());
                params.put("securityDepositRI", house.getRentInformation().getSecurityDeposit());
                params.put("securityDepositMonthsRI", house.getRentInformation().getSecurityDepositMonths());
                params.put("rentFeeRI", house.getRentInformation().getRentFee());
                params.put("invoiceFeeRI", house.getRentInformation().getInvoiceFee());
                params.put("includeManagementFeeRI", house.getRentInformation().isIncludeManagementFee());
                params.put("managementFeeRI", house.getRentInformation().getManagementFee());
                params.put("negotiableRI", house.getRentInformation().isNegotiable());
                params.put("includingSinkingFundRI", house.getRentInformation().isIncludingSinkingFund());
                params.put("sinkingFundRI", house.getRentInformation().getSinkingFund());
                params.put("managementFeeTypeFI", house.getRentInformation().getManagementFeeType());

                qString += " CREATE (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(:RentInformation {"
                        + "paymentStatus:$paymentStatusRI, "
                        + "onlyForeigners:$onlyForeignersRI, "
                        + "minimumTermMonths:$minimumTermMonthsRI, "
                        + "rentInAdvanceMonth:$rentInAdvanceMonthRI, "
                        + "securityDeposit:$securityDepositRI, "
                        + "securityDepositMonths:$securityDepositMonthsRI,"
                        + "rentFee:$rentFeeRI, "
                        + "invoiceFee:$invoiceFeeRI,"
                        + "includeManagementFee:$includeManagementFeeRI, "
                        + "managementFee:$managementFeeRI, "
                        + "negotiable:$negotiableRI, "
                        + "includingSinkingFund:$includingSinkingFundRI, "
                        + "sinkingFund:$sinkingFundRI,"
                        + "managementFeeType:$managementFeeTypeFI"
                        + "})";
            }

            if (!house.getSellerId().isEmpty()) {
                qString += "  WITH p,h MATCH (s:Seller {sellerId:'" + house.getSellerId() + "'}) CREATE (p)-[:" + DAOCommonDataUtil.R_SELLER + "]->(s)";
            }

            if (!house.getLandmarks().isEmpty()) {
                for (DODistance distance : house.getLandmarks()) {
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_LANDMARK + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!house.getTowns().isEmpty()) {
                for (DODistance distance : house.getTowns()) {
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_TOWN + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!house.getBusStops().isEmpty()) {
                for (DODistance distance : house.getBusStops()) {
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_BUS_STOP + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!house.getRailwayStations().isEmpty()) {
                for (DODistance distance : house.getRailwayStations()) {
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_RAILWAY_STATION + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!house.getMetroStations().isEmpty()) {
                for (DODistance distance : house.getMetroStations()) {
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_METRO_STATION + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }

            if (!house.getFloors().isEmpty()) {
                for (DOHouseFloor floor : house.getFloors()) {
                    if (floor.getOthers() == null) {
                        floor.setOthers("");
                    }
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_FLOOR + "]->(:HouseFloor  {name:'" + floor.getName() + "', ground:'" + floor.getGround() + "', noOfBedRooms:" + floor.getNoOfBedRooms() + ", noOfAttachedBathrooms:" + floor.getNoOfAttachedBathrooms() + ", noOfCommonBathrooms:" + floor.getNoOfCommonBathrooms() + ", noOfACs:" + floor.getNoOfACs() + ", others:'" + floor.getOthers() + "'} )";
                }
            }
            if (predefinedDocuments != null && !predefinedDocuments.isEmpty()) {
                Set<String> existingDoc = new HashSet<>();
                if (house.getDocuments() != null) {
                    System.out.println(house.getDocuments());
                    for (int i = 0; i < house.getDocuments().size(); i++) {
                        DODocument doc = house.getDocuments().get(i);
                        existingDoc.add(doc.getName());
                    }
                }

                for (int i = 0; i < predefinedDocuments.size(); i++) {
                    DOPredefinedDocument predefinedDocument = predefinedDocuments.get(i);
                    if (!existingDoc.contains(predefinedDocument.getDocumentName())) {
                        String preferedId = UUID.randomUUID().toString();
                        qString += ",(h) -[:" + DAOCommonDataUtil.R_DOCUMENT + "]->(:Document {documentId:'" + preferedId + "', referenceId:'" + house.getPid() + "', remark:'', name:'" + predefinedDocument.getDocumentName() + "',description:'" + predefinedDocument.getDocumentDescription() + "',type:'" + predefinedDocument.getPropertyClass() + "_" + predefinedDocument.getTransactionType() + "',status:'" + DataUtil.STATUS_NEW + "',accepted: false ,received:false,predefined:true,sortIndex:" + i + ", createdAt : " + currentTime + ", updatedAt : 0}  )";
                    }
                }

            }

            if (!house.getDocuments().isEmpty()) {
                for (DODocument document : house.getDocuments()) {
                    qString += " WITH h MATCH (dc:Document {documentId: '" + document.getDocumentId() + "'}) SET dc.referenceId = '" + document.getReferenceId() + "', dc.remark = '" + document.getRemark() + "', dc.name = '" + document.getName() + "',dc.description = '" + document.getDescription() + "',dc.type = '" + document.getType() + "' ,dc.sortIndex = " + document.getSortIndex() + ", dc.updatedAt = " + currentTime + " CREATE (h)-[:" + DAOCommonDataUtil.R_DOCUMENT + "]->(dc) ";
                }
            }

            if (!house.getAttachedPhotos().isEmpty()) {
                for (DODocument attachedPhoto : house.getAttachedPhotos()) {
                    qString += " WITH h MATCH (ap:Document {documentId: '" + attachedPhoto.getDocumentId() + "'}) SET ap.sortIndex = " + attachedPhoto.getSortIndex() + " CREATE (h)-[:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]->(ap)";
                }
            }
            if (house.getAttachedVideos() != null && !house.getAttachedVideos().isEmpty()) {
                for (DODocument attachedVideo : house.getAttachedVideos()) {
                    qString += " WITH h MATCH (av:Document {documentId: '" + attachedVideo.getDocumentId() + "'}) SET av.sortIndex = " + attachedVideo.getSortIndex() + " CREATE (h)-[:" + DAOCommonDataUtil.R_ATTACHED_VIDEO + "]->(av)";
                }
            }
            final String queryString = qString;
            System.out.println(deleteQString);
            try (Session session = dbFactory.getSession()) {

                session.executeWrite(tx -> {
                    tx.run(deleteQString, params);
                    return null;
                });

                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });

            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    /**
     * House details get
     *
     * @param pid
     * @return House details
     * @throws CustomException
     */
    @Override
    public DOHouse get(String pid) throws CustomException {
        try {
            String queryString = "MATCH (h:House )-[HAS_PROPERTY]-> (p:Property) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller)  OPTIONAL MATCH (sa:Agent {agentId: p.sellAgentId}) OPTIONAL MATCH (ra:Agent {agentId: p.rentAgentId}) WITH h,p,s,sa,ra WHERE h.pid = '" + pid + "' RETURN h,p,s,sa,ra ";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOHouse house = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Record record = result.next();

                        Value propertyValue = record.get("p");
                        Value houseValue = record.get("h");
                        Value sellerValue = record.get("s");
                        Value sellAgentValue = record.get("sa");
                        Value rentAgentValue = record.get("ra");
                        house = DAODataFillUtil.getHouse(houseValue, propertyValue);
                        if (!sellerValue.isNull()) {
                            house.setSellerName(sellerValue.get("fullName").asString());
                            house.setSellerType(sellerValue.get("type").asString());
                            house.setSellerMobile(sellerValue.get("primaryContactNumber").asString());
                            house.setSellerSalutation(sellerValue.get("salutation").asString());
                        }
                        if (!sellAgentValue.isNull()) {
                            house.setSellAgentName(sellAgentValue.get("fullName").asString());
                            house.setSellAgentSalutation(sellAgentValue.get("salutation").asString());
                            house.setSellAgentMobile(sellAgentValue.get("mobileNumber").asString());
                        }

                        if (!rentAgentValue.isNull()) {
                            house.setRentAgentName(rentAgentValue.get("fullName").asString());
                            house.setRentAgentSalutation(rentAgentValue.get("salutation").asString());
                            house.setRentAgetMobile(rentAgentValue.get("mobileNumber").asString());
                        }

                        break;
                    }
                    if (house != null) {
                        String landmarkQueryString = "MATCH (h:House {pid: '" + house.getPid() + "'}) -[:" + DAOCommonDataUtil.R_LANDMARK + "]-(d:Distance) RETURN d ORDER BY d.name";
                        result = (Result) tx.run(landmarkQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            house.getLandmarks().add(DAODataFillUtil.getDistance(vData));
                        }

                        String townQueryString = "MATCH (ap:House {pid: '" + house.getPid() + "'}) -[:" + DAOCommonDataUtil.R_TOWN + "]-(d:Distance) RETURN d ORDER BY d.name";
                        result = (Result) tx.run(townQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            house.getTowns().add(DAODataFillUtil.getDistance(vData));
                        }

                        String busStopQueryString = "MATCH (ap:House {pid: '" + house.getPid() + "'}) -[:" + DAOCommonDataUtil.R_BUS_STOP + "]-(d:Distance) RETURN d ORDER BY d.name";
                        result = (Result) tx.run(busStopQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            house.getBusStops().add(DAODataFillUtil.getDistance(vData));
                        }

                        String railwayStationQueryString = "MATCH (ap:House {pid: '" + house.getPid() + "'}) -[:" + DAOCommonDataUtil.R_RAILWAY_STATION + "]-(d:Distance) RETURN d ORDER BY d.name";
                        result = (Result) tx.run(railwayStationQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            house.getRailwayStations().add(DAODataFillUtil.getDistance(vData));
                        }

                        String metroStationQueryString = "MATCH (ap:House {pid: '" + house.getPid() + "'}) -[:" + DAOCommonDataUtil.R_METRO_STATION + "]-(d:Distance) RETURN d ORDER BY d.name";
                        result = (Result) tx.run(metroStationQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            house.getMetroStations().add(DAODataFillUtil.getDistance(vData));
                        }

                        String documentQueryString = "MATCH (h:House {pid:'" + house.getPid() + "'}) -[:" + DAOCommonDataUtil.R_DOCUMENT + "]-(d:Document) RETURN d ORDER BY d.sortIndex";
                        result = (Result) tx.run(documentQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            house.getDocuments().add(DAODataFillUtil.getDocument(vData));
                        }

                        String floorQueryString = "MATCH (h:House {pid:'" + house.getPid() + "'}) -[:" + DAOCommonDataUtil.R_FLOOR + "]-(hf:HouseFloor) RETURN hf ";
                        result = (Result) tx.run(floorQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            house.getFloors().add(DAODataFillUtil.getHouseFloor(vData));
                        }

                        String attachPhotosQueryString = "MATCH (h:House {pid:'" + house.getPid() + "'}) -[:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]-(d:Document) RETURN d order by d.sortIndex";
                        result = (Result) tx.run(attachPhotosQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            house.getAttachedPhotos().add(DAODataFillUtil.getDocument(vData));
                        }

                        String attachVideosQueryString = "MATCH (h:House {pid:'" + house.getPid() + "'}) -[:" + DAOCommonDataUtil.R_ATTACHED_VIDEO + "]-(d:Document) RETURN d order by d.sortIndex";
                        result = (Result) tx.run(attachVideosQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            house.getAttachedVideos().add(DAODataFillUtil.getDocument(vData));
                        }

                        if (house.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_RENT)) {
                            String rentQueryString = "MATCH (p:Property {pid:'" + house.getPid() + "'}) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(r:RentInformation) RETURN r";
                            result = (Result) tx.run(rentQueryString);
                            while (result.hasNext()) {
                                Value vData = result.next().fields().get(0).value();
                                house.setRentInformation(DAODataFillUtil.getRentInformation(vData));
                            }
                        }

                        if (house.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_SELL)) {
                            String sellQueryString = "MATCH (p:Property {pid:'" + house.getPid() + "'}) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(s:SellInformation) RETURN s";
                            result = (Result) tx.run(sellQueryString);
                            while (result.hasNext()) {
                                Value vData = result.next().fields().get(0).value();
                                house.setSellInformation(DAODataFillUtil.getSellInformation(vData));
                            }
                        }

                    }
                    return house;
                });
            }
        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    /**
     * House delete
     *
     * @param pid
     * @return deleted or not
     * @throws CustomException
     */
    @Override
    public boolean delete(String pid) throws CustomException {
        boolean isDeleted = false;
        try {
            String queryString = "MATCH (a:Property {pid:'" + pid + "'}) SET a.deleted = true RETURN a";
            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString);
                    return null;
                });
            }
            isDeleted = true;

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
        return isDeleted;
    }

    /**
     * House is exists by pid
     *
     *
     * @param pid
     * @return isExist or not
     * @throws CustomException
     */
    @Override
    public boolean isExistsById(String pid) throws CustomException {
        try {
            String queryString = "MATCH (p:Property ) WHERE p.deleted = false and  p.pid = '" + pid + "' RETURN p";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        return true;
                    }
                    return false;
                });
            }
        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    /**
     * House list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return House list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOHouse> list(int skip, int limit, List<DOPropertyFilter> filterData,
            ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        try {

            String label = "House";
            String queryString = "MATCH (h:" + label + ")-[HAS_PROPERTY]-> (p:Property) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(ri:RentInformation) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(si:SellInformation) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) OPTIONAL MATCH (sa:Agent {agentId: p.sellAgentId}) OPTIONAL MATCH (ra:Agent {agentId: p.rentAgentId}) WITH h,p,ri,si,s,sa,ra,s.fullName as sellerName,ra.fullName as rentAgentName,sa.fullName as sellAgentName,p.createdBy as createdBy WHERE p.deleted = false ";

            String[] values = {"h", "p", "ri", "si", "s", "sa", "ra"};
            String[] optional = {"sellerName", "rentAgentName", "sellAgentName", "createdBy"};
            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause(values, optional, (ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }
            queryString = queryString + " RETURN h,p,ri,si,s,sa,ra ";

            String odrStr = "";
            if (orderFields != null && !orderFields.isEmpty()) {
                odrStr += FilterUtil.generateOrderClause(orderFields, values, optional);
                odrStr = " ORDER BY " + odrStr;
            } else {
                queryString = queryString + "ORDER BY h.pid";
                if (isDescending) {
                    queryString += " DESC";
                }
            }
            queryString = queryString + odrStr + " SKIP " + skip + " LIMIT " + limit;

            logger.debug("--------------------------query-----------------------------------------");
            logger.debug(queryString);
            logger.debug("---------------------------------------------------------------------------");

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOHouse> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {
                    DOHouse house;

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Record record = result.next();

                        Value propertyValue = record.get("p");
                        Value houseValue = record.get("h");
                        Value rentInformation = record.get("ri");
                        Value sellInformation = record.get("si");
                        Value sellerValue = record.get("s");
                        Value sellAgentValue = record.get("sa");
                        Value rentAgentValue = record.get("ra");
                        house = DAODataFillUtil.getHouse(houseValue, propertyValue);
                        if (!sellerValue.isNull()) {
                            house.setSellerName(sellerValue.get("fullName").asString());
                            house.setSellerType(sellerValue.get("type").asString());
                            house.setSellerMobile(sellerValue.get("primaryContactNumber").asString());
                            house.setSellerSalutation(sellerValue.get("salutation").asString());
                        }
                        if (!sellAgentValue.isNull()) {
                            house.setSellAgentName(sellAgentValue.get("fullName").asString());
                            house.setSellAgentSalutation(sellAgentValue.get("salutation").asString());
                            house.setSellAgentMobile(sellAgentValue.get("mobileNumber").asString());
                        }
                        if (!rentAgentValue.isNull()) {
                            house.setRentAgentName(rentAgentValue.get("fullName").asString());
                            house.setRentAgentSalutation(rentAgentValue.get("salutation").asString());
                            house.setRentAgetMobile(rentAgentValue.get("mobileNumber").asString());
                        }
                        if (!rentInformation.isNull()) {
                            house.setRentInformation(DAODataFillUtil.getRentInformation(rentInformation));
                        }
                        if (!sellInformation.isNull()) {
                            house.setSellInformation(DAODataFillUtil.getSellInformation(sellInformation));
                        }
                        list.add(house);
                    }
                    return list;
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    /**
     * House count
     *
     * @param filterData
     * @return House count
     * @throws CustomException
     */
    @Override
    public int count(List<DOPropertyFilter> filterData) throws CustomException {

        try {

            String whereClause = "";
            String label = "House";
            String queryString = "MATCH (h:" + label + ")-[HAS_PROPERTY]-> (p:Property) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(ri:RentInformation) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(si:SellInformation) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) WITH h,p,ri,si,s,s.fullName as sellerName,p.createdBy as createdBy WHERE p.deleted = false ";

            String[] values = {"h", "p", "ri", "si", "s"};
            String[] optional = {"sellerName", "createdBy"};
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause(values, optional, (ArrayList<DOPropertyFilter>) filterData);
            }

            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }

            queryString = queryString + " RETURN count(h) as count ";

            try (Session session = dbFactory.getSession()) {

                final String sql = queryString;
                return session.executeRead(tx -> {
                    int count = 0;
                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        count = vData.asInt();
                        break;
                    }
                    return count;
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }

    }

    @Override
    public ArrayList<DOHouse> advancedFilterList(int skip, int limit, List<DOPropertyFilter> filterData,
            ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        try {

            String label = "House";
            String queryString = "MATCH (h:" + label + ")-[HAS_PROPERTY]-> (p:Property) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(ri:RentInformation) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(si:SellInformation) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) OPTIONAL MATCH (sa:Agent {agentId: p.sellAgentId}) OPTIONAL MATCH (ra:Agent {agentId: p.rentAgentId}) WITH h,p,ri,si,s,sa,ra WHERE p.deleted = false ";

            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = AdvancedFilterUtil.generateWhereClause((ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }
            queryString = queryString + " RETURN h,p,ri,si,s,sa,ra ";

            if (orderFields != null && !orderFields.isEmpty()) {
                String orderStr = String.join(",", orderFields);
                queryString = queryString + "ORDER BY " + orderStr;
                if (isDescending) {
                    queryString += " DESC";
                }
            } else {
                queryString = queryString + "ORDER BY h.pid";
                if (isDescending) {
                    queryString += " DESC";
                }
            }

            queryString = queryString + " SKIP " + skip + " LIMIT " + limit;

            logger.debug("--------------------------query-----------------------------------------");
            logger.debug(queryString);
            logger.debug("---------------------------------------------------------------------------");

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOHouse> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {
                    DOHouse house;

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Record record = result.next();

                        Value propertyValue = record.get("p");
                        Value houseValue = record.get("h");
                        Value rentInformation = record.get("ri");
                        Value sellInformation = record.get("si");
                        Value sellerValue = record.get("s");
                        Value sellAgentValue = record.get("sa");
                        Value rentAgentValue = record.get("ra");
                        house = DAODataFillUtil.getHouse(houseValue, propertyValue);
                        if (!sellerValue.isNull()) {
                            house.setSellerName(sellerValue.get("fullName").asString());
                            house.setSellerType(sellerValue.get("type").asString());
                            house.setSellerMobile(sellerValue.get("primaryContactNumber").asString());
                            house.setSellerSalutation(sellerValue.get("salutation").asString());
                        }
                        if (!sellAgentValue.isNull()) {
                            house.setSellAgentName(sellAgentValue.get("fullName").asString());
                            house.setSellAgentSalutation(sellAgentValue.get("salutation").asString());
                            house.setSellAgentMobile(sellAgentValue.get("mobileNumber").asString());
                        }
                        if (!rentAgentValue.isNull()) {
                            house.setRentAgentName(rentAgentValue.get("fullName").asString());
                            house.setRentAgentSalutation(rentAgentValue.get("salutation").asString());
                            house.setRentAgetMobile(rentAgentValue.get("mobileNumber").asString());
                        }
                        if (!rentInformation.isNull()) {
                            house.setRentInformation(DAODataFillUtil.getRentInformation(rentInformation));
                        }
                        if (!sellInformation.isNull()) {
                            house.setSellInformation(DAODataFillUtil.getSellInformation(sellInformation));
                        }
                        list.add(house);
                    }
                    return list;
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public int advancedFilterCount(List<DOPropertyFilter> filterData) throws CustomException {

        try {

            String whereClause = "";
            String label = "House";
            String queryString = "MATCH (h:" + label + ")-[HAS_PROPERTY]-> (p:Property) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(ri:RentInformation) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(si:SellInformation) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) WITH h,p,ri,si,s WHERE p.deleted = false ";

            if (filterData != null && !filterData.isEmpty()) {
                whereClause = AdvancedFilterUtil.generateWhereClause((ArrayList<DOPropertyFilter>) filterData);
            }

            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }

            queryString = queryString + " RETURN count(h) as count ";

            try (Session session = dbFactory.getSession()) {

                final String sql = queryString;
                return session.executeRead(tx -> {
                    int count = 0;
                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        count = vData.asInt();
                        break;
                    }
                    return count;
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }

    }

    @Override
    public void updateReference(DOHouse house) throws CustomException {
        try {

            Map<String, Object> params = new HashMap<>();
            params.put("pid", house.getPid());
            params.put("referencePid", house.getReferencePid());
            params.put("referencePropertyId", house.getReferencePropertyId());

            String qString = "MATCH (p:Property {pid:$pid}) "
                    + "SET p.referencePid = $referencePid,"
                    + "p.referencePropertyId = $referencePropertyId";

            final String queryString = qString;
            try (Session session = dbFactory.getSession()) {

                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });

            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

}
