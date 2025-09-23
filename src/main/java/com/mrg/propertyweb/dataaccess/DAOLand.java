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
import com.mrg.propertyweb.dataobject.DOLand;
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
public class DAOLand implements IDAOLand {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    IDbFactory dbFactory;
    Gson gson;

    DAOLand(IDbFactory db) {
        dbFactory = db;
        gson = new Gson();
    }

    /**
     * Land create
     *
     * @param userId
     * @param land
     * @param predefinedDocuments
     * @return id
     * @throws CustomException
     */
    @Override
    public String create(String userId, DOLand land, ArrayList<DOPredefinedDocument> predefinedDocuments) throws CustomException {

        try {

            long currentTime = Instant.now().getEpochSecond();

            if (land.getAvailableAt() == 0) {
                land.setAvailableAt(currentTime);
            }

            String id = UUID.randomUUID().toString();

            Map<String, Object> params = new HashMap<>();
            params.put("pid", id);
            params.put("propertyId", land.getPropertyId());
            params.put("referencePid", land.getReferencePid());
            params.put("referencePropertyId", land.getReferencePropertyId());
            params.put("name", land.getName());
            params.put("addressAssessmentNo", land.getAddressAssessmentNo());
            params.put("addressStreetName", land.getAddressStreetName());
            params.put("addressTown", land.getAddressTown());
            params.put("description", land.getDescription());
            params.put("localAuthorityArea", land.getLocalAuthorityArea());
            params.put("approvedSurveyPlan", land.isApprovedSurveyPlan());
            params.put("approvedDate", land.getApprovedDate());
            params.put("landAreaPerch", land.getLandAreaPerch());
            params.put("direction", land.getDirection());
            params.put("landShape", land.getLandShape());
            params.put("soilCondition", land.getSoilCondition());
            params.put("accessRoad", land.getAccessRoad());
            params.put("roadWidth", land.getRoadWidth());
            params.put("application", land.getApplication());
            params.put("mainRoadFacing", land.isMainRoadFacing());
            params.put("neighbourhood", land.getNeighbourhood());
            params.put("noiseAndPopulation", land.getNoiseAndPopulation());
            params.put("level", land.getLevel());
            params.put("levelDifference", land.getLevelDifference());
            params.put("floodRisk", land.isFloodRisk());
            params.put("views", land.getViews());
            params.put("boundaries", gson.toJson(land.getBoundaries()));
            params.put("comment", land.getComment());
            params.put("utilitiesAndInfrastructure", gson.toJson(land.getUtilitiesAndInfrastructure()));
            params.put("inspectionPersonName", land.getInspectionPersonName());
            params.put("inspectionPersonContact", land.getInspectionPersonContact());
            params.put("inspectionInstruction", land.getInspectionInstruction());
            params.put("locationLatitude", land.getLocationLatitude());
            params.put("locationLongitude", land.getLocationLongitude());
            params.put("locationCity", land.getLocationCity());
            params.put("dsDivision", land.getDsDivision());
            params.put("province", land.getProvince());
            params.put("district", land.getDistrict());
            params.put("status", land.getStatus());
            params.put("promotionPlanStatus", DataUtil.STATUS_NEW);
            params.put("propertyClass", land.getPropertyClass());
            params.put("categories", land.getCategories());
            params.put("sellerId", land.getSellerId());
            params.put("rentAgentId", land.getRentAgentId());
            params.put("sellAgentId", land.getSellAgentId());
            params.put("ownership", land.getOwnership());
            params.put("owners", gson.toJson(land.getOwners()));
            params.put("note", land.getNote());
            params.put("previewImageUrl", land.getPreviewImageUrl());
            params.put("managementFee", land.getManagementFee());
            params.put("rentOrSell", land.getRentOrSell());
            params.put("exclusive", land.isExclusive());
            params.put("sameAsOwner", land.isSameAsOwner());
            params.put("isLocationCanShare", land.isIsLocationCanShare());
            params.put("availableAt", land.getAvailableAt());
            params.put("createdAt", currentTime);
            params.put("createdBy", userId);
            params.put("permittedUse", land.getPermittedUse());
            params.put("roadFrontage", land.getRoadFrontage());
            params.put("pricePerPerch", land.getPricePerPerch());
            params.put("totalValue", land.getTotalValue());
            params.put("houseAtLandValue", land.isHouseAtLandValue());
            params.put("houseAvailable", land.isHouseAvailable());
            params.put("commissionAgreementStatus", land.getCommissionAgreementStatus());
            params.put("caStatusType", land.getCaStatusType());
            params.put("propertyInspectionStatus", land.getPropertyInspectionStatus());
            params.put("propertyInspectionInformedMethod", land.getCommissionAgreementInformedMethod());
            params.put("propertyGrade", land.getPropertyGrade());
            params.put("promotionalTargetBudget", land.getPromotionalTargetBudget());
            params.put("promotionDeadline", land.getPromotionDeadline());
            params.put("data", gson.toJson(land.getData()));
            params.put("locationVerified", land.isLocationVerified());
            params.put("recommended", land.isRecommended());
            params.put("unaccompaniedViewingPermitted", land.isUnaccompaniedViewingPermitted());
            params.put("uniqueSellingProposition", land.getUniqueSellingProposition());
            params.put("technicalBrandedFeatures", land.getTechnicalBrandedFeatures());
            params.put("aestheticDesignFeatures", land.getAestheticDesignFeatures());
            params.put("inspectionArrangements", land.getInspectionArrangements());
            params.put("sourceType", land.getSourceType());
            params.put("sourceData", gson.toJson(land.getSourceData()));
            params.put("keyIsAvailable", land.isKeyIsAvailable());
            params.put("caRequired", land.isCaRequired());
            params.put("caType", land.getCaType());
            params.put("promotionUser", land.getPromotionUser());
            params.put("inspectionUser", land.getInspectionUser());
            params.put("promotionPlanCompleteStatus", false);

            String qString = "CREATE (l:Land {"
                    + "pid:$pid, "
                    + "name:$name, "
                    + "addressAssessmentNo:$addressAssessmentNo,"
                    + "addressStreetName:$addressStreetName,"
                    + "addressTown:$addressTown,"
                    + "description:$description, "
                    + "localAuthorityArea:$localAuthorityArea, "
                    + "approvedSurveyPlan:$approvedSurveyPlan, "
                    + "approvedDate:$approvedDate, "
                    + "landAreaPerch:$landAreaPerch, "
                    + "direction:$direction, "
                    + "landShape:$landShape, "
                    + "soilCondition:$soilCondition, "
                    + "accessRoad:$accessRoad, "
                    + "roadWidth:$roadWidth, "
                    + "application:$application, "
                    + "mainRoadFacing:$mainRoadFacing, "
                    + "neighbourhood:$neighbourhood, "
                    + "noiseAndPopulation:$noiseAndPopulation, "
                    + "level:$level, "
                    + "levelDifference:$levelDifference, "
                    + "floodRisk:$floodRisk, "
                    + "views:$views, "
                    + "boundaries:$boundaries, "
                    + "comment:$comment, "
                    + "permittedUse:$permittedUse, "
                    + "roadFrontage:$roadFrontage, "
                    + "pricePerPerch:$pricePerPerch, "
                    + "totalValue:$totalValue, "
                    + "houseAtLandValue:$houseAtLandValue, "
                    + "houseAvailable:$houseAvailable, "
                    + "utilitiesAndInfrastructure:$utilitiesAndInfrastructure, "
                    + "inspectionPersonName:$inspectionPersonName, "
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
                    + "caType:$caType, "
                    + "availableAt:$availableAt, "
                    + "promotionUser:$promotionUser, "
                    + "inspectionUser:$inspectionUser, "
                    + "promotionPlanCompleteStatus:$promotionPlanCompleteStatus, "
                    + "createdAt:$createdAt, "
                    + "createdBy:$createdBy, "
                    + "updatedAt:0, "
                    + "deleted:false"
                    + "})";

            if ((land.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_SELL)) && land.getSellInformation() != null) {

                params.put("paymentStatusSI", land.getSellInformation().getPaymentStatus());
                params.put("deedStatusSI", land.getSellInformation().getDeedStatus());
                params.put("priceSI", land.getSellInformation().getPrice());
                params.put("includeManagementFeeSI", land.getSellInformation().isIncludeManagementFee());
                params.put("managementFeeSI", land.getSellInformation().getManagementFee());
                params.put("includingSinkingFundSI", land.getSellInformation().isIncludingSinkingFund());
                params.put("negotiableSI", land.getSellInformation().isNegotiable());
                params.put("sinkingFundSI", land.getSellInformation().getSinkingFund());
                params.put("managementFeeTypeSI", land.getSellInformation().getManagementFeeType());
                params.put("currencyTypeSI", land.getSellInformation().getCurrencyType());
                params.put("currencyValueSI", land.getSellInformation().getCurrencyValue());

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

            if ((land.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_RENT)) && land.getRentInformation() != null) {

                params.put("paymentStatusRI", land.getRentInformation().getPaymentStatus());
                params.put("onlyForeignersRI", land.getRentInformation().isOnlyForeigners());
                params.put("minimumTermMonthsRI", land.getRentInformation().getMinimumTermMonths());
                params.put("rentInAdvanceMonthRI", land.getRentInformation().getRentInAdvanceMonth());
                params.put("securityDepositRI", land.getRentInformation().getSecurityDeposit());
                params.put("securityDepositMonthsRI", land.getRentInformation().getSecurityDepositMonths());
                params.put("rentFeeRI", land.getRentInformation().getRentFee());
                params.put("invoiceFeeRI", land.getRentInformation().getInvoiceFee());
                params.put("includeManagementFeeRI", land.getRentInformation().isIncludeManagementFee());
                params.put("managementFeeRI", land.getRentInformation().getManagementFee());
                params.put("negotiableRI", land.getRentInformation().isNegotiable());
                params.put("includingSinkingFundRI", land.getRentInformation().isIncludingSinkingFund());
                params.put("sinkingFundRI", land.getRentInformation().getSinkingFund());
                params.put("managementFeeTypeFI", land.getRentInformation().getManagementFeeType());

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

            if (!land.getSellerId().isEmpty()) {
                qString += "  WITH p,l MATCH (s:Seller {sellerId:'" + land.getSellerId() + "'}) CREATE (p)-[:" + DAOCommonDataUtil.R_SELLER + "]->(s)";
            }

            if (predefinedDocuments != null && !predefinedDocuments.isEmpty()) {
                for (int i = 0; i < predefinedDocuments.size(); i++) {
                    DOPredefinedDocument predefinedDocument = predefinedDocuments.get(i);
                    String preferedId = UUID.randomUUID().toString();
                    qString += ",(l) -[:" + DAOCommonDataUtil.R_DOCUMENT + "]->(:Document {documentId:'" + preferedId + "', referenceId:'" + land.getPid() + "', remark:'', name:'" + predefinedDocument.getDocumentName() + "',description:'" + predefinedDocument.getDocumentDescription() + "',type:'" + predefinedDocument.getPropertyClass() + "_" + predefinedDocument.getTransactionType() + "',status:'" + DataUtil.STATUS_NEW + "',accepted: false ,received:false,predefined:true,sortIndex:" + i + ", createdAt : " + currentTime + ", updatedAt : 0}  )";
                }
            }
            if (land.getDocuments() != null && !land.getDocuments().isEmpty()) {
                for (DODocument document : land.getDocuments()) {
                    qString += " WITH l,p MATCH (dc:Document {documentId: '" + document.getDocumentId() + "'}) CREATE (l)-[:" + DAOCommonDataUtil.R_DOCUMENT + "]->(dc)";
                }
            }
            if (!land.getLandmarks().isEmpty()) {
                for (DODistance distance : land.getLandmarks()) {
                    qString += ",(l) -[:" + DAOCommonDataUtil.R_LANDMARK + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!land.getTowns().isEmpty()) {
                for (DODistance distance : land.getTowns()) {
                    qString += ",(l) -[:" + DAOCommonDataUtil.R_TOWN + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!land.getBusStops().isEmpty()) {
                for (DODistance distance : land.getBusStops()) {
                    qString += ",(l) -[:" + DAOCommonDataUtil.R_BUS_STOP + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!land.getRailwayStations().isEmpty()) {
                for (DODistance distance : land.getRailwayStations()) {
                    qString += ",(l) -[:" + DAOCommonDataUtil.R_RAILWAY_STATION + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!land.getMetroStations().isEmpty()) {
                for (DODistance distance : land.getMetroStations()) {
                    qString += ",(l) -[:" + DAOCommonDataUtil.R_METRO_STATION + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }

            if (!land.getAttachedPhotos().isEmpty()) {
                for (DODocument attachedPhoto : land.getAttachedPhotos()) {
                    qString += " WITH l MATCH (ap:Document {documentId: '" + attachedPhoto.getDocumentId() + "'}) SET ap.sortIndex = " + attachedPhoto.getSortIndex() + " CREATE (l)-[:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]->(ap)";
                }
            }

            if (land.getAttachedVideos() != null && !land.getAttachedVideos().isEmpty()) {
                for (DODocument attachedVideo : land.getAttachedVideos()) {
                    qString += " WITH l MATCH (av:Document {documentId: '" + attachedVideo.getDocumentId() + "'}) SET av.sortIndex = " + attachedVideo.getSortIndex() + " CREATE (l)-[:" + DAOCommonDataUtil.R_ATTACHED_VIDEO + "]->(av)";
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
     * Land update
     *
     * @param land
     * @throws CustomException
     */
    @Override
    public void update(DOLand land, ArrayList<DOPredefinedDocument> predefinedDocuments) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("pid", land.getPid());
            params.put("propertyId", land.getPropertyId());
            params.put("referencePid", land.getReferencePid());
            params.put("referencePropertyId", land.getReferencePropertyId());
            params.put("name", land.getName());
            params.put("addressAssessmentNo", land.getAddressAssessmentNo());
            params.put("addressStreetName", land.getAddressStreetName());
            params.put("addressTown", land.getAddressTown());
            params.put("description", land.getDescription());
            params.put("localAuthorityArea", land.getLocalAuthorityArea());

            params.put("approvedSurveyPlan", land.isApprovedSurveyPlan());
            params.put("approvedDate", land.getApprovedDate());
            params.put("landAreaPerch", land.getLandAreaPerch());
            params.put("direction", land.getDirection());

            params.put("landShape", land.getLandShape());
            params.put("soilCondition", land.getSoilCondition());
            params.put("accessRoad", land.getAccessRoad());
            params.put("roadWidth", land.getRoadWidth());

            params.put("application", land.getApplication());
            params.put("mainRoadFacing", land.isMainRoadFacing());
            params.put("neighbourhood", land.getNeighbourhood());

            params.put("noiseAndPopulation", land.getNoiseAndPopulation());
            params.put("level", land.getLevel());
            params.put("levelDifference", land.getLevelDifference());
            params.put("floodRisk", land.isFloodRisk());

            params.put("views", land.getViews());
            params.put("boundaries", gson.toJson(land.getBoundaries()));
            params.put("comment", land.getComment());
            params.put("utilitiesAndInfrastructure", gson.toJson(land.getUtilitiesAndInfrastructure()));

            params.put("inspectionPersonName", land.getInspectionPersonName());
            params.put("inspectionPersonContact", land.getInspectionPersonContact());
            params.put("inspectionInstruction", land.getInspectionInstruction());
            params.put("application", land.getApplication());

            params.put("sellerId", land.getSellerId());
            params.put("locationLatitude", land.getLocationLatitude());
            params.put("locationLongitude", land.getLocationLongitude());
            params.put("locationCity", land.getLocationCity());
            params.put("dsDivision", land.getDsDivision());
            params.put("province", land.getProvince());
            params.put("district", land.getDistrict());
            params.put("rentAgentId", land.getRentAgentId());
            params.put("sellAgentId", land.getSellAgentId());
            params.put("ownership", land.getOwnership());
            params.put("owners", gson.toJson(land.getOwners()));
            params.put("note", land.getNote());
            params.put("propertyClass", land.getPropertyClass());
            params.put("categories", land.getCategories());
            params.put("previewImageUrl", land.getPreviewImageUrl());
            params.put("managementFee", land.getManagementFee());
            params.put("rentOrSell", land.getRentOrSell());
            params.put("exclusive", land.isExclusive());
            params.put("sameAsOwner", land.isSameAsOwner());
            params.put("isLocationCanShare", land.isIsLocationCanShare());
            params.put("updatedAt", currentTime);
            params.put("permittedUse", land.getPermittedUse());
            params.put("roadFrontage", land.getRoadFrontage());
            params.put("pricePerPerch", land.getPricePerPerch());
            params.put("totalValue", land.getTotalValue());
            params.put("houseAtLandValue", land.isHouseAtLandValue());
            params.put("houseAvailable", land.isHouseAvailable());
            params.put("commissionAgreementStatus", land.getCommissionAgreementStatus());
            params.put("caStatusType", land.getCaStatusType());
            params.put("propertyInspectionStatus", land.getPropertyInspectionStatus());
            params.put("propertyInspectionInformedMethod", land.getCommissionAgreementInformedMethod());
            params.put("propertyGrade", land.getPropertyGrade());
            params.put("promotionalTargetBudget", land.getPromotionalTargetBudget());
            params.put("promotionDeadline", land.getPromotionDeadline());
            params.put("data", gson.toJson(land.getData()));
            params.put("locationVerified", land.isLocationVerified());
            params.put("recommended", land.isRecommended());
            params.put("unaccompaniedViewingPermitted", land.isUnaccompaniedViewingPermitted());
            params.put("uniqueSellingProposition", land.getUniqueSellingProposition());
            params.put("technicalBrandedFeatures", land.getTechnicalBrandedFeatures());
            params.put("aestheticDesignFeatures", land.getAestheticDesignFeatures());
            params.put("inspectionArrangements", land.getInspectionArrangements());
            params.put("availableAt", land.getAvailableAt());
            params.put("sourceType", land.getSourceType());
            params.put("sourceData", gson.toJson(land.getSourceData()));
            params.put("keyIsAvailable", land.isKeyIsAvailable());
            params.put("caRequired", land.isCaRequired());
            params.put("caType", land.getCaType());
            params.put("promotionUser", land.getPromotionUser());
            params.put("inspectionUser", land.getInspectionUser());
            params.put("promotionPlanCompleteStatus", land.isPromotionPlanCompleteStatus());

            String deleteQString = "MATCH (l:Land {pid:$pid}) -[HAS_PROPERTY]-> (pr:Property) "
                    + "OPTIONAL MATCH (l) -[:" + DAOCommonDataUtil.R_LANDMARK + "]-(d1:Distance)"
                    + " OPTIONAL MATCH (l) -[:" + DAOCommonDataUtil.R_TOWN + "]->(d2:Distance)"
                    + " OPTIONAL MATCH (l) -[:" + DAOCommonDataUtil.R_BUS_STOP + "]->(d3:Distance)"
                    + " OPTIONAL MATCH (l) -[:" + DAOCommonDataUtil.R_RAILWAY_STATION + "]->(d4:Distance)"
                    + " OPTIONAL MATCH (l) -[:" + DAOCommonDataUtil.R_METRO_STATION + "]->(d5:Distance)"
                    + " OPTIONAL MATCH (pr) -[r_s:" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller)"
                    + " OPTIONAL MATCH (l) -[r_ap:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]->(ap:Document)"
                    + " OPTIONAL MATCH (l) -[r_av:" + DAOCommonDataUtil.R_ATTACHED_VIDEO + "]->(av:Document)"
                    + " OPTIONAL MATCH (l) -[r_d:" + DAOCommonDataUtil.R_DOCUMENT + "]->(d:Document)"
                    + " OPTIONAL MATCH (pr) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(si:SellInformation)"
                    + " OPTIONAL MATCH (pr) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(r:RentInformation)"
                    + " DELETE r_ap,r_d,r_s,r_av "
                    + " DETACH DELETE  d1,d2,d3,d4,d5,r,si";

            String qString = "MATCH (l:Land {pid:$pid}), (p:Property {pid:$pid}) "
                    + "SET l.name = $name, "
                    + "l.addressAssessmentNo = $addressAssessmentNo, "
                    + "l.addressStreetName = $addressStreetName, "
                    + "l.addressTown = $addressTown, "
                    + "l.description = $description, "
                    + "l.localAuthorityArea = $localAuthorityArea, "
                    + "l.approvedSurveyPlan = $approvedSurveyPlan, "
                    + "l.approvedDate = $approvedDate, "
                    + "l.landAreaPerch = $landAreaPerch, "
                    + "l.direction = $direction, "
                    + "l.landShape = $landShape, "
                    + "l.soilCondition = $soilCondition, "
                    + "l.accessRoad = $accessRoad, "
                    + "l.roadWidth = $roadWidth, "
                    + "l.application = $application, "
                    + "l.mainRoadFacing = $mainRoadFacing, "
                    + "l.neighbourhood = $neighbourhood, "
                    + "l.noiseAndPopulation = $noiseAndPopulation, "
                    + "l.level = $level, "
                    + "l.levelDifference = $levelDifference, "
                    + "l.floodRisk = $floodRisk, "
                    + "l.views = $views, "
                    + "l.boundaries = $boundaries, "
                    + "l.comment = $comment, "
                    + "l.permittedUse = $permittedUse, "
                    + "l.roadFrontage = $roadFrontage, "
                    + "l.pricePerPerch = $pricePerPerch, "
                    + "l.totalValue = $totalValue, "
                    + "l.houseAtLandValue = $houseAtLandValue, "
                    + "l.houseAvailable = $houseAvailable, "
                    + "l.utilitiesAndInfrastructure = $utilitiesAndInfrastructure, "
                    + "l.inspectionPersonName = $inspectionPersonName, "
                    + "l.inspectionPersonContact = $inspectionPersonContact, "
                    + "l.inspectionInstruction = $inspectionInstruction, "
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
                    + "p.caStatusType= $caStatusType, "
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
                    + "p.promotionUser = $promotionUser, "
                    + "p.inspectionUser = $inspectionUser, "
                    + "p.promotionPlanCompleteStatus= $promotionPlanCompleteStatus, "
                    + "p.availableAt = $availableAt, "
                    + "p.sourceType = $sourceType, "
                    + "p.sourceData = $sourceData, "
                    + "p.caRequired = $caRequired, "
                    + "p.caType = $caType, "
                    + "p.updatedAt = $updatedAt";

            if ((land.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_SELL)) && land.getSellInformation() != null) {
                params.put("paymentStatusSI", land.getSellInformation().getPaymentStatus());
                params.put("deedStatusSI", land.getSellInformation().getDeedStatus());
                params.put("priceSI", land.getSellInformation().getPrice());
                params.put("includeManagementFeeSI", land.getSellInformation().isIncludeManagementFee());
                params.put("managementFeeSI", land.getSellInformation().getManagementFee());
                params.put("includingSinkingFundSI", land.getSellInformation().isIncludingSinkingFund());
                params.put("negotiableSI", land.getSellInformation().isNegotiable());
                params.put("sinkingFundSI", land.getSellInformation().getSinkingFund());
                params.put("managementFeeTypeSI", land.getSellInformation().getManagementFeeType());
                params.put("currencyTypeSI", land.getSellInformation().getCurrencyType());
                params.put("currencyValueSI", land.getSellInformation().getCurrencyValue());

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

            if ((land.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_RENT)) && land.getRentInformation() != null) {
                params.put("paymentStatusRI", land.getRentInformation().getPaymentStatus());
                params.put("onlyForeignersRI", land.getRentInformation().isOnlyForeigners());
                params.put("minimumTermMonthsRI", land.getRentInformation().getMinimumTermMonths());
                params.put("rentInAdvanceMonthRI", land.getRentInformation().getRentInAdvanceMonth());
                params.put("securityDepositRI", land.getRentInformation().getSecurityDeposit());
                params.put("securityDepositMonthsRI", land.getRentInformation().getSecurityDepositMonths());
                params.put("rentFeeRI", land.getRentInformation().getRentFee());
                params.put("invoiceFeeRI", land.getRentInformation().getInvoiceFee());
                params.put("includeManagementFeeRI", land.getRentInformation().isIncludeManagementFee());
                params.put("negotiableRI", land.getRentInformation().isNegotiable());
                params.put("includingSinkingFundRI", land.getRentInformation().isIncludingSinkingFund());
                params.put("sinkingFundRI", land.getRentInformation().getSinkingFund());
                params.put("managementFeeTypeFI", land.getRentInformation().getManagementFeeType());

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
                        + "negotiable:$negotiableRI, "
                        + "includingSinkingFund:$includingSinkingFundRI, "
                        + "sinkingFund:$sinkingFundRI,"
                        + "managementFeeType:$managementFeeTypeFI"
                        + "})";
            }

            if (!land.getSellerId().isEmpty()) {
                qString += "  WITH p,l MATCH (s:Seller {sellerId:'" + land.getSellerId() + "'}) CREATE (p)-[:" + DAOCommonDataUtil.R_SELLER + "]->(s)";
            }

            if (!land.getLandmarks().isEmpty()) {
                for (DODistance distance : land.getLandmarks()) {
                    qString += ",(l) -[:" + DAOCommonDataUtil.R_LANDMARK + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!land.getTowns().isEmpty()) {
                for (DODistance distance : land.getTowns()) {
                    qString += ",(l) -[:" + DAOCommonDataUtil.R_TOWN + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!land.getBusStops().isEmpty()) {
                for (DODistance distance : land.getBusStops()) {
                    qString += ",(l) -[:" + DAOCommonDataUtil.R_BUS_STOP + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!land.getRailwayStations().isEmpty()) {
                for (DODistance distance : land.getRailwayStations()) {
                    qString += ",(l) -[:" + DAOCommonDataUtil.R_RAILWAY_STATION + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!land.getMetroStations().isEmpty()) {
                for (DODistance distance : land.getMetroStations()) {
                    qString += ",(l) -[:" + DAOCommonDataUtil.R_METRO_STATION + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (predefinedDocuments != null && !predefinedDocuments.isEmpty()) {
                Set<String> existingDoc = new HashSet<>();
                if (land.getDocuments() != null) {
                    System.out.println(land.getDocuments());
                    for (int i = 0; i < land.getDocuments().size(); i++) {
                        DODocument doc = land.getDocuments().get(i);
                        existingDoc.add(doc.getName());
                    }
                }

                for (int i = 0; i < predefinedDocuments.size(); i++) {
                    DOPredefinedDocument predefinedDocument = predefinedDocuments.get(i);
                    if (!existingDoc.contains(predefinedDocument.getDocumentName())) {
                        String preferedId = UUID.randomUUID().toString();
                        qString += ",(l) -[:" + DAOCommonDataUtil.R_DOCUMENT + "]->(:Document {documentId:'" + preferedId + "', referenceId:'" + land.getPid() + "', remark:'', name:'" + predefinedDocument.getDocumentName() + "',description:'" + predefinedDocument.getDocumentDescription() + "',type:'" + predefinedDocument.getPropertyClass() + "_" + predefinedDocument.getTransactionType() + "',status:'" + DataUtil.STATUS_NEW + "',accepted: false ,received:false,predefined:true,sortIndex:" + i + ", createdAt : " + currentTime + ", updatedAt : 0}  )";
                    }
                }

            }

            if (!land.getDocuments().isEmpty()) {
                for (DODocument document : land.getDocuments()) {
                    qString += " WITH l MATCH (dc:Document {documentId: '" + document.getDocumentId() + "'}) SET dc.referenceId = '" + document.getReferenceId() + "', dc.remark = '" + document.getRemark() + "', dc.name = '" + document.getName() + "',dc.description = '" + document.getDescription() + "',dc.type = '" + document.getType() + "' ,dc.sortIndex = " + document.getSortIndex() + ", dc.updatedAt = " + currentTime + " CREATE (l)-[:" + DAOCommonDataUtil.R_DOCUMENT + "]->(dc) ";
                }
            }
            if (land.getAttachedVideos() != null && !land.getAttachedVideos().isEmpty()) {
                for (DODocument attachedVideo : land.getAttachedVideos()) {
                    qString += " WITH l MATCH (av:Document {documentId: '" + attachedVideo.getDocumentId() + "'}) SET av.sortIndex = " + attachedVideo.getSortIndex() + " CREATE (l)-[:" + DAOCommonDataUtil.R_ATTACHED_VIDEO + "]->(av)";
                }
            }
            if (!land.getAttachedPhotos().isEmpty()) {
                for (DODocument attachedPhoto : land.getAttachedPhotos()) {
                    qString += " WITH l MATCH (ap:Document {documentId: '" + attachedPhoto.getDocumentId() + "'}) SET ap.sortIndex = " + attachedPhoto.getSortIndex() + " CREATE (l)-[:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]->(ap)";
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
     * Land details get
     *
     * @param pid
     * @return Land details
     * @throws CustomException
     */
    @Override
    public DOLand get(String pid) throws CustomException {
        try {
            String queryString = "MATCH (l:Land )-[HAS_PROPERTY]-> (p:Property) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller)  OPTIONAL MATCH (sa:Agent {agentId: p.sellAgentId}) OPTIONAL MATCH (ra:Agent {agentId: p.rentAgentId}) WITH l,p,s,sa,ra WHERE l.pid = '" + pid + "' RETURN l,p,s,sa,ra ";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOLand land = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Record record = result.next();

                        Value propertyValue = record.get("p");
                        Value landValue = record.get("l");
                        Value sellerValue = record.get("s");
                        Value sellAgentValue = record.get("sa");
                        Value rentAgentValue = record.get("ra");
                        land = DAODataFillUtil.getLand(landValue, propertyValue);

                        if (!sellerValue.isNull()) {
                            land.setSellerName(sellerValue.get("fullName").asString());
                            land.setSellerType(sellerValue.get("type").asString());
                            land.setSellerMobile(sellerValue.get("primaryContactNumber").asString());
                            land.setSellerSalutation(sellerValue.get("salutation").asString());
                        }
                        if (!sellAgentValue.isNull()) {
                            land.setSellAgentName(sellAgentValue.get("fullName").asString());
                            land.setSellAgentSalutation(sellAgentValue.get("salutation").asString());
                            land.setSellAgentMobile(sellAgentValue.get("mobileNumber").asString());
                        }

                        if (!rentAgentValue.isNull()) {
                            land.setRentAgentName(rentAgentValue.get("fullName").asString());
                            land.setRentAgentSalutation(rentAgentValue.get("salutation").asString());
                            land.setRentAgetMobile(rentAgentValue.get("mobileNumber").asString());
                        }

//                        break;
                    }
                    if (land != null) {
                        String landmarkQueryString = "MATCH (l:Land {pid: '" + land.getPid() + "'}) -[:" + DAOCommonDataUtil.R_LANDMARK + "]-(d:Distance) RETURN d";
                        result = (Result) tx.run(landmarkQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            land.getLandmarks().add(DAODataFillUtil.getDistance(vData));
                        }

                        String townQueryString = "MATCH (ap:Land {pid: '" + land.getPid() + "'}) -[:" + DAOCommonDataUtil.R_TOWN + "]-(d:Distance) RETURN d";
                        result = (Result) tx.run(townQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            land.getTowns().add(DAODataFillUtil.getDistance(vData));
                        }

                        String busStopQueryString = "MATCH (ap:Land {pid: '" + land.getPid() + "'}) -[:" + DAOCommonDataUtil.R_BUS_STOP + "]-(d:Distance) RETURN d";
                        result = (Result) tx.run(busStopQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            land.getBusStops().add(DAODataFillUtil.getDistance(vData));
                        }

                        String railwayStationQueryString = "MATCH (ap:Land {pid: '" + land.getPid() + "'}) -[:" + DAOCommonDataUtil.R_RAILWAY_STATION + "]-(d:Distance) RETURN d";
                        result = (Result) tx.run(railwayStationQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            land.getRailwayStations().add(DAODataFillUtil.getDistance(vData));
                        }

                        String metroStationQueryString = "MATCH (ap:Land {pid: '" + land.getPid() + "'}) -[:" + DAOCommonDataUtil.R_METRO_STATION + "]-(d:Distance) RETURN d";
                        result = (Result) tx.run(metroStationQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            land.getMetroStations().add(DAODataFillUtil.getDistance(vData));
                        }

                        String documentQueryString = "MATCH (l:Land {pid:'" + land.getPid() + "'}) -[:" + DAOCommonDataUtil.R_DOCUMENT + "]-(d:Document) RETURN d";
                        result = (Result) tx.run(documentQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            land.getDocuments().add(DAODataFillUtil.getDocument(vData));
                        }

                        String attachPhotosQueryString = "MATCH (l:Land {pid:'" + land.getPid() + "'}) -[:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]-(d:Document) RETURN d order by d.sortIndex";
                        result = (Result) tx.run(attachPhotosQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            land.getAttachedPhotos().add(DAODataFillUtil.getDocument(vData));
                        }

                        String attachVideosQueryString = "MATCH (l:Land {pid:'" + land.getPid() + "'}) -[:" + DAOCommonDataUtil.R_ATTACHED_VIDEO + "]-(d:Document) RETURN d order by d.sortIndex";
                        result = (Result) tx.run(attachVideosQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            land.getAttachedVideos().add(DAODataFillUtil.getDocument(vData));
                        }

                        if (land.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_RENT)) {
                            String rentQueryString = "MATCH (p:Property {pid:'" + land.getPid() + "'}) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(r:RentInformation) RETURN r";
                            result = (Result) tx.run(rentQueryString);
                            while (result.hasNext()) {
                                Value vData = result.next().fields().get(0).value();
                                land.setRentInformation(DAODataFillUtil.getRentInformation(vData));
                            }
                        }

                        if (land.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_SELL)) {
                            String sellQueryString = "MATCH (p:Property {pid:'" + land.getPid() + "'}) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(s:SellInformation) RETURN s";
                            result = (Result) tx.run(sellQueryString);
                            while (result.hasNext()) {
                                Value vData = result.next().fields().get(0).value();
                                land.setSellInformation(DAODataFillUtil.getSellInformation(vData));
                            }
                        }

                    }
                    return land;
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
     * Land delete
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
     * Land is exists by pid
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
     * Land list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return Land list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOLand> list(int skip, int limit, List<DOPropertyFilter> filterData,
            ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        try {

            String label = "Land";
            String queryString = "MATCH (l:" + label + ")-[HAS_PROPERTY]-> (p:Property) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(ri:RentInformation) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(si:SellInformation) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) OPTIONAL MATCH (sa:Agent {agentId: p.sellAgentId}) OPTIONAL MATCH (ra:Agent {agentId: p.rentAgentId}) WITH l,p,ri,si,s,sa,ra,s.fullName as sellerName,ra.fullName as rentAgentName,sa.fullName as sellAgentName,p.createdBy as createdBy WHERE p.deleted = false ";

            String[] values = {"l", "p", "ri", "si", "s", "sa", "ra"};
            String[] optional = {"sellerName", "rentAgentName", "sellAgentName", "createdBy"};
            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause(values, optional, (ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }
            queryString = queryString + " RETURN l,p,ri,si,s,sa,ra ";

            String odrStr = "";
            if (orderFields != null && !orderFields.isEmpty()) {
                odrStr += FilterUtil.generateOrderClause(orderFields, values, optional);
                odrStr = " ORDER BY " + odrStr;
            } else {
                queryString = queryString + "ORDER BY l.pid";
                if (isDescending) {
                    queryString += " DESC";
                }
            }
            queryString = queryString + odrStr + " SKIP " + skip + " LIMIT " + limit;

            logger.debug("--------------------------query-----------------------------------------");
            logger.debug(queryString);
            logger.debug("---------------------------------------------------------------------------");

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOLand> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {
                    DOLand land;

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Record record = result.next();

                        Value propertyValue = record.get("p");
                        Value rentInformation = record.get("ri");
                        Value sellInformation = record.get("si");
                        Value landValue = record.get("l");
                        Value sellerValue = record.get("s");
                        Value sellAgentValue = record.get("sa");
                        Value rentAgentValue = record.get("ra");
                        land = DAODataFillUtil.getLand(landValue, propertyValue);
                        if (!sellerValue.isNull()) {
                            land.setSellerName(sellerValue.get("fullName").asString());
                            land.setSellerType(sellerValue.get("type").asString());
                            land.setSellerMobile(sellerValue.get("primaryContactNumber").asString());
                            land.setSellerSalutation(sellerValue.get("salutation").asString());
                        }
                        if (!sellAgentValue.isNull()) {
                            land.setSellAgentName(sellAgentValue.get("fullName").asString());
                            land.setSellAgentSalutation(sellAgentValue.get("salutation").asString());
                            land.setSellAgentMobile(sellAgentValue.get("mobileNumber").asString());
                        }

                        if (!rentAgentValue.isNull()) {
                            land.setRentAgentName(rentAgentValue.get("fullName").asString());
                            land.setRentAgentSalutation(rentAgentValue.get("salutation").asString());
                            land.setRentAgetMobile(rentAgentValue.get("mobileNumber").asString());
                        }

                        if (!rentInformation.isNull()) {
                            land.setRentInformation(DAODataFillUtil.getRentInformation(rentInformation));
                        }
                        if (!sellInformation.isNull()) {
                            land.setSellInformation(DAODataFillUtil.getSellInformation(sellInformation));
                        }

                        list.add(land);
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
     * Land count
     *
     * @param filterData
     * @return Land count
     * @throws CustomException
     */
    @Override
    public int count(List<DOPropertyFilter> filterData) throws CustomException {

        try {

            String whereClause = "";
            String label = "Land";
            String queryString = "MATCH (l:" + label + ")-[HAS_PROPERTY]-> (p:Property) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(ri:RentInformation) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(si:SellInformation) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) WITH l,p,ri,si,s,s.fullName as sellerName,p.createdBy as createdBy WHERE p.deleted = false ";

            String[] values = {"l", "p", "ri", "si", "s"};
            String[] optional = {"sellerName", "createdBy"};
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause(values, optional, (ArrayList<DOPropertyFilter>) filterData);
            }

            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }

            queryString = queryString + " RETURN count(l) as count ";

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
    public ArrayList<DOLand> advancedFilterList(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {
        try {

            String label = "Land";
            String queryString = "MATCH (l:" + label + ")-[HAS_PROPERTY]-> (p:Property) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(ri:RentInformation) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(si:SellInformation) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) OPTIONAL MATCH (sa:Agent {agentId: p.sellAgentId}) OPTIONAL MATCH (ra:Agent {agentId: p.rentAgentId}) WITH l,p,ri,si,s,sa,ra WHERE p.deleted = false ";

            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = AdvancedFilterUtil.generateWhereClause((ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }
            queryString = queryString + " RETURN l,p,ri,si,s,sa,ra ";

            if (orderFields != null && !orderFields.isEmpty()) {
                String orderStr = String.join(",", orderFields);
                queryString = queryString + "ORDER BY " + orderStr;
                if (isDescending) {
                    queryString += " DESC";
                }
            } else {
                queryString = queryString + "ORDER BY l.pid";
                if (isDescending) {
                    queryString += " DESC";
                }
            }

            queryString = queryString + " SKIP " + skip + " LIMIT " + limit;

            logger.debug("--------------------------query-----------------------------------------");
            logger.debug(queryString);
            logger.debug("---------------------------------------------------------------------------");

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOLand> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {
                    DOLand land;

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Record record = result.next();

                        Value propertyValue = record.get("p");
                        Value rentInformation = record.get("ri");
                        Value sellInformation = record.get("si");
                        Value landValue = record.get("l");
                        Value sellerValue = record.get("s");
                        Value sellAgentValue = record.get("sa");
                        Value rentAgentValue = record.get("ra");
                        land = DAODataFillUtil.getLand(landValue, propertyValue);
                        if (!sellerValue.isNull()) {
                            land.setSellerName(sellerValue.get("fullName").asString());
                            land.setSellerType(sellerValue.get("type").asString());
                            land.setSellerMobile(sellerValue.get("primaryContactNumber").asString());
                            land.setSellerSalutation(sellerValue.get("salutation").asString());
                        }
                        if (!sellAgentValue.isNull()) {
                            land.setSellAgentName(sellAgentValue.get("fullName").asString());
                            land.setSellAgentSalutation(sellAgentValue.get("salutation").asString());
                            land.setSellAgentMobile(sellAgentValue.get("mobileNumber").asString());
                        }

                        if (!rentAgentValue.isNull()) {
                            land.setRentAgentName(rentAgentValue.get("fullName").asString());
                            land.setRentAgentSalutation(rentAgentValue.get("salutation").asString());
                            land.setRentAgetMobile(rentAgentValue.get("mobileNumber").asString());
                        }

                        if (!rentInformation.isNull()) {
                            land.setRentInformation(DAODataFillUtil.getRentInformation(rentInformation));
                        }
                        if (!sellInformation.isNull()) {
                            land.setSellInformation(DAODataFillUtil.getSellInformation(sellInformation));
                        }

                        list.add(land);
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
            String label = "Land";
            String queryString = "MATCH (l:" + label + ")-[HAS_PROPERTY]-> (p:Property) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(ri:RentInformation) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(si:SellInformation) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) WITH l,p,ri,si,s WHERE p.deleted = false ";

            if (filterData != null && !filterData.isEmpty()) {
                whereClause = AdvancedFilterUtil.generateWhereClause((ArrayList<DOPropertyFilter>) filterData);
            }

            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }

            queryString = queryString + " RETURN count(l) as count ";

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
    public void updateReference(DOLand land) throws CustomException {
        try {

            Map<String, Object> params = new HashMap<>();
            params.put("pid", land.getPid());
            params.put("referencePid", land.getReferencePid());
            params.put("referencePropertyId", land.getReferencePropertyId());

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
