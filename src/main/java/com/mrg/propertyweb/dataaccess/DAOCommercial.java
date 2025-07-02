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
import com.mrg.propertyweb.dataobject.DODistance;
import com.mrg.propertyweb.dataobject.DODocument;
import com.mrg.propertyweb.dataobject.DOCommercial;
import com.mrg.propertyweb.dataobject.DOPredefinedDocument;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.filters.FilterUtil;
import com.mrg.propertyweb.util.DataUtil;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
public class DAOCommercial implements IDAOCommercial {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    IDbFactory dbFactory;
    Gson gson;

    DAOCommercial(IDbFactory db) {
        dbFactory = db;
        gson = new Gson();
    }

    /**
     * Commercial create
     *
     * @param userId
     * @param commercial
     * @param predefinedDocuments
     * @return id
     * @throws CustomException
     */
    @Override
    public String create(String userId, DOCommercial commercial, ArrayList<DOPredefinedDocument> predefinedDocuments) throws CustomException {

        try {

            long currentTime = Instant.now().getEpochSecond();
            String id = UUID.randomUUID().toString();

            String propertyId = commercial.getPropertyId();

            if (propertyId.isEmpty()) {
                propertyId = DAOIDGenerator.getId("commercial", commercial.getPrefix(), DataUtil.FORMAT_5);
                String name = propertyId + "-" + commercial.getName();
                commercial.setName(name);
            }

            Map<String, Object> params = new HashMap<>();
            params.put("pid", id);
            params.put("propertyId", propertyId);
            params.put("name", commercial.getName());
            params.put("address", commercial.getAddress());
            params.put("description", commercial.getDescription());
            params.put("localAuthorityArea", commercial.getLocalAuthorityArea());
            params.put("approvedSurveyPlan", commercial.isApprovedSurveyPlan());
            params.put("approvedDate", commercial.getApprovedDate());
            params.put("landAreaPerch", commercial.getLandAreaPerch());
            params.put("direction", commercial.getDirection());
            params.put("landShape", commercial.getLandShape());
            params.put("soilCondition", commercial.getSoilCondition());
            params.put("accessRoad", commercial.getAccessRoad());
            params.put("roadWidth", commercial.getRoadWidth());
            params.put("application", commercial.getApplication());
            params.put("mainRoadFacing", commercial.isMainRoadFacing());
            params.put("neighbourhood", commercial.getNeighbourhood());
            params.put("noiseAndPopulation", commercial.getNoiseAndPopulation());
            params.put("level", commercial.getLevel());
            params.put("levelDifference", commercial.getLevelDifference());
            params.put("floodRisk", commercial.isFloodRisk());
            params.put("views", commercial.getViews());
            params.put("boundaries", gson.toJson(commercial.getBoundaries()));
            params.put("comment", commercial.getComment());
            params.put("utilitiesAndInfrastructure", gson.toJson(commercial.getUtilitiesAndInfrastructure()));
            params.put("inspectionPersonName", commercial.getInspectionPersonName());
            params.put("inspectionPersonContact", commercial.getInspectionPersonContact());
            params.put("inspectionInstruction", commercial.getInspectionInstruction());
            params.put("locationLatitude", commercial.getLocationLatitude());
            params.put("locationLongitude", commercial.getLocationLongitude());
            params.put("locationCity", commercial.getLocationCity());
            params.put("dsDivision", commercial.getDsDivision());
            params.put("province", commercial.getProvince());
            params.put("district", commercial.getDistrict());
            params.put("status", DataUtil.STATUS_REGISTERED);
            params.put("propertyClass", commercial.getPropertyClass());
            params.put("categories", commercial.getCategories());
            params.put("sellerId", commercial.getSellerId());
            params.put("rentAgentId", commercial.getRentAgentId());
            params.put("sellAgentId", commercial.getSellAgentId());
            params.put("ownership", commercial.getOwnership());
            params.put("owners", commercial.getOwners());
            params.put("note", commercial.getNote());
            params.put("previewImageUrl", commercial.getPreviewImageUrl());
            params.put("managementFee", commercial.getManagementFee());
            params.put("rentOrSell", commercial.getRentOrSell());
            params.put("exclusive", commercial.isExclusive());
            params.put("sameAsOwner", commercial.isSameAsOwner());
            params.put("isLocationCanShare", commercial.isIsLocationCanShare());
            params.put("createdAt", currentTime);
            params.put("createdBy", userId);

            String qString = "CREATE (l:Commercial {"
                    + "pid:$pid, "
                    + "name:$name, "
                    + "address:$address, "
                    + "description:$description, "
                    + "localAuthorityArea:$localAuthorityArea, "
                    + "approvedSurveyPlan:$approvedSurveyPlan, "
                    + "approvedDate:$approvedDate, "
                    + "commercialAreaPerch:$commercialAreaPerch, "
                    + "direction:$direction, "
                    + "commercialShape:$commercialShape, "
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
                    + "utilitiesAndInfrastructure:$utilitiesAndInfrastructure, "
                    + "inspectionPersonName:$inspectionPersonName, "
                    + "inspectionPersonContact:$inspectionPersonContact, "
                    + "inspectionInstruction:$inspectionInstruction"
                    + "})"
                    + " -[:HAS_PROPERTY]->(p:Property  {"
                    + "pid:$pid, "
                    + "propertyId:$propertyId,"
                    + "locationLatitude:$locationLatitude, "
                    + "locationLongitude:$locationLongitude, "
                    + "locationCity:$locationCity, "
                    + "province:$province,"
                    + "district:$district,"
                    + "dsDivision:$dsDivision,"
                    + "status:$status, "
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
                    + "isLocationCanShare: $isLocationCanShare,"
                    + "createdAt:$createdAt, "
                    + "createdBy:$createdBy, "
                    + "updatedAt:0, "
                    + "deleted:false"
                    + "})";

            if ((commercial.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_SELL)) && commercial.getSellInformation() != null) {

                params.put("paymentStatusSI", commercial.getSellInformation().getPaymentStatus());
                params.put("deedStatusSI", commercial.getSellInformation().getDeedStatus());
                params.put("priceSI", commercial.getSellInformation().getPrice());
                params.put("includeManagementFeeSI", commercial.getSellInformation().isIncludeManagementFee());
                params.put("managementFeeSI", commercial.getSellInformation().getManagementFee());
                params.put("includingSinkingFundSI", commercial.getSellInformation().isIncludingSinkingFund());
                params.put("negotiableSI", commercial.getSellInformation().isNegotiable());
                params.put("sinkingFundSI", commercial.getSellInformation().getSinkingFund());
                params.put("managementFeeTypeSI", commercial.getSellInformation().getManagementFeeType());
                params.put("currencyTypeSI", commercial.getSellInformation().getCurrencyType());
                params.put("currencyValueSI", commercial.getSellInformation().getCurrencyValue());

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

            if ((commercial.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_RENT)) && commercial.getRentInformation() != null) {

                params.put("paymentStatusRI", commercial.getRentInformation().getPaymentStatus());
                params.put("onlyForeignersRI", commercial.getRentInformation().isOnlyForeigners());
                params.put("minimumTermMonthsRI", commercial.getRentInformation().getMinimumTermMonths());
                params.put("rentInAdvanceMonthRI", commercial.getRentInformation().getRentInAdvanceMonth());
                params.put("securityDepositRI", commercial.getRentInformation().getSecurityDeposit());
                params.put("rentFeeRI", commercial.getRentInformation().getRentFee());
                params.put("invoiceFeeRI", commercial.getRentInformation().getInvoiceFee());
                params.put("includeManagementFeeRI", commercial.getRentInformation().isIncludeManagementFee());
                params.put("managementFeeRI", commercial.getRentInformation().getManagementFee());
                params.put("negotiableRI", commercial.getRentInformation().isNegotiable());
                params.put("includingSinkingFundRI", commercial.getRentInformation().isIncludingSinkingFund());
                params.put("sinkingFundRI", commercial.getRentInformation().getSinkingFund());
                params.put("managementFeeTypeFI", commercial.getRentInformation().getManagementFeeType());

                qString += " ,(p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(r:RentInformation  {"
                        + "paymentStatus:$paymentStatusRI, "
                        + "onlyForeigners:$onlyForeignersRI, "
                        + "minimumTermMonths:$minimumTermMonthsRI, "
                        + "rentInAdvanceMonth:$rentInAdvanceMonthRI, "
                        + "securityDeposit:$securityDepositRI, "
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

            if (!commercial.getSellerId().isEmpty()) {
                qString += "  WITH p,l MATCH (s:Seller {sellerId:'" + commercial.getSellerId() + "'}) CREATE (p)-[:" + DAOCommonDataUtil.R_SELLER + "]->(s)";
            }

            if (!predefinedDocuments.isEmpty()) {
                for (int i = 0; i < predefinedDocuments.size(); i++) {
                    DOPredefinedDocument predefinedDocument = predefinedDocuments.get(i);
                    String preferedId = UUID.randomUUID().toString();
                    qString += ",(l) -[:" + DAOCommonDataUtil.R_DOCUMENT + "]->(:Document {documentId:'" + preferedId + "', referenceId:'" + commercial.getPid() + "', remark:'', name:'" + predefinedDocument.getDocumentName() + "',description:'" + predefinedDocument.getDocumentDescription() + "',type:'" + predefinedDocument.getPropertyClass() + "_" + predefinedDocument.getTransactionType() + "',status:'" + DataUtil.STATUS_NEW + "',accepted: false ,received:false,predefined:true,sortIndex:" + i + ", createdAt : " + currentTime + ", updatedAt : 0}  )";
                }
            }

            if (!commercial.getLandmarks().isEmpty()) {
                for (DODistance distance : commercial.getLandmarks()) {
                    qString += ",(l) -[:" + DAOCommonDataUtil.R_LANDMARK + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!commercial.getTowns().isEmpty()) {
                for (DODistance distance : commercial.getTowns()) {
                    qString += ",(l) -[:" + DAOCommonDataUtil.R_TOWN + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!commercial.getBusStops().isEmpty()) {
                for (DODistance distance : commercial.getBusStops()) {
                    qString += ",(l) -[:" + DAOCommonDataUtil.R_BUS_STOP + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!commercial.getRailwayStations().isEmpty()) {
                for (DODistance distance : commercial.getRailwayStations()) {
                    qString += ",(l) -[:" + DAOCommonDataUtil.R_RAILWAY_STATION + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!commercial.getMetroStations().isEmpty()) {
                for (DODistance distance : commercial.getMetroStations()) {
                    qString += ",(l) -[:" + DAOCommonDataUtil.R_METRO_STATION + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }

            if (!commercial.getAttachedPhotos().isEmpty()) {
                for (DODocument attachedPhoto : commercial.getAttachedPhotos()) {
                    qString += " WITH l MATCH (ap:Document {documentId: '" + attachedPhoto.getDocumentId() + "'}) SET ap.sortIndex = " + attachedPhoto.getSortIndex() + " CREATE (l)-[:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]->(ap)";
                }
            }

            if (commercial.getAttachedVideos() != null && !commercial.getAttachedVideos().isEmpty()) {
                for (DODocument attachedVideo : commercial.getAttachedVideos()) {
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
     * Commercial update
     *
     * @param commercial
     * @throws CustomException
     */
    @Override
    public void update(DOCommercial commercial) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("pid", commercial.getPid());
            params.put("propertyId", commercial.getPropertyId());
            params.put("name", commercial.getName());
            params.put("address", commercial.getAddress());
            params.put("description", commercial.getDescription());
            params.put("localAuthorityArea", commercial.getLocalAuthorityArea());

            params.put("approvedSurveyPlan", commercial.isApprovedSurveyPlan());
            params.put("approvedDate", commercial.getApprovedDate());
            params.put("commercialAreaPerch", commercial.getLandAreaPerch());
            params.put("direction", commercial.getDirection());

            params.put("commercialShape", commercial.getLandShape());
            params.put("soilCondition", commercial.getSoilCondition());
            params.put("accessRoad", commercial.getAccessRoad());
            params.put("roadWidth", commercial.getRoadWidth());

            params.put("application", commercial.getApplication());
            params.put("mainRoadFacing", commercial.isMainRoadFacing());
            params.put("neighbourhood", commercial.getNeighbourhood());

            params.put("noiseAndPopulation", commercial.getNoiseAndPopulation());
            params.put("level", commercial.getLevel());
            params.put("levelDifference", commercial.getLevelDifference());
            params.put("floodRisk", commercial.isFloodRisk());

            params.put("views", commercial.getViews());
            params.put("boundaries", gson.toJson(commercial.getBoundaries()));
            params.put("comment", commercial.getComment());
            params.put("utilitiesAndInfrastructure", gson.toJson(commercial.getUtilitiesAndInfrastructure()));

            params.put("inspectionPersonName", commercial.getInspectionPersonName());
            params.put("inspectionPersonContact", commercial.getInspectionPersonContact());
            params.put("inspectionInstruction", commercial.getInspectionInstruction());
            params.put("application", commercial.getApplication());

            params.put("sellerId", commercial.getSellerId());
            params.put("locationLatitude", commercial.getLocationLatitude());
            params.put("locationLongitude", commercial.getLocationLongitude());
            params.put("locationCity", commercial.getLocationCity());
            params.put("dsDivision", commercial.getDsDivision());
            params.put("province", commercial.getProvince());
            params.put("district", commercial.getDistrict());
            params.put("rentAgentId", commercial.getRentAgentId());
            params.put("sellAgentId", commercial.getSellAgentId());
            params.put("ownership", commercial.getOwnership());
            params.put("owners", commercial.getOwners());
            params.put("note", commercial.getNote());
            params.put("propertyClass", commercial.getPropertyClass());
            params.put("categories", commercial.getCategories());
            params.put("previewImageUrl", commercial.getPreviewImageUrl());
            params.put("managementFee", commercial.getManagementFee());
            params.put("rentOrSell", commercial.getRentOrSell());
            params.put("exclusive", commercial.isExclusive());
            params.put("sameAsOwner", commercial.isSameAsOwner());
            params.put("isLocationCanShare", commercial.isIsLocationCanShare());
            params.put("updatedAt", currentTime);

            String deleteQString = "MATCH (l:Commercial {pid:$pid}) -[HAS_PROPERTY]-> (pr:Property) "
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

            String qString = "MATCH (l:Commercial {pid:$pid}), (p:Property {pid:$pid}) "
                    + "SET l.name = $name, "
                    + "l.address = $address, "
                    + "l.description = $description, "
                    + "l.localAuthorityArea = $localAuthorityArea, "
                    + "l.approvedSurveyPlan = $approvedSurveyPlan, "
                    + "l.approvedDate = $approvedDate, "
                    + "l.commercialAreaPerch = $commercialAreaPerch, "
                    + "l.direction = $direction, "
                    + "l.commercialShape = $commercialShape, "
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
                    + "l.utilitiesAndInfrastructure = $utilitiesAndInfrastructure, "
                    + "l.inspectionPersonName = $inspectionPersonName, "
                    + "l.inspectionPersonContact = $inspectionPersonContact, "
                    + "l.inspectionInstruction = $inspectionInstruction, "
                    + "p.sellerId = $sellerId, "
                    + "p.propertyId = $propertyId,"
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
                    + "p.isLocationCanShare = $isLocationCanShare, "
                    + "p.updatedAt = $updatedAt";

            if ((commercial.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_SELL)) && commercial.getSellInformation() != null) {
                params.put("paymentStatusSI", commercial.getSellInformation().getPaymentStatus());
                params.put("deedStatusSI", commercial.getSellInformation().getDeedStatus());
                params.put("priceSI", commercial.getSellInformation().getPrice());
                params.put("includeManagementFeeSI", commercial.getSellInformation().isIncludeManagementFee());
                params.put("managementFeeSI", commercial.getSellInformation().getManagementFee());
                params.put("includingSinkingFundSI", commercial.getSellInformation().isIncludingSinkingFund());
                params.put("negotiableSI", commercial.getSellInformation().isNegotiable());
                params.put("sinkingFundSI", commercial.getSellInformation().getSinkingFund());
                params.put("managementFeeTypeSI", commercial.getSellInformation().getManagementFeeType());
                params.put("currencyTypeSI", commercial.getSellInformation().getCurrencyType());
                params.put("currencyValueSI", commercial.getSellInformation().getCurrencyValue());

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

            if ((commercial.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_RENT)) && commercial.getRentInformation() != null) {
                params.put("paymentStatusRI", commercial.getRentInformation().getPaymentStatus());
                params.put("onlyForeignersRI", commercial.getRentInformation().isOnlyForeigners());
                params.put("minimumTermMonthsRI", commercial.getRentInformation().getMinimumTermMonths());
                params.put("rentInAdvanceMonthRI", commercial.getRentInformation().getRentInAdvanceMonth());
                params.put("securityDepositRI", commercial.getRentInformation().getSecurityDeposit());
                params.put("rentFeeRI", commercial.getRentInformation().getRentFee());
                params.put("invoiceFeeRI", commercial.getRentInformation().getInvoiceFee());
                params.put("includeManagementFeeRI", commercial.getRentInformation().isIncludeManagementFee());
                params.put("negotiableRI", commercial.getRentInformation().isNegotiable());
                params.put("includingSinkingFundRI", commercial.getRentInformation().isIncludingSinkingFund());
                params.put("sinkingFundRI", commercial.getRentInformation().getSinkingFund());
                params.put("managementFeeTypeFI", commercial.getRentInformation().getManagementFeeType());

                qString += " CREATE (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(:RentInformation {"
                        + "paymentStatus:$paymentStatusRI, "
                        + "onlyForeigners:$onlyForeignersRI, "
                        + "minimumTermMonths:$minimumTermMonthsRI, "
                        + "rentInAdvanceMonth:$rentInAdvanceMonthRI, "
                        + "securityDeposit:$securityDepositRI, "
                        + "rentFee:$rentFeeRI, "
                        + "invoiceFee:$invoiceFeeRI,"
                        + "includeManagementFee:$includeManagementFeeRI, "
                        + "negotiable:$negotiableRI, "
                        + "includingSinkingFund:$includingSinkingFundRI, "
                        + "sinkingFund:$sinkingFundRI,"
                        + "managementFeeType:$managementFeeTypeFI"
                        + "})";
            }

            if (!commercial.getSellerId().isEmpty()) {
                qString += "  WITH p,l MATCH (s:Seller {sellerId:'" + commercial.getSellerId() + "'}) CREATE (p)-[:" + DAOCommonDataUtil.R_SELLER + "]->(s)";
            }

            if (!commercial.getLandmarks().isEmpty()) {
                for (DODistance distance : commercial.getLandmarks()) {
                    qString += ",(l) -[:" + DAOCommonDataUtil.R_LANDMARK + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!commercial.getTowns().isEmpty()) {
                for (DODistance distance : commercial.getTowns()) {
                    qString += ",(l) -[:" + DAOCommonDataUtil.R_TOWN + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!commercial.getBusStops().isEmpty()) {
                for (DODistance distance : commercial.getBusStops()) {
                    qString += ",(l) -[:" + DAOCommonDataUtil.R_BUS_STOP + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!commercial.getRailwayStations().isEmpty()) {
                for (DODistance distance : commercial.getRailwayStations()) {
                    qString += ",(l) -[:" + DAOCommonDataUtil.R_RAILWAY_STATION + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!commercial.getMetroStations().isEmpty()) {
                for (DODistance distance : commercial.getMetroStations()) {
                    qString += ",(l) -[:" + DAOCommonDataUtil.R_METRO_STATION + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }

            if (!commercial.getDocuments().isEmpty()) {
                for (DODocument document : commercial.getDocuments()) {
                    qString += " WITH l MATCH (dc:Document {documentId: '" + document.getDocumentId() + "'}) SET dc.referenceId = '" + document.getReferenceId() + "', dc.remark = '" + document.getRemark() + "', dc.name = '" + document.getName() + "',dc.description = '" + document.getDescription() + "',dc.type = '" + document.getType() + "' ,dc.sortIndex = " + document.getSortIndex() + ", dc.updatedAt = " + currentTime + " CREATE (l)-[:" + DAOCommonDataUtil.R_DOCUMENT + "]->(dc) ";
                }
            }
            if (commercial.getAttachedVideos() != null && !commercial.getAttachedVideos().isEmpty()) {
                for (DODocument attachedVideo : commercial.getAttachedVideos()) {
                    qString += " WITH l MATCH (av:Document {documentId: '" + attachedVideo.getDocumentId() + "'}) SET av.sortIndex = " + attachedVideo.getSortIndex() + " CREATE (l)-[:" + DAOCommonDataUtil.R_ATTACHED_VIDEO + "]->(av)";
                }
            }
            if (!commercial.getAttachedPhotos().isEmpty()) {
                for (DODocument attachedPhoto : commercial.getAttachedPhotos()) {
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
     * Commercial details get
     *
     * @param pid
     * @return Commercial details
     * @throws CustomException
     */
    @Override
    public DOCommercial get(String pid) throws CustomException {
        try {
            String queryString = "MATCH (l:Commercial )-[HAS_PROPERTY]-> (p:Property) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller)  OPTIONAL MATCH (sa:Agent {agentId: p.sellAgentId}) OPTIONAL MATCH (ra:Agent {agentId: p.rentAgentId}) WITH l,p,s,sa,ra WHERE l.pid = '" + pid + "' RETURN l,p,s,sa,ra ";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOCommercial commercial = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Record record = result.next();

                        Value propertyValue = record.get("p");
                        Value commercialValue = record.get("l");
                        Value sellerValue = record.get("s");
                        Value sellAgentValue = record.get("sa");
                        Value rentAgentValue = record.get("ra");
                        commercial = DAODataFillUtil.getCommercial(commercialValue, propertyValue);

                        if (!sellerValue.isNull()) {
                            commercial.setSellerName(sellerValue.get("fullName").asString());
                            commercial.setSellerType(sellerValue.get("type").asString());
                            commercial.setSellerMobile(sellerValue.get("primaryContactNumber").asString());
                            commercial.setSellerSalutation(sellerValue.get("salutation").asString());
                        }
                        if (!sellAgentValue.isNull()) {
                            commercial.setSellAgentName(sellAgentValue.get("fullName").asString());
                            commercial.setSellAgentSalutation(sellAgentValue.get("salutation").asString());
                            commercial.setSellAgentMobile(sellAgentValue.get("mobileNumber").asString());
                        }

                        if (!rentAgentValue.isNull()) {
                            commercial.setRentAgentName(rentAgentValue.get("fullName").asString());
                            commercial.setRentAgentSalutation(rentAgentValue.get("salutation").asString());
                            commercial.setRentAgetMobile(rentAgentValue.get("mobileNumber").asString());
                        }

//                        break;
                    }
                    if (commercial != null) {
                        String commercialmarkQueryString = "MATCH (l:Commercial {pid: '" + commercial.getPid() + "'}) -[:" + DAOCommonDataUtil.R_LANDMARK + "]-(d:Distance) RETURN d";
                        result = (Result) tx.run(commercialmarkQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            commercial.getLandmarks().add(DAODataFillUtil.getDistance(vData));
                        }

                        String townQueryString = "MATCH (ap:Commercial {pid: '" + commercial.getPid() + "'}) -[:" + DAOCommonDataUtil.R_TOWN + "]-(d:Distance) RETURN d";
                        result = (Result) tx.run(townQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            commercial.getTowns().add(DAODataFillUtil.getDistance(vData));
                        }

                        String busStopQueryString = "MATCH (ap:Commercial {pid: '" + commercial.getPid() + "'}) -[:" + DAOCommonDataUtil.R_BUS_STOP + "]-(d:Distance) RETURN d";
                        result = (Result) tx.run(busStopQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            commercial.getBusStops().add(DAODataFillUtil.getDistance(vData));
                        }

                        String railwayStationQueryString = "MATCH (ap:Commercial {pid: '" + commercial.getPid() + "'}) -[:" + DAOCommonDataUtil.R_RAILWAY_STATION + "]-(d:Distance) RETURN d";
                        result = (Result) tx.run(railwayStationQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            commercial.getRailwayStations().add(DAODataFillUtil.getDistance(vData));
                        }

                        String metroStationQueryString = "MATCH (ap:Commercial {pid: '" + commercial.getPid() + "'}) -[:" + DAOCommonDataUtil.R_METRO_STATION + "]-(d:Distance) RETURN d";
                        result = (Result) tx.run(metroStationQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            commercial.getMetroStations().add(DAODataFillUtil.getDistance(vData));
                        }

                        String documentQueryString = "MATCH (l:Commercial {pid:'" + commercial.getPid() + "'}) -[:" + DAOCommonDataUtil.R_DOCUMENT + "]-(d:Document) RETURN d";
                        result = (Result) tx.run(documentQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            commercial.getDocuments().add(DAODataFillUtil.getDocument(vData));
                        }

                        String attachPhotosQueryString = "MATCH (l:Commercial {pid:'" + commercial.getPid() + "'}) -[:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]-(d:Document) RETURN d order by d.sortIndex";
                        result = (Result) tx.run(attachPhotosQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            commercial.getAttachedPhotos().add(DAODataFillUtil.getDocument(vData));
                        }

                        String attachVideosQueryString = "MATCH (l:Commercial {pid:'" + commercial.getPid() + "'}) -[:" + DAOCommonDataUtil.R_ATTACHED_VIDEO + "]-(d:Document) RETURN d order by d.sortIndex";
                        result = (Result) tx.run(attachVideosQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            commercial.getAttachedVideos().add(DAODataFillUtil.getDocument(vData));
                        }

                        if (commercial.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_RENT)) {
                            String rentQueryString = "MATCH (p:Property {pid:'" + commercial.getPid() + "'}) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(r:RentInformation) RETURN r";
                            result = (Result) tx.run(rentQueryString);
                            while (result.hasNext()) {
                                Value vData = result.next().fields().get(0).value();
                                commercial.setRentInformation(DAODataFillUtil.getRentInformation(vData));
                            }
                        }

                        if (commercial.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_SELL)) {
                            String sellQueryString = "MATCH (p:Property {pid:'" + commercial.getPid() + "'}) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(s:SellInformation) RETURN s";
                            result = (Result) tx.run(sellQueryString);
                            while (result.hasNext()) {
                                Value vData = result.next().fields().get(0).value();
                                commercial.setSellInformation(DAODataFillUtil.getSellInformation(vData));
                            }
                        }

                    }
                    return commercial;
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
     * Commercial delete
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
     * Commercial is exists by pid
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
     * Commercial list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return Commercial list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOCommercial> list(int skip, int limit, List<DOPropertyFilter> filterData,
            ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        try {

            String label = "Commercial";
            String queryString = "MATCH (l:" + label + ")-[HAS_PROPERTY]-> (p:Property) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) OPTIONAL MATCH (sa:Agent {agentId: p.sellAgentId}) OPTIONAL MATCH (ra:Agent {agentId: p.rentAgentId}) WITH l,p,s,sa,ra,s.fullName as sellerName,ra.fullName as rentAgentName,sa.fullName as sellAgentName,p.createdBy as createdBy WHERE p.deleted = false ";

            String[] values = {"l", "p", "s", "sa", "ra"};
            String[] optional = {"sellerName", "rentAgentName", "sellAgentName", "createdBy"};
            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause(values, optional, (ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }
            queryString = queryString + " RETURN l,p,s,sa,ra ";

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

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOCommercial> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {
                    DOCommercial commercial;

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Record record = result.next();

                        Value propertyValue = record.get("p");
                        Value commercialValue = record.get("l");
                        Value sellerValue = record.get("s");
                        Value sellAgentValue = record.get("sa");
                        Value rentAgentValue = record.get("ra");
                        commercial = DAODataFillUtil.getCommercial(commercialValue, propertyValue);
                        if (!sellerValue.isNull()) {
                            commercial.setSellerName(sellerValue.get("fullName").asString());
                            commercial.setSellerType(sellerValue.get("type").asString());
                            commercial.setSellerMobile(sellerValue.get("primaryContactNumber").asString());
                            commercial.setSellerSalutation(sellerValue.get("salutation").asString());
                        }
                        if (!sellAgentValue.isNull()) {
                            commercial.setSellAgentName(sellAgentValue.get("fullName").asString());
                            commercial.setSellAgentSalutation(sellAgentValue.get("salutation").asString());
                            commercial.setSellAgentMobile(sellAgentValue.get("mobileNumber").asString());
                        }

                        if (!rentAgentValue.isNull()) {
                            commercial.setRentAgentName(rentAgentValue.get("fullName").asString());
                            commercial.setRentAgentSalutation(rentAgentValue.get("salutation").asString());
                            commercial.setRentAgetMobile(rentAgentValue.get("mobileNumber").asString());
                        }
                        list.add(commercial);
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
     * Commercial count
     *
     * @param filterData
     * @return Commercial count
     * @throws CustomException
     */
    @Override
    public int count(List<DOPropertyFilter> filterData) throws CustomException {

        try {

            String whereClause = "";
            String label = "Commercial";
            String queryString = "MATCH (l:" + label + ")-[HAS_PROPERTY]-> (p:Property) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) WITH l,p,s,s.fullName as sellerName,p.createdBy as createdBy WHERE p.deleted = false ";

            String[] values = {"l", "p", "s"};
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
}
