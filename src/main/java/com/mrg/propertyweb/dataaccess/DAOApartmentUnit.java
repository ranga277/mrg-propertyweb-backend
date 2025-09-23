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
import com.mrg.propertyweb.dataaccess.util.DAOIDGenerator;
import com.mrg.propertyweb.dataobject.DOApartmentUnit;
import com.mrg.propertyweb.dataobject.DOApartmentUnitParking;
import com.mrg.propertyweb.dataobject.DODocument;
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
public class DAOApartmentUnit implements IDAOApartmentUnit {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    IDbFactory dbFactory;
    Gson gson = new Gson();

    DAOApartmentUnit(IDbFactory db) {
        dbFactory = db;
    }

    /**
     * Apartment Unit create
     *
     * @param userId
     * @param apartmentUnit
     * @param predefinedDocuments
     * @return id
     * @throws CustomException
     */
    @Override
    public String create(String userId, DOApartmentUnit apartmentUnit, ArrayList<DOPredefinedDocument> predefinedDocuments) throws CustomException {

        try {

            String id = UUID.randomUUID().toString();

            String propertyId = apartmentUnit.getPropertyId();

            if (propertyId.isEmpty()) {
                propertyId = DAOIDGenerator.getId("apartmentUnit", apartmentUnit.getPrefix(), DataUtil.FORMAT_5);
            }

            long currentTime = Instant.now().getEpochSecond();

            if (apartmentUnit.getAvailableAt() == 0) {
                apartmentUnit.setAvailableAt(currentTime);
            }

            Map<String, Object> params = new HashMap<>();
            params.put("pid", id);
            params.put("propertyId", propertyId);
            params.put("projectId", apartmentUnit.getProjectId());
            params.put("addressTown", apartmentUnit.getAddressTown());
            params.put("description", apartmentUnit.getDescription());
            params.put("localAuthorityArea", apartmentUnit.getLocalAuthorityArea());
            params.put("unitNo", apartmentUnit.getUnitNo());
            params.put("noOfUnitsOnFloor", apartmentUnit.getNoOfUnitsOnFloor());
            params.put("towerNoOrName", apartmentUnit.getTowerNoOrName());
            params.put("floorNo", apartmentUnit.getFloorNo());
            params.put("noOfRooms", apartmentUnit.getNoOfRooms());
            params.put("noOfACs", apartmentUnit.getNoOfACs());
            params.put("noOfAttachedBathrooms", apartmentUnit.getNoOfAttachedBathrooms());
            params.put("noOfCommonBathrooms", apartmentUnit.getNoOfCommonBathrooms());
            params.put("unitAreaSqft", apartmentUnit.getUnitAreaSqft());
            params.put("noOfBalconies", apartmentUnit.getNoOfBalconies());
            params.put("furniture", apartmentUnit.getFurniture());
            params.put("noOfParkings", apartmentUnit.getNoOfParkings());
            params.put("views", apartmentUnit.getViews());
            params.put("unitDirection", apartmentUnit.getUnitDirection());
            params.put("condition", apartmentUnit.getCondition());
            params.put("maidRoom", apartmentUnit.isMaidRoom());
            params.put("maidToiletAndBathroom", apartmentUnit.isMaidToiletAndBathroom());
            params.put("inspectionPersonName", apartmentUnit.getInspectionPersonName());
            params.put("inspectionPersonContact", apartmentUnit.getInspectionPersonContact());
            params.put("inspectionInstruction", apartmentUnit.getInspectionInstruction());
            params.put("occupation", apartmentUnit.getOccupation());
            params.put("locationLatitude", apartmentUnit.getLocationLatitude());
            params.put("locationLongitude", apartmentUnit.getLocationLongitude());
            params.put("locationCity", apartmentUnit.getLocationCity());
            params.put("dsDivision", apartmentUnit.getDsDivision());
            params.put("province", apartmentUnit.getProvince());
            params.put("district", apartmentUnit.getDistrict());
            params.put("propertyClass", apartmentUnit.getPropertyClass());
            params.put("categories", apartmentUnit.getCategories());
            params.put("sellerId", apartmentUnit.getSellerId());
            params.put("rentAgentId", apartmentUnit.getRentAgentId());
            params.put("sellAgentId", apartmentUnit.getSellAgentId());
            params.put("ownership", apartmentUnit.getOwnership());
            params.put("owners", gson.toJson(apartmentUnit.getOwners()));
            params.put("note", apartmentUnit.getNote());
            params.put("previewImageUrl", apartmentUnit.getPreviewImageUrl());
            params.put("managementFee", apartmentUnit.getManagementFee());
            params.put("rentOrSell", apartmentUnit.getRentOrSell());
            params.put("exclusive", apartmentUnit.isExclusive());
            params.put("sameAsOwner", apartmentUnit.isSameAsOwner());
            params.put("isLocationCanShare", apartmentUnit.isIsLocationCanShare());
            params.put("status", apartmentUnit.getStatus());
            params.put("promotionPlanStatus", DataUtil.STATUS_NEW);
            params.put("availableAt", apartmentUnit.getAvailableAt());
            params.put("createdAt", currentTime);
            params.put("createdBy", userId);
            params.put("yearOfConstruction", apartmentUnit.getYearOfConstruction());
            params.put("commissionAgreementStatus", apartmentUnit.getCommissionAgreementStatus());
            params.put("caStatusType", apartmentUnit.getCaStatusType());
            params.put("propertyInspectionStatus", apartmentUnit.getPropertyInspectionStatus());
            params.put("propertyInspectionInformedMethod", apartmentUnit.getCommissionAgreementInformedMethod());
            params.put("propertyGrade", apartmentUnit.getPropertyGrade());
            params.put("promotionalTargetBudget", apartmentUnit.getPromotionalTargetBudget());
            params.put("promotionDeadline", apartmentUnit.getPromotionDeadline());
            params.put("data", gson.toJson(apartmentUnit.getData()));
            params.put("locationVerified", apartmentUnit.isLocationVerified());
            params.put("recommended", apartmentUnit.isRecommended());
            params.put("unaccompaniedViewingPermitted", apartmentUnit.isUnaccompaniedViewingPermitted());
            params.put("uniqueSellingProposition", apartmentUnit.getUniqueSellingProposition());
            params.put("technicalBrandedFeatures", apartmentUnit.getTechnicalBrandedFeatures());
            params.put("aestheticDesignFeatures", apartmentUnit.getAestheticDesignFeatures());
            params.put("inspectionArrangements", apartmentUnit.getInspectionArrangements());
            params.put("sourceType", apartmentUnit.getSourceType());
            params.put("sourceData", gson.toJson(apartmentUnit.getSourceData()));
            params.put("keyIsAvailable", apartmentUnit.isKeyIsAvailable());
            params.put("caRequired", apartmentUnit.isCaRequired());
            params.put("caType", apartmentUnit.getCaType());
            params.put("promotionUser", apartmentUnit.getPromotionUser());
            params.put("inspectionUser", apartmentUnit.getInspectionUser());
            params.put("promotionPlanCompleteStatus", false);

            String qString = "CREATE (au:ApartmentUnit {"
                    + "pid:$pid,"
                    + "projectId:$projectId,"
                    + "addressTown:$addressTown,"
                    + "description:$description,"
                    + "localAuthorityArea:$localAuthorityArea,"
                    + "unitNo:$unitNo,"
                    + "noOfUnitsOnFloor:$noOfUnitsOnFloor,"
                    + "towerNoOrName:$towerNoOrName,"
                    + "floorNo:$floorNo,"
                    + "noOfRooms:$noOfRooms,"
                    + "noOfACs:$noOfACs,"
                    + "noOfAttachedBathrooms:$noOfAttachedBathrooms,"
                    + "noOfCommonBathrooms:$noOfCommonBathrooms,"
                    + "unitAreaSqft:$unitAreaSqft,"
                    + "noOfBalconies:$noOfBalconies,"
                    + "furniture:$furniture,"
                    + "noOfParkings:$noOfParkings,"
                    + "views:$views,"
                    + "yearOfConstruction:$yearOfConstruction, "
                    + "unitDirection:$unitDirection,"
                    + "condition:$condition,"
                    + "maidRoom:$maidRoom,"
                    + "maidToiletAndBathroom:$maidToiletAndBathroom,"
                    + "inspectionPersonName:$inspectionPersonName,"
                    + "inspectionPersonContact:$inspectionPersonContact,"
                    + "inspectionInstruction:$inspectionInstruction,"
                    + "occupation:$occupation"
                    + "})"
                    + " -[:HAS_PROPERTY]->(p:Property  {"
                    + "pid:$pid, "
                    + "propertyId:$propertyId,"
                    + "locationLatitude:$locationLatitude,"
                    + "locationLongitude:$locationLongitude,"
                    + "locationCity:$locationCity,"
                    + "province:$province,"
                    + "district:$district,"
                    + "dsDivision:$dsDivision,"
                    + "status:$status,"
                    + "promotionPlanStatus:$promotionPlanStatus,"
                    + "propertyClass:$propertyClass,"
                    + "categories:$categories,"
                    + "sellerId:$sellerId,"
                    + "rentAgentId:$rentAgentId,"
                    + "sellAgentId:$sellAgentId,"
                    + "ownership:$ownership,"
                    + "owners:$owners,"
                    + "note:$note,"
                    + "previewImageUrl:$previewImageUrl,"
                    + "managementFee:$managementFee,"
                    + "rentOrSell:$rentOrSell,"
                    + "availableAt:$availableAt, "
                    + "createdAt:$createdAt,"
                    + "createdBy:$createdBy, "
                    + "exclusive: $exclusive,"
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
                    + "promotionUser:$promotionUser, "
                    + "inspectionUser:$inspectionUser, "
                    + "promotionPlanCompleteStatus:$promotionPlanCompleteStatus, "
                    + "sourceType:$sourceType,"
                    + "sourceData:$sourceData,"
                    + "caRequired:$caRequired,"
                    + "caType:$caType, "
                    + "updatedAt:0,"
                    + "deleted:false"
                    + "} )";

            if ((apartmentUnit.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_SELL)) && apartmentUnit.getSellInformation() != null) {

                params.put("paymentStatusSI", apartmentUnit.getSellInformation().getPaymentStatus());
                params.put("deedStatusSI", apartmentUnit.getSellInformation().getDeedStatus());
                params.put("priceSI", apartmentUnit.getSellInformation().getPrice());
                params.put("includeManagementFeeSI", apartmentUnit.getSellInformation().isIncludeManagementFee());
                params.put("managementFeeSI", apartmentUnit.getSellInformation().getManagementFee());
                params.put("negotiableSI", apartmentUnit.getSellInformation().isNegotiable());
                params.put("includingSinkingFundSI", apartmentUnit.getSellInformation().isIncludingSinkingFund());
                params.put("sinkingFundSI", apartmentUnit.getSellInformation().getSinkingFund());
                params.put("managementFeeTypeSI", apartmentUnit.getSellInformation().getManagementFeeType());
                params.put("currencyTypeSI", apartmentUnit.getSellInformation().getCurrencyType());
                params.put("currencyValueSI", apartmentUnit.getSellInformation().getCurrencyValue());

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

            if ((apartmentUnit.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_RENT)) && apartmentUnit.getRentInformation() != null) {

                params.put("paymentStatusRI", apartmentUnit.getRentInformation().getPaymentStatus());
                params.put("onlyForeignersRI", apartmentUnit.getRentInformation().isOnlyForeigners());
                params.put("minimumTermMonthsRI", apartmentUnit.getRentInformation().getMinimumTermMonths());
                params.put("rentInAdvanceMonthRI", apartmentUnit.getRentInformation().getRentInAdvanceMonth());
                params.put("securityDepositRI", apartmentUnit.getRentInformation().getSecurityDeposit());
                params.put("securityDepositMonthsRI", apartmentUnit.getRentInformation().getSecurityDepositMonths());
                params.put("rentFeeRI", apartmentUnit.getRentInformation().getRentFee());
                params.put("invoiceFeeRI", apartmentUnit.getRentInformation().getInvoiceFee());
                params.put("includeManagementFeeRI", apartmentUnit.getRentInformation().isIncludeManagementFee());
                params.put("managementFeeRI", apartmentUnit.getRentInformation().getManagementFee());
                params.put("negotiableRI", apartmentUnit.getRentInformation().isNegotiable());
                params.put("includingSinkingFundRI", apartmentUnit.getRentInformation().isIncludingSinkingFund());
                params.put("sinkingFundRI", apartmentUnit.getRentInformation().getSinkingFund());
                params.put("managementFeeTypeFI", apartmentUnit.getRentInformation().getManagementFeeType());

                qString += " ,(p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(r:RentInformation  {"
                        + "paymentStatus:$paymentStatusRI,"
                        + "onlyForeigners:$onlyForeignersRI,"
                        + "minimumTermMonths:$minimumTermMonthsRI,"
                        + "rentInAdvanceMonth:$rentInAdvanceMonthRI,"
                        + "securityDeposit:$securityDepositRI,"
                        + "securityDepositMonths:$securityDepositMonthsRI,"
                        + "rentFee:$rentFeeRI,"
                        + "invoiceFee:$invoiceFeeRI,"
                        + "includeManagementFee:$includeManagementFeeRI,"
                        + "managementFee:$managementFeeRI,"
                        + "negotiable:$negotiableRI,"
                        + "includingSinkingFund:$includingSinkingFundRI,"
                        + "sinkingFund:$sinkingFundRI,"
                        + "managementFeeType:$managementFeeTypeFI"
                        + "} )";
            }

            if (predefinedDocuments != null && !predefinedDocuments.isEmpty()) {
                for (int i = 0; i < predefinedDocuments.size(); i++) {
                    DOPredefinedDocument predefinedDocument = predefinedDocuments.get(i);
                    String preferedId = UUID.randomUUID().toString();
                    qString += ",(au) -[:" + DAOCommonDataUtil.R_DOCUMENT + "]->(:Document {documentId:'" + preferedId + "', referenceId:'" + id + "', remark:'', name:'" + predefinedDocument.getDocumentName() + "',description:'" + predefinedDocument.getDocumentDescription() + "',type:'" + predefinedDocument.getPropertyClass() + "_" + predefinedDocument.getTransactionType() + "',status:'" + DataUtil.STATUS_NEW + "',accepted: false ,received:false,predefined:true,sortIndex:" + i + ", createdAt : " + currentTime + ", updatedAt : 0}  )";
                }
            }

            if (apartmentUnit.getDocuments() != null && !apartmentUnit.getDocuments().isEmpty()) {
                for (DODocument document : apartmentUnit.getDocuments()) {
                    qString += " WITH au,p MATCH (dc:Document {documentId: '" + document.getDocumentId() + "'}) CREATE (au)-[:" + DAOCommonDataUtil.R_DOCUMENT + "]->(dc)";
                }
            }

            if (apartmentUnit.getParkings() != null && !apartmentUnit.getParkings().isEmpty()) {
                for (DOApartmentUnitParking apartmentUnitParking : apartmentUnit.getParkings()) {
                    qString += ",(au) -[:" + DAOCommonDataUtil.R_PARKING + "]->(:ApartmentUnitParking  {covered:'" + apartmentUnitParking.getCovered() + "', identification:'" + apartmentUnitParking.getIdentification() + "'} )";
                }
            }

            String layoutQuery = "";
            if (apartmentUnit.getUnitLayouts() != null && !apartmentUnit.getUnitLayouts().isEmpty()) {
                for (DODocument unitLayout : apartmentUnit.getUnitLayouts()) {
                    layoutQuery += " WITH au,p MATCH (lo:Document {documentId: '" + unitLayout.getDocumentId() + "'}) CREATE (au)-[:" + DAOCommonDataUtil.R_UNIT_LAYOUT + "]->(lo)";
                }
            }

            if (apartmentUnit.getAttachedPhotos() != null && !apartmentUnit.getAttachedPhotos().isEmpty()) {
                for (DODocument attachedPhoto : apartmentUnit.getAttachedPhotos()) {
                    layoutQuery += " WITH au,p MATCH (ap:Document {documentId: '" + attachedPhoto.getDocumentId() + "'}) SET ap.sortIndex = " + attachedPhoto.getSortIndex() + " CREATE (au)-[:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]->(ap)";
                }
            }

            if (apartmentUnit.getAttachedVideos() != null && !apartmentUnit.getAttachedVideos().isEmpty()) {
                for (DODocument attachedVideo : apartmentUnit.getAttachedVideos()) {
                    layoutQuery += " WITH au,p MATCH (av:Document {documentId: '" + attachedVideo.getDocumentId() + "'}) SET av.sortIndex = " + attachedVideo.getSortIndex() + " CREATE (au)-[:" + DAOCommonDataUtil.R_ATTACHED_VIDEO + "]->(av)";
                }
            }

            if (apartmentUnit.getSellerId() != null && !apartmentUnit.getSellerId().isEmpty()) {
                layoutQuery += "  WITH au,p MATCH (s:Seller {sellerId:$sellerId}) CREATE (p)-[:" + DAOCommonDataUtil.R_SELLER + "]->(s)";
            }

            if (apartmentUnit.getProjectId() != null && !apartmentUnit.getProjectId().isEmpty()) {
                layoutQuery += "  WITH au,p MATCH (pr:ApartmentProject {projectId:$projectId}) CREATE (au)-[:" + DAOCommonDataUtil.R_PROJECT + "]->(pr)";
            }

            final String queryString = qString + layoutQuery;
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
     * Apartment Unit update
     *
     * @param apartmentUnit
     * @throws CustomException
     */
    @Override
    public void update(DOApartmentUnit apartmentUnit, ArrayList<DOPredefinedDocument> predefinedDocuments) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("pid", apartmentUnit.getPid());
            params.put("propertyId", apartmentUnit.getPropertyId());
            params.put("projectId", apartmentUnit.getProjectId());
            params.put("addressTown", apartmentUnit.getAddressTown());
            params.put("description", apartmentUnit.getDescription());
            params.put("localAuthorityArea", apartmentUnit.getLocalAuthorityArea());
            params.put("unitNo", apartmentUnit.getUnitNo());
            params.put("noOfUnitsOnFloor", apartmentUnit.getNoOfUnitsOnFloor());
            params.put("towerNoOrName", apartmentUnit.getTowerNoOrName());
            params.put("floorNo", apartmentUnit.getFloorNo());
            params.put("noOfRooms", apartmentUnit.getNoOfRooms());
            params.put("noOfACs", apartmentUnit.getNoOfACs());
            params.put("noOfAttachedBathrooms", apartmentUnit.getNoOfAttachedBathrooms());
            params.put("noOfCommonBathrooms", apartmentUnit.getNoOfCommonBathrooms());
            params.put("unitAreaSqft", apartmentUnit.getUnitAreaSqft());
            params.put("noOfBalconies", apartmentUnit.getNoOfBalconies());
            params.put("furniture", apartmentUnit.getFurniture());
            params.put("noOfParkings", apartmentUnit.getNoOfParkings());
            params.put("views", apartmentUnit.getViews());
            params.put("unitDirection", apartmentUnit.getUnitDirection());
            params.put("condition", apartmentUnit.getCondition());
            params.put("maidRoom", apartmentUnit.isMaidRoom());
            params.put("maidToiletAndBathroom", apartmentUnit.isMaidToiletAndBathroom());
            params.put("inspectionPersonName", apartmentUnit.getInspectionPersonName());
            params.put("inspectionPersonContact", apartmentUnit.getInspectionPersonContact());
            params.put("inspectionInstruction", apartmentUnit.getInspectionInstruction());
            params.put("occupation", apartmentUnit.getOccupation());
            params.put("locationLatitude", apartmentUnit.getLocationLatitude());
            params.put("locationLongitude", apartmentUnit.getLocationLongitude());
            params.put("locationCity", apartmentUnit.getLocationCity());
            params.put("dsDivision", apartmentUnit.getDsDivision());
            params.put("province", apartmentUnit.getProvince());
            params.put("district", apartmentUnit.getDistrict());
            params.put("propertyClass", apartmentUnit.getPropertyClass());
            params.put("categories", apartmentUnit.getCategories());
            params.put("sellerId", apartmentUnit.getSellerId());
            params.put("rentAgentId", apartmentUnit.getRentAgentId());
            params.put("sellAgentId", apartmentUnit.getSellAgentId());
            params.put("ownership", apartmentUnit.getOwnership());
            params.put("owners", gson.toJson(apartmentUnit.getOwners()));
            params.put("note", apartmentUnit.getNote());
            params.put("previewImageUrl", apartmentUnit.getPreviewImageUrl());
            params.put("managementFee", apartmentUnit.getManagementFee());
            params.put("rentOrSell", apartmentUnit.getRentOrSell());
            params.put("exclusive", apartmentUnit.isExclusive());
            params.put("sameAsOwner", apartmentUnit.isSameAsOwner());
            params.put("isLocationCanShare", apartmentUnit.isIsLocationCanShare());
            params.put("updatedAt", currentTime);
            params.put("yearOfConstruction", apartmentUnit.getYearOfConstruction());
            params.put("commissionAgreementStatus", apartmentUnit.getCommissionAgreementStatus());
            params.put("caStatusType", apartmentUnit.getCaStatusType());
            params.put("propertyInspectionStatus", apartmentUnit.getPropertyInspectionStatus());
            params.put("propertyInspectionInformedMethod", apartmentUnit.getCommissionAgreementInformedMethod());
            params.put("propertyGrade", apartmentUnit.getPropertyGrade());
            params.put("promotionalTargetBudget", apartmentUnit.getPromotionalTargetBudget());
            params.put("promotionDeadline", apartmentUnit.getPromotionDeadline());
            params.put("data", gson.toJson(apartmentUnit.getData()));
            params.put("locationVerified", apartmentUnit.isLocationVerified());
            params.put("recommended", apartmentUnit.isRecommended());
            params.put("unaccompaniedViewingPermitted", apartmentUnit.isUnaccompaniedViewingPermitted());
            params.put("uniqueSellingProposition", apartmentUnit.getUniqueSellingProposition());
            params.put("technicalBrandedFeatures", apartmentUnit.getTechnicalBrandedFeatures());
            params.put("aestheticDesignFeatures", apartmentUnit.getAestheticDesignFeatures());
            params.put("inspectionArrangements", apartmentUnit.getInspectionArrangements());
            params.put("availableAt", apartmentUnit.getAvailableAt());
            params.put("sourceType", apartmentUnit.getSourceType());
            params.put("sourceData", gson.toJson(apartmentUnit.getSourceData()));
            params.put("keyIsAvailable", apartmentUnit.isKeyIsAvailable());
            params.put("caRequired", apartmentUnit.isCaRequired());
            params.put("caType", apartmentUnit.getCaType());
            params.put("promotionUser", apartmentUnit.getPromotionUser());
            params.put("inspectionUser", apartmentUnit.getInspectionUser());
            params.put("promotionPlanCompleteStatus", apartmentUnit.isPromotionPlanCompleteStatus());

            String deleteQString = "MATCH (au:ApartmentUnit {pid:$pid})-[HAS_PROPERTY]-> (pr:Property) "
                    + " OPTIONAL MATCH (au) -[:" + DAOCommonDataUtil.R_PARKING + "]-(p:ApartmentUnitParking)"
                    + " OPTIONAL MATCH (au) -[r_ul:" + DAOCommonDataUtil.R_UNIT_LAYOUT + "]->(ul:Document)"
                    + " OPTIONAL MATCH (au) -[r_ap:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]->(ap:Document)"
                    + " OPTIONAL MATCH (au) -[r_av:" + DAOCommonDataUtil.R_ATTACHED_VIDEO + "]->(av:Document)"
                    + " OPTIONAL MATCH (au) -[r_d:" + DAOCommonDataUtil.R_DOCUMENT + "]->(d:Document)" //(d:Document{predefined:false})"
                    + " OPTIONAL MATCH (au) -[r_p:" + DAOCommonDataUtil.R_PROJECT + "]->(pj:ApartmentProject)"
                    + " OPTIONAL MATCH (pr) -[r_s:" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller)"
                    + " OPTIONAL MATCH (pr) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(si:SellInformation)"
                    + " OPTIONAL MATCH (pr) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(ri:RentInformation)"
                    + " DELETE r_ul,r_ap,r_av,r_d,r_p,r_s "
                    + " DETACH DELETE p,ri,si";

            String qString = "MATCH (au:ApartmentUnit {pid:$pid})-[HAS_PROPERTY]-> (p:Property) "
                    + "SET  au.projectId = $projectId,"
                    + "au.unitNo = $unitNo,"
                    + "au.addressTown = $addressTown, "
                    + "au.description = $description, "
                    + "au.localAuthorityArea = $localAuthorityArea, "
                    + "au.noOfUnitsOnFloor = $noOfUnitsOnFloor,"
                    + "au.towerNoOrName = $towerNoOrName,"
                    + "au.floorNo = $floorNo,"
                    + "au.noOfRooms = $noOfRooms,"
                    + "au.noOfACs = $noOfACs,"
                    + "au.noOfAttachedBathrooms = $noOfAttachedBathrooms,"
                    + "au.noOfCommonBathrooms = $noOfCommonBathrooms,"
                    + "au.unitAreaSqft = $unitAreaSqft,"
                    + "au.noOfBalconies = $noOfBalconies,"
                    + "au.furniture = $furniture,"
                    + "au.views = $views,"
                    + "au.yearOfConstruction = $yearOfConstruction, "
                    + "au.unitDirection = $unitDirection,"
                    + "au.condition = $condition,"
                    + "au.maidRoom = $maidRoom,"
                    + "au.maidToiletAndBathroom = $maidToiletAndBathroom,"
                    + "au.noOfParkings = $noOfParkings,"
                    + "au.inspectionPersonName = $inspectionPersonName,"
                    + "au.occupation = $occupation,"
                    + "au.inspectionPersonContact = $inspectionPersonContact,"
                    + "au.inspectionInstruction=$inspectionInstruction,"
                    + "p.sellerId = $sellerId,"
                    + "p.propertyId = $propertyId,"
                    + "p.locationLatitude = $locationLatitude,"
                    + "p.locationLongitude = $locationLongitude,"
                    + "p.locationCity = $locationCity,"
                    + "p.province = $province,"
                    + "p.district = $district,"
                    + "p.dsDivision = $dsDivision,"
                    + "p.rentAgentId = $rentAgentId,"
                    + "p.sellAgentId = $sellAgentId,"
                    + "p.ownership = $ownership,"
                    + "p.owners = $owners,"
                    + "p.note = $note,"
                    + "p.propertyClass = $propertyClass,"
                    + "p.categories = $categories,"
                    + "p.previewImageUrl = $previewImageUrl,"
                    + "p.managementFee = $managementFee,"
                    + "p.rentOrSell = $rentOrSell,"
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
                    + "p.sourceType = $sourceType, "
                    + "p.sourceData = $sourceData, "
                    + "p.promotionUser = $promotionUser, "
                    + "p.inspectionUser = $inspectionUser, "
                    + "p.promotionPlanCompleteStatus= $promotionPlanCompleteStatus, "
                    + "p.caRequired = $caRequired, "
                    + "p.caType = $caType, "
                    + "p.updatedAt = $updatedAt";

            if ((apartmentUnit.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_SELL)) && apartmentUnit.getSellInformation() != null) {

                params.put("paymentStatusSI", apartmentUnit.getSellInformation().getPaymentStatus());
                params.put("deedStatusSI", apartmentUnit.getSellInformation().getDeedStatus());
                params.put("priceSI", apartmentUnit.getSellInformation().getPrice());
                params.put("includeManagementFeeSI", apartmentUnit.getSellInformation().isIncludeManagementFee());
                params.put("managementFeeSI", apartmentUnit.getSellInformation().getManagementFee());
                params.put("negotiableSI", apartmentUnit.getSellInformation().isNegotiable());
                params.put("includingSinkingFundSI", apartmentUnit.getSellInformation().isIncludingSinkingFund());
                params.put("sinkingFundSI", apartmentUnit.getSellInformation().getSinkingFund());
                params.put("managementFeeTypeSI", apartmentUnit.getSellInformation().getManagementFeeType());
                params.put("currencyTypeSI", apartmentUnit.getSellInformation().getCurrencyType());
                params.put("currencyValueSI", apartmentUnit.getSellInformation().getCurrencyValue());

                qString += " CREATE (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(s:SellInformation  {"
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

            if ((apartmentUnit.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_RENT)) && apartmentUnit.getRentInformation() != null) {

                params.put("paymentStatusRI", apartmentUnit.getRentInformation().getPaymentStatus());
                params.put("onlyForeignersRI", apartmentUnit.getRentInformation().isOnlyForeigners());
                params.put("minimumTermMonthsRI", apartmentUnit.getRentInformation().getMinimumTermMonths());
                params.put("rentInAdvanceMonthRI", apartmentUnit.getRentInformation().getRentInAdvanceMonth());
                params.put("securityDepositRI", apartmentUnit.getRentInformation().getSecurityDeposit());
                params.put("securityDepositMonthsRI", apartmentUnit.getRentInformation().getSecurityDepositMonths());
                params.put("rentFeeRI", apartmentUnit.getRentInformation().getRentFee());
                params.put("invoiceFeeRI", apartmentUnit.getRentInformation().getInvoiceFee());
                params.put("includeManagementFeeRI", apartmentUnit.getRentInformation().isIncludeManagementFee());
                params.put("managementFeeRI", apartmentUnit.getRentInformation().getManagementFee());
                params.put("negotiableRI", apartmentUnit.getRentInformation().isNegotiable());
                params.put("includingSinkingFundRI", apartmentUnit.getRentInformation().isIncludingSinkingFund());
                params.put("sinkingFundRI", apartmentUnit.getRentInformation().getSinkingFund());
                params.put("managementFeeTypeRI", apartmentUnit.getRentInformation().getManagementFeeType());

                qString += " CREATE (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(r:RentInformation  {"
                        + "paymentStatus:$paymentStatusRI,"
                        + "onlyForeigners:$onlyForeignersRI,"
                        + "minimumTermMonths:$minimumTermMonthsRI,"
                        + "rentInAdvanceMonth:$rentInAdvanceMonthRI,"
                        + "securityDeposit:$securityDepositRI,"
                        + "securityDepositMonths:$securityDepositMonthsRI,"
                        + "rentFee:$rentFeeRI,"
                        + "invoiceFee:$invoiceFeeRI,"
                        + "includeManagementFee:$includeManagementFeeRI,"
                        + "managementFee:$managementFeeRI,"
                        + "negotiable:$negotiableRI,"
                        + "includingSinkingFund:$includingSinkingFundRI,"
                        + "sinkingFund:$sinkingFundRI,"
                        + "managementFeeType:$managementFeeTypeRI"
                        + "} )";
            }

            if (apartmentUnit.getParkings() != null && !apartmentUnit.getParkings().isEmpty()) {
                for (DOApartmentUnitParking apartmentUnitParking : apartmentUnit.getParkings()) {
                    qString += ",(au) -[:" + DAOCommonDataUtil.R_PARKING + "]->(:ApartmentUnitParking  {covered:'" + apartmentUnitParking.getCovered() + "', identification:'" + apartmentUnitParking.getIdentification() + "'} )";
                }
            }
            if (predefinedDocuments != null && !predefinedDocuments.isEmpty()) {
                Set<String> existingDoc = new HashSet<>();
                if (apartmentUnit.getDocuments() != null) {
                    System.out.println(apartmentUnit.getDocuments());
                    for (int i = 0; i < apartmentUnit.getDocuments().size(); i++) {
                        DODocument doc = apartmentUnit.getDocuments().get(i);
                        existingDoc.add(doc.getName());
                    }
                }

                for (int i = 0; i < predefinedDocuments.size(); i++) {
                    DOPredefinedDocument predefinedDocument = predefinedDocuments.get(i);
                    if (!existingDoc.contains(predefinedDocument.getDocumentName())) {
                        String preferedId = UUID.randomUUID().toString();
                        qString += ",(au) -[:" + DAOCommonDataUtil.R_DOCUMENT + "]->(:Document {documentId:'" + preferedId + "', referenceId:'" + apartmentUnit.getPid() + "', remark:'', name:'" + predefinedDocument.getDocumentName() + "',description:'" + predefinedDocument.getDocumentDescription() + "',type:'" + predefinedDocument.getPropertyClass() + "_" + predefinedDocument.getTransactionType() + "',status:'" + DataUtil.STATUS_NEW + "',accepted: false ,received:false,predefined:true,sortIndex:" + i + ", createdAt : " + currentTime + ", updatedAt : 0}  )";
                    }
                }

            }

            if (apartmentUnit.getDocuments() != null && !apartmentUnit.getDocuments().isEmpty()) {
                for (DODocument document : apartmentUnit.getDocuments()) {
                    qString += " WITH au,p MATCH (dc:Document {documentId: '" + document.getDocumentId() + "'}) SET dc.referenceId = '" + document.getReferenceId() + "', dc.remark = '" + document.getRemark() + "', dc.name = '" + document.getName() + "',dc.description = '" + document.getDescription() + "',dc.type = '" + document.getType() + "' ,dc.sortIndex = " + document.getSortIndex() + ", dc.updatedAt = " + currentTime + " CREATE (au)-[:" + DAOCommonDataUtil.R_DOCUMENT + "]->(dc)";
                }
            }

            String layoutQuery = "";
            if (apartmentUnit.getUnitLayouts() != null && !apartmentUnit.getUnitLayouts().isEmpty()) {
                for (DODocument unitLayout : apartmentUnit.getUnitLayouts()) {
                    layoutQuery += " WITH au,p MATCH (lo:Document {documentId: '" + unitLayout.getDocumentId() + "'}) CREATE (au)-[:" + DAOCommonDataUtil.R_UNIT_LAYOUT + "]->(lo)";
                }
            }

            if (apartmentUnit.getAttachedPhotos() != null && !apartmentUnit.getAttachedPhotos().isEmpty()) {
                for (DODocument attachedPhoto : apartmentUnit.getAttachedPhotos()) {
                    layoutQuery += " WITH au,p MATCH (ap:Document {documentId: '" + attachedPhoto.getDocumentId() + "'}) SET ap.sortIndex = " + attachedPhoto.getSortIndex() + " CREATE (au)-[:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]->(ap)";
                }
            }

            if (apartmentUnit.getAttachedVideos() != null && !apartmentUnit.getAttachedVideos().isEmpty()) {
                for (DODocument attachedVideo : apartmentUnit.getAttachedVideos()) {
                    layoutQuery += " WITH au,p MATCH (av:Document {documentId: '" + attachedVideo.getDocumentId() + "'}) SET av.sortIndex = " + attachedVideo.getSortIndex() + " CREATE (au)-[:" + DAOCommonDataUtil.R_ATTACHED_VIDEO + "]->(av)";
                }
            }

            if (apartmentUnit.getSellerId() != null && !apartmentUnit.getSellerId().isEmpty()) {
                layoutQuery += "  WITH au,p MATCH (s:Seller {sellerId:$sellerId}) CREATE (p)-[:" + DAOCommonDataUtil.R_SELLER + "]->(s)";
            }

            if (apartmentUnit.getProjectId() != null && !apartmentUnit.getProjectId().isEmpty()) {
                layoutQuery += "  WITH au,p MATCH (pr:ApartmentProject {projectId:$projectId}) CREATE (au)-[:" + DAOCommonDataUtil.R_PROJECT + "]->(pr)";
            }

            final String queryString = qString + layoutQuery;
            //System.out.println(deleteQString);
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
     * Apartment Unit details get
     *
     * @param pid
     * @return Apartment Unit details
     * @throws CustomException
     */
    @Override
    public DOApartmentUnit get(String pid) throws CustomException {
        try {
            String queryString = "MATCH (au:ApartmentUnit )-[HAS_PROPERTY]-> (p:Property)  OPTIONAL MATCH (au)-[" + DAOCommonDataUtil.R_PROJECT + "]->(pr:ApartmentProject) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) OPTIONAL MATCH (sa:Agent {agentId: p.sellAgentId}) OPTIONAL MATCH (ra:Agent {agentId: p.rentAgentId}) WITH  au,p,s,pr,sa,ra WHERE au.pid = '" + pid + "' RETURN au,p,s,pr,sa,ra";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOApartmentUnit apartmentUnit = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Record record = result.next();

                        // Extract property and apartment unit nodes
                        Value propertyValue = record.get("p");
                        Value apartmentUnitValue = record.get("au");
                        Value apartmentProjectValue = record.get("pr");
                        Value sellerValue = record.get("s");
                        Value sellAgentValue = record.get("sa");
                        Value rentAgentValue = record.get("ra");
                        apartmentUnit = DAODataFillUtil.getApartmentUnit(apartmentUnitValue, propertyValue);

                        if (!apartmentProjectValue.isNull()) {
                            apartmentUnit.setProjectName(apartmentProjectValue.get("name").asString());
                        }
                        if (!sellerValue.isNull()) {
                            apartmentUnit.setSellerName(sellerValue.get("fullName").asString());
                            apartmentUnit.setSellerType(sellerValue.get("type").asString());
                            apartmentUnit.setSellerMobile(sellerValue.get("primaryContactNumber").asString());
                            apartmentUnit.setSellerSalutation(sellerValue.get("salutation").asString());
                        }
                        if (!sellAgentValue.isNull()) {
                            apartmentUnit.setSellAgentName(sellAgentValue.get("fullName").asString());
                            apartmentUnit.setSellAgentSalutation(sellAgentValue.get("salutation").asString());
                            apartmentUnit.setSellAgentMobile(sellAgentValue.get("mobileNumber").asString());
                        }

                        if (!rentAgentValue.isNull()) {
                            apartmentUnit.setRentAgentName(rentAgentValue.get("fullName").asString());
                            apartmentUnit.setRentAgentSalutation(rentAgentValue.get("salutation").asString());
                            apartmentUnit.setRentAgetMobile(rentAgentValue.get("mobileNumber").asString());
                        }
                        break;
                    }
                    if (apartmentUnit != null) {
                        String parkingQueryString = "MATCH (au:ApartmentUnit {pid:'" + apartmentUnit.getPid() + "'}) -[:" + DAOCommonDataUtil.R_PARKING + "]-(p:ApartmentUnitParking) RETURN p";
                        result = (Result) tx.run(parkingQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            apartmentUnit.getParkings().add(DAODataFillUtil.getApartmentUnitParking(vData));
                        }

                        String documentQueryString = "MATCH (au:ApartmentUnit {pid:'" + apartmentUnit.getPid() + "'}) -[:" + DAOCommonDataUtil.R_DOCUMENT + "]-(d:Document) RETURN d";
                        result = (Result) tx.run(documentQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            apartmentUnit.getDocuments().add(DAODataFillUtil.getDocument(vData));
                        }

                        String layoutQueryString = "MATCH (au:ApartmentUnit {pid:'" + apartmentUnit.getPid() + "'}) -[:" + DAOCommonDataUtil.R_UNIT_LAYOUT + "]-(d:Document) RETURN d order by d.sortIndex ";
                        result = (Result) tx.run(layoutQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            apartmentUnit.getUnitLayouts().add(DAODataFillUtil.getDocument(vData));
                        }

                        String attachPhotosQueryString = "MATCH (au:ApartmentUnit {pid:'" + apartmentUnit.getPid() + "'}) -[:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]-(d:Document) RETURN d order by d.sortIndex";
                        result = (Result) tx.run(attachPhotosQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            apartmentUnit.getAttachedPhotos().add(DAODataFillUtil.getDocument(vData));
                        }

                        String attachVideosQueryString = "MATCH (au:ApartmentUnit {pid:'" + apartmentUnit.getPid() + "'}) -[:" + DAOCommonDataUtil.R_ATTACHED_VIDEO + "]-(d:Document) RETURN d order by d.sortIndex";
                        result = (Result) tx.run(attachVideosQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            apartmentUnit.getAttachedVideos().add(DAODataFillUtil.getDocument(vData));
                        }

                        if (apartmentUnit.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_RENT)) {
                            String rentQueryString = "MATCH (p:Property {pid:'" + apartmentUnit.getPid() + "'}) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(r:RentInformation) RETURN r";
                            result = (Result) tx.run(rentQueryString);
                            while (result.hasNext()) {
                                Value vData = result.next().fields().get(0).value();
                                apartmentUnit.setRentInformation(DAODataFillUtil.getRentInformation(vData));
                            }
                        }

                        if (apartmentUnit.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_SELL)) {
                            String sellQueryString = "MATCH (p:Property {pid:'" + apartmentUnit.getPid() + "'}) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(s:SellInformation) RETURN s";
                            result = (Result) tx.run(sellQueryString);
                            while (result.hasNext()) {
                                Value vData = result.next().fields().get(0).value();
                                apartmentUnit.setSellInformation(DAODataFillUtil.getSellInformation(vData));
                            }
                        }

                    }
                    return apartmentUnit;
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
     * Apartment Unit delete
     *
     * @param pid
     * @return deleted or not
     * @throws CustomException
     */
    @Override
    public boolean delete(String pid) throws CustomException {
        boolean isDeleted = false;
        try {
            String queryString = "MATCH (au:ApartmentUnit {pid:'" + pid + "'}) SET au.deleted = true RETURN au";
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
     * Apartment Unit is exists by pid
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
     *
     * @param propertyId
     * @return
     * @throws CustomException
     */
    @Override
    public boolean isExistsByPropertyId(String propertyId) throws CustomException {
        try {
            String queryString = "MATCH (p:Property ) WHERE p.deleted = false and  p.propertyId = '" + propertyId + "' RETURN p";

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
     * ApartmentUnit list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return ApartmentUnit list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOApartmentUnit> list(int skip, int limit, List<DOPropertyFilter> filterData,
            ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        try {

            String label = "ApartmentUnit ";
            String queryString = "MATCH (au:" + label + ")-[HAS_PROPERTY]-> (p:Property) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(ri:RentInformation) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(si:SellInformation) OPTIONAL MATCH (au)-[" + DAOCommonDataUtil.R_PROJECT + "]->(pr:ApartmentProject) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller)  OPTIONAL MATCH (sa:Agent {agentId: p.sellAgentId}) OPTIONAL MATCH (ra:Agent {agentId: p.rentAgentId}) WITH au,p,ri,si,pr,s,ra,sa,pr.name AS projectName,s.fullName as sellerName,ra.fullName as rentAgentName,sa.fullName as sellAgentName,p.createdBy as createdBy  WHERE p.deleted = false ";

            String[] values = {"au", "p", "ri", "si", "pr", "s", "sa", "ra"};
            String[] optional = {"projectName", "sellerName", "rentAgentName", "sellAgentName", "createdBy"};
            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause(values, optional, (ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }
            queryString = queryString + " RETURN au,p,ri,si,s,pr,sa,ra ";

            String odrStr = "";
            if (orderFields != null && !orderFields.isEmpty()) {
                odrStr += FilterUtil.generateOrderClause(orderFields, values, optional);
                odrStr = " ORDER BY " + odrStr;
            } else {
                queryString = queryString + "ORDER BY au.pid";
                if (isDescending) {
                    queryString += " DESC";
                }
            }
            queryString = queryString + odrStr + " SKIP " + skip + " LIMIT " + limit;
            logger.debug("--------------------------query-----------------------------------------");
            logger.debug(queryString);
            logger.debug("---------------------------------------------------------------------------");

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOApartmentUnit> list = new ArrayList<>();

                final String sql = queryString;
                return session.executeRead(tx -> {
                    DOApartmentUnit apartmentUnit = null;

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Record record = result.next();

                        // Extract property and apartment unit nodes
                        Value propertyValue = record.get("p");
                        Value rentInformation = record.get("ri");
                        Value sellInformation = record.get("si");
                        Value apartmentUnitValue = record.get("au");
                        Value apartmentProjectValue = record.get("pr");
                        Value sellerValue = record.get("s");
                        Value sellAgentValue = record.get("sa");
                        Value rentAgentValue = record.get("ra");
                        apartmentUnit = DAODataFillUtil.getApartmentUnit(apartmentUnitValue, propertyValue);
                        if (!apartmentProjectValue.isNull()) {
                            apartmentUnit.setProjectName(apartmentProjectValue.get("name").asString());
                        }
                        if (!sellerValue.isNull()) {
                            apartmentUnit.setSellerName(sellerValue.get("fullName").asString());
                            apartmentUnit.setSellerType(sellerValue.get("type").asString());
                            apartmentUnit.setSellerMobile(sellerValue.get("primaryContactNumber").asString());
                            apartmentUnit.setSellerSalutation(sellerValue.get("salutation").asString());
                        }
                        if (!sellAgentValue.isNull()) {
                            apartmentUnit.setSellAgentName(sellAgentValue.get("fullName").asString());
                            apartmentUnit.setSellAgentSalutation(sellAgentValue.get("salutation").asString());
                            apartmentUnit.setSellAgentMobile(sellAgentValue.get("mobileNumber").asString());
                        }

                        if (!rentAgentValue.isNull()) {
                            apartmentUnit.setRentAgentName(rentAgentValue.get("fullName").asString());
                            apartmentUnit.setRentAgentSalutation(rentAgentValue.get("salutation").asString());
                            apartmentUnit.setRentAgetMobile(rentAgentValue.get("mobileNumber").asString());
                        }
                        if (!rentInformation.isNull()) {
                            apartmentUnit.setRentInformation(DAODataFillUtil.getRentInformation(rentInformation));
                        }
                        if (!sellInformation.isNull()) {
                            apartmentUnit.setSellInformation(DAODataFillUtil.getSellInformation(sellInformation));
                        }
                        list.add(apartmentUnit);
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
     * Apartment Unit count
     *
     * @param filterData
     * @return Apartment Unit count
     * @throws CustomException
     */
    @Override
    public int count(List<DOPropertyFilter> filterData) throws CustomException {

        try {

            String whereClause = "";
            String label = "ApartmentUnit ";
            String queryString = "MATCH (au:" + label + ")-[HAS_PROPERTY]-> (p:Property) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(ri:RentInformation) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(si:SellInformation) OPTIONAL MATCH (au)-[" + DAOCommonDataUtil.R_PROJECT + "]->(pr:ApartmentProject) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) WITH au,p,ri,si,pr,s,pr.name AS projectName,s.fullName as sellerName,p.createdBy as createdBy WHERE p.deleted = false ";

            String[] values = {"au", "p", "ri", "si", "pr", "s"};
            String[] optional = {"projectName", "sellerName", "createdBy"};
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause(values, optional, (ArrayList<DOPropertyFilter>) filterData);
            }

            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }

            queryString = queryString + " RETURN count(au) as count ";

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
    public ArrayList<DOApartmentUnit> advancedFilterList(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {
        try {

            String label = "ApartmentUnit ";
            String queryString = "MATCH (au:" + label + ")-[HAS_PROPERTY]-> (p:Property) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(ri:RentInformation) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(si:SellInformation) OPTIONAL MATCH (au)-[" + DAOCommonDataUtil.R_PROJECT + "]->(pr:ApartmentProject) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller)  OPTIONAL MATCH (sa:Agent {agentId: p.sellAgentId}) OPTIONAL MATCH (ra:Agent {agentId: p.rentAgentId}) WITH au,p,ri,si,pr,s,ra,sa,pr.name AS projectName,s.fullName as sellerName,ra.fullName as rentAgentName,sa.fullName as sellAgentName,p.createdBy as createdBy  WHERE p.deleted = false ";

            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = AdvancedFilterUtil.generateWhereClause((ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }
            queryString = queryString + " RETURN au,p,ri,si,s,pr,sa,ra ";

            if (orderFields != null && !orderFields.isEmpty()) {
                String orderStr = String.join(",", orderFields);
                queryString = queryString + "ORDER BY " + orderStr;
                if (isDescending) {
                    queryString += " DESC";
                }
            } else {
                queryString = queryString + "ORDER BY au.pid";
                if (isDescending) {
                    queryString += " DESC";
                }
            }

            queryString = queryString + " SKIP " + skip + " LIMIT " + limit;
            logger.debug("--------------------------query-----------------------------------------");
            logger.debug(queryString);
            logger.debug("---------------------------------------------------------------------------");

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOApartmentUnit> list = new ArrayList<>();

                final String sql = queryString;
                return session.executeRead(tx -> {
                    DOApartmentUnit apartmentUnit = null;

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Record record = result.next();

                        // Extract property and apartment unit nodes
                        Value propertyValue = record.get("p");
                        Value rentInformation = record.get("ri");
                        Value sellInformation = record.get("si");
                        Value apartmentUnitValue = record.get("au");
                        Value apartmentProjectValue = record.get("pr");
                        Value sellerValue = record.get("s");
                        Value sellAgentValue = record.get("sa");
                        Value rentAgentValue = record.get("ra");
                        apartmentUnit = DAODataFillUtil.getApartmentUnit(apartmentUnitValue, propertyValue);
                        if (!apartmentProjectValue.isNull()) {
                            apartmentUnit.setProjectName(apartmentProjectValue.get("name").asString());
                        }
                        if (!sellerValue.isNull()) {
                            apartmentUnit.setSellerName(sellerValue.get("fullName").asString());
                            apartmentUnit.setSellerType(sellerValue.get("type").asString());
                            apartmentUnit.setSellerMobile(sellerValue.get("primaryContactNumber").asString());
                            apartmentUnit.setSellerSalutation(sellerValue.get("salutation").asString());
                        }
                        if (!sellAgentValue.isNull()) {
                            apartmentUnit.setSellAgentName(sellAgentValue.get("fullName").asString());
                            apartmentUnit.setSellAgentSalutation(sellAgentValue.get("salutation").asString());
                            apartmentUnit.setSellAgentMobile(sellAgentValue.get("mobileNumber").asString());
                        }

                        if (!rentAgentValue.isNull()) {
                            apartmentUnit.setRentAgentName(rentAgentValue.get("fullName").asString());
                            apartmentUnit.setRentAgentSalutation(rentAgentValue.get("salutation").asString());
                            apartmentUnit.setRentAgetMobile(rentAgentValue.get("mobileNumber").asString());
                        }
                        if (!rentInformation.isNull()) {
                            apartmentUnit.setRentInformation(DAODataFillUtil.getRentInformation(rentInformation));
                        }
                        if (!sellInformation.isNull()) {
                            apartmentUnit.setSellInformation(DAODataFillUtil.getSellInformation(sellInformation));
                        }
                        list.add(apartmentUnit);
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
            String label = "ApartmentUnit ";
            String queryString = "MATCH (au:" + label + ")-[HAS_PROPERTY]-> (p:Property) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(ri:RentInformation) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(si:SellInformation) OPTIONAL MATCH (au)-[" + DAOCommonDataUtil.R_PROJECT + "]->(pr:ApartmentProject) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) WITH au,p,ri,si,pr,s WHERE p.deleted = false ";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = AdvancedFilterUtil.generateWhereClause((ArrayList<DOPropertyFilter>) filterData);
            }

            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }

            queryString = queryString + " RETURN count(au) as count ";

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

}
