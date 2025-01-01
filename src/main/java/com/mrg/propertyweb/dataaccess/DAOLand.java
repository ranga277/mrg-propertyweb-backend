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
     * @param land
     * @param predefinedDocuments
     * @return id
     * @throws CustomException
     */
    @Override
    public String create(DOLand land, ArrayList<DOPredefinedDocument> predefinedDocuments) throws CustomException {

        try {

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("pid", land.getPid());
            params.put("name", land.getName());
            params.put("address", land.getAddress());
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
            params.put("accessRoad", land.getAccessRoad());
            params.put("roadWidth", land.getRoadWidth());
            params.put("application", land.getApplication());
            params.put("inspectionPersonContact", land.getInspectionPersonContact());
            params.put("inspectionInstruction", land.getInspectionInstruction());
            params.put("locationLatitude", land.getLocationLatitude());
            params.put("locationLongitude", land.getLocationLongitude());
            params.put("locationCity", land.getLocationCity());
            params.put("status", DataUtil.STATUS_REGISTERED);
            params.put("propertyClass", land.getPropertyClass());
            params.put("sellerId", land.getSellerId());
            params.put("rentAgentId", land.getRentAgentId());
            params.put("sellAgentId", land.getSellAgentId());
            params.put("ownership", land.getOwnership());
            params.put("owners", land.getOwners());
            params.put("note", land.getNote());
            params.put("previewImageUrl", land.getPreviewImageUrl());
            params.put("managementFee", land.getManagementFee());
            params.put("rentOrSell", land.getRentOrSell());
            params.put("exclusive", land.isExclusive());
            params.put("createdAt", currentTime);

            String qString = "CREATE (h:Land {"
                    + "pid:$pid, "
                    + "name:$name, "
                    + "address:$address, "
                    + "description:$description, "
                    + "localAuthorityArea:$localAuthorityArea, "
                    + "approvedSurveyPlan:$approvedSurveyPlan, "
                    + "approvedDate:$approvedDate, "
                    + "landAreaPerch:$landAreaPerch, "
                    + "direction:$direction, "
                    + "landShape:$landShape, "
                    + "soilCondition:$soilCondition, "
                    + "noOfUnCoveredParkings:$noOfUnCoveredParkings, "
                    + "furniture:$furniture, "
                    + "inspectionPersonName:$inspectionPersonName, "
                    + "hotWater:$hotWater, "
                    + "electricity:$electricity, "
                    + "condition:$condition, "
                    + "accessRoad:$accessRoad, "
                    + "roadWidth:$roadWidth, "
                    + "application:$application, "
                    + "views:$views, "
                    + "noOfRooms:$noOfRooms, "
                    + "noOfBathRooms:$noOfBathRooms, "
                    + "indoorFeatures:$indoorFeatures, "
                    + "indoorFeaturesArr:$indoorFeaturesArr, "
                    + "otherAmenities:$otherAmenities, "
                    + "otherAmenitiesArr:$otherAmenitiesArr, "
                    + "sportingAndRecreational:$sportingAndRecreational, "
                    + "sportingAndRecreationalArr:$sportingAndRecreationalArr, "
                    + "inspectionPersonContact:$inspectionPersonContact, "
                    + "inspectionInstruction:$inspectionInstruction"
                    + "})"
                    + " -[:HAS_PROPERTY]->(p:Property  {"
                    + "pid:$pid, "
                    + "locationLatitude:$locationLatitude, "
                    + "locationLongitude:$locationLongitude, "
                    + "locationCity:$locationCity, "
                    + "status:$status, "
                    + "propertyClass:$propertyClass, "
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
                    + "createdAt:$createdAt, "
                    + "updatedAt:0, "
                    + "deleted:false"
                    + "})";

            if ((land.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_SELL) || land.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_BOTH)) && land.getSellInformation() != null) {

                params.put("paymentStatusSI", land.getSellInformation().getPaymentStatus());
                params.put("deedStatusSI", land.getSellInformation().getDeedStatus());
                params.put("priceSI", land.getSellInformation().getPrice());
                params.put("includeManagementFeeSI", land.getSellInformation().isIncludeManagementFee());
                params.put("managementFeeSI", land.getSellInformation().getManagementFee());
                params.put("includingSinkingFundSI", land.getSellInformation().isIncludingSinkingFund());
                params.put("negotiableSI", land.getSellInformation().isNegotiable());
                params.put("sinkingFundSI", land.getSellInformation().getSinkingFund());

                qString += " ,(p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(s:SellInformation  {"
                        + "paymentStatus:$paymentStatusSI,"
                        + "deedStatus:$deedStatusSI,"
                        + "price:$priceSI,"
                        + "includeManagementFee:$includeManagementFeeSI,"
                        + "managementFee:$managementFeeSI,"
                        + "negotiable:$negotiableSI,"
                        + "includingSinkingFund:$includingSinkingFundSI,"
                        + "sinkingFund:$sinkingFundSI"
                        + "} )";
            }

            if ((land.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_RENT) || land.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_BOTH)) && land.getRentInformation() != null) {

                params.put("paymentStatusRI", land.getRentInformation().getPaymentStatus());
                params.put("onlyForeignersRI", land.getRentInformation().isOnlyForeigners());
                params.put("minimumTermMonthsRI", land.getRentInformation().getMinimumTermMonths());
                params.put("rentInAdvanceMonthRI", land.getRentInformation().getRentInAdvanceMonth());
                params.put("securityDepositRI", land.getRentInformation().getSecurityDeposit());
                params.put("rentFeeRI", land.getRentInformation().getRentFee());
                params.put("includeManagementFeeRI", land.getRentInformation().isIncludeManagementFee());
                params.put("managementFeeRI", land.getRentInformation().getManagementFee());
                params.put("negotiableRI", land.getRentInformation().isNegotiable());
                params.put("includingSinkingFundRI", land.getRentInformation().isIncludingSinkingFund());
                params.put("sinkingFundRI", land.getRentInformation().getSinkingFund());

                qString += " ,(p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(r:RentInformation  {"
                        + "paymentStatus:$paymentStatusRI, "
                        + "onlyForeigners:$onlyForeignersRI, "
                        + "minimumTermMonths:$minimumTermMonthsRI, "
                        + "rentInAdvanceMonth:$rentInAdvanceMonthRI, "
                        + "securityDeposit:$securityDepositRI, "
                        + "rentFee:$rentFeeRI, "
                        + "includeManagementFee:$includeManagementFeeRI, "
                        + "managementFee:$managementFeeRI, "
                        + "negotiable:$negotiableRI, "
                        + "includingSinkingFund:$includingSinkingFundRI, "
                        + "sinkingFund:$sinkingFundRI"
                        + "} )";
            }

            if (!land.getSellerId().isEmpty()) {
                qString += "  WITH p,h MATCH (s:Seller {sellerId:'" + land.getSellerId() + "'}) CREATE (p)-[:" + DAOCommonDataUtil.R_SELLER + "]->(s)";
            }

            if (!predefinedDocuments.isEmpty()) {
                for (int i = 0; i < predefinedDocuments.size(); i++) {
                    DOPredefinedDocument predefinedDocument = predefinedDocuments.get(i);
                    String preferedId = UUID.randomUUID().toString();
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_DOCUMENT + "]->(:Document {documentId:'" + preferedId + "', referenceId:'" + land.getPid() + "', remark:'', name:'" + predefinedDocument.getDocumentName() + "',description:'" + predefinedDocument.getDocumentDescription() + "',type:'" + predefinedDocument.getPropertyClass() + "_" + predefinedDocument.getTransactionType() + "',status:'" + DataUtil.STATUS_NEW + "',accepted: false ,received:false,predefined:true,sortIndex:" + i + ", createdAt : " + currentTime + ", updatedAt : 0}  )";
                }
            }

            if (!land.getLandmarks().isEmpty()) {
                for (DODistance distance : land.getLandmarks()) {
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_LANDMARK + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!land.getTowns().isEmpty()) {
                for (DODistance distance : land.getTowns()) {
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_TOWN + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!land.getBusStops().isEmpty()) {
                for (DODistance distance : land.getBusStops()) {
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_BUS_STOP + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!land.getRailwayStations().isEmpty()) {
                for (DODistance distance : land.getRailwayStations()) {
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_RAILWAY_STATION + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!land.getMetroStations().isEmpty()) {
                for (DODistance distance : land.getMetroStations()) {
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_METRO_STATION + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }

            if (!land.getAttachedPhotos().isEmpty()) {
                for (DODocument attachedPhoto : land.getAttachedPhotos()) {
                    qString += " WITH h MATCH (ap:Document {documentId: '" + attachedPhoto.getDocumentId() + "'}) SET ap.sortIndex = " + attachedPhoto.getSortIndex() + " CREATE (h)-[:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]->(ap)";
                }
            }

            final String queryString = qString;
            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });
            }

            return land.getPid();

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
    public void update(DOLand land) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("pid", land.getPid());
            params.put("name", land.getName());
            params.put("address", land.getAddress());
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

            params.put("accessRoad", land.getAccessRoad());
            params.put("roadWidth", land.getRoadWidth());
            params.put("application", land.getApplication());

            params.put("sellerId", land.getSellerId());
            params.put("locationLatitude", land.getLocationLatitude());
            params.put("locationLongitude", land.getLocationLongitude());
            params.put("locationCity", land.getLocationCity());
            params.put("rentAgentId", land.getRentAgentId());
            params.put("sellAgentId", land.getSellAgentId());
            params.put("ownership", land.getOwnership());
            params.put("owners", land.getOwners());
            params.put("note", land.getNote());
            params.put("propertyClass", land.getPropertyClass());
            params.put("previewImageUrl", land.getPreviewImageUrl());
            params.put("managementFee", land.getManagementFee());
            params.put("rentOrSell", land.getRentOrSell());
            params.put("exclusive", land.isExclusive());
            params.put("updatedAt", currentTime);

            String deleteQString = "MATCH (h:Land {pid:$pid}) -[HAS_PROPERTY]-> (pr:Property) "
                    + "OPTIONAL MATCH (h) -[:" + DAOCommonDataUtil.R_LANDMARK + "]-(d1:Distance)"
                    + " OPTIONAL MATCH (h) -[:" + DAOCommonDataUtil.R_TOWN + "]->(d2:Distance)"
                    + " OPTIONAL MATCH (h) -[:" + DAOCommonDataUtil.R_BUS_STOP + "]->(d3:Distance)"
                    + " OPTIONAL MATCH (h) -[:" + DAOCommonDataUtil.R_RAILWAY_STATION + "]->(d4:Distance)"
                    + " OPTIONAL MATCH (h) -[:" + DAOCommonDataUtil.R_METRO_STATION + "]->(d5:Distance)"
                    + " OPTIONAL MATCH (h) -[:" + DAOCommonDataUtil.R_FLOOR + "]->(fl:LandFloor)"
                    + " OPTIONAL MATCH (pr) -[r_s:" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller)"
                    + " OPTIONAL MATCH (h) -[r_ap:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]->(ap:Document)"
                    + " OPTIONAL MATCH (h) -[r_d:" + DAOCommonDataUtil.R_DOCUMENT + "]->(d:Document{predefined:false})"
                    + " OPTIONAL MATCH (pr) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(si:SellInformation)"
                    + " OPTIONAL MATCH (pr) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(r:RentInformation)"
                    + " DELETE r_ap,r_d,r_s "
                    + " DETACH DELETE  d1,d2,d3,d4,d5,fl,r,si";

            String qString = "MATCH (h:Land {pid:$pid}), (p:Property {pid:$pid}) "
                    + "SET h.name = $name, "
                    + "h.address = $address, "
                    + "h.description = $description, "
                    + "h.localAuthorityArea = $localAuthorityArea, "
                    + "h.furniture = $furniture, "
                    + "h.landAreaSqft = $landAreaSqft, "
                    + "h.landAreaPerch = $landAreaPerch, "
                    + "h.landDirection = $landDirection, "
                    + "h.noOfFloors = $noOfFloors, "
                    + "h.noOfOtherBathrooms = $noOfOtherBathrooms, "
                    + "h.noOfCoveredParkings = $noOfCoveredParkings, "
                    + "h.noOfUnCoveredParkings = $noOfUnCoveredParkings, "
                    + "h.hotWater = $hotWater, "
                    + "h.electricity = $electricity, "
                    + "h.condition = $condition, "
                    + "h.accessRoad = $accessRoad, "
                    + "h.roadWidth = $roadWidth, "
                    + "h.application = $application, "
                    + "h.views = $views, "
                    + "h.noOfRooms = $noOfRooms, "
                    + "h.noOfBathRooms = $noOfBathRooms, "
                    + "h.indoorFeatures = $indoorFeatures, "
                    + "h.indoorFeaturesArr = $indoorFeaturesArr, "
                    + "h.otherAmenities = $otherAmenities, "
                    + "h.otherAmenitiesArr = $otherAmenitiesArr, "
                    + "h.sportingAndRecreational = $sportingAndRecreational, "
                    + "h.sportingAndRecreationalArr = $sportingAndRecreationalArr, "
                    + "h.inspectionPersonName = $inspectionPersonName, "
                    + "h.inspectionInstruction = $inspectionInstruction, "
                    + "h.inspectionPersonContact = $inspectionPersonContact, "
                    + "p.sellerId = $sellerId, "
                    + "p.locationLatitude = $locationLatitude, "
                    + "p.locationLongitude = $locationLongitude, "
                    + "p.locationCity = $locationCity, "
                    + "p.rentAgentId = $rentAgentId, "
                    + "p.sellAgentId = $sellAgentId, "
                    + "p.ownership = $ownership, "
                    + "p.owners = $owners, "
                    + "p.note = $note, "
                    + "p.propertyClass = $propertyClass, "
                    + "p.previewImageUrl = $previewImageUrl, "
                    + "p.managementFee = $managementFee, "
                    + "p.rentOrSell = $rentOrSell, "
                    + "p.exclusive = $exclusive, "
                    + "p.updatedAt = $updatedAt";

            if ((land.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_SELL) || land.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_BOTH)) && land.getSellInformation() != null) {
                params.put("paymentStatusSI", land.getSellInformation().getPaymentStatus());
                params.put("deedStatusSI", land.getSellInformation().getDeedStatus());
                params.put("priceSI", land.getSellInformation().getPrice());
                params.put("includeManagementFeeSI", land.getSellInformation().isIncludeManagementFee());
                params.put("managementFeeSI", land.getSellInformation().getManagementFee());
                params.put("includingSinkingFundSI", land.getSellInformation().isIncludingSinkingFund());
                params.put("negotiableSI", land.getSellInformation().isNegotiable());
                params.put("sinkingFundSI", land.getSellInformation().getSinkingFund());

                qString += " CREATE (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(:SellInformation {"
                        + "paymentStatus:$paymentStatusSI,"
                        + "deedStatus:$deedStatusSI,"
                        + "price:$priceSI,"
                        + "includeManagementFee:$includeManagementFeeSI,"
                        + "managementFee:$managementFeeSI,"
                        + "negotiable:$negotiableSI,"
                        + "includingSinkingFund:$includingSinkingFundSI,"
                        + "sinkingFund:$sinkingFundSI"
                        + "})";
            }

            if ((land.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_RENT) || land.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_BOTH)) && land.getRentInformation() != null) {
                params.put("paymentStatusRI", land.getRentInformation().getPaymentStatus());
                params.put("onlyForeignersRI", land.getRentInformation().isOnlyForeigners());
                params.put("minimumTermMonthsRI", land.getRentInformation().getMinimumTermMonths());
                params.put("rentInAdvanceMonthRI", land.getRentInformation().getRentInAdvanceMonth());
                params.put("securityDepositRI", land.getRentInformation().getSecurityDeposit());
                params.put("rentFeeRI", land.getRentInformation().getRentFee());
                params.put("includeManagementFeeRI", land.getRentInformation().isIncludeManagementFee());
                params.put("negotiableRI", land.getRentInformation().isNegotiable());
                params.put("includingSinkingFundRI", land.getRentInformation().isIncludingSinkingFund());
                params.put("sinkingFundRI", land.getRentInformation().getSinkingFund());

                qString += " CREATE (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(:RentInformation {"
                        + "paymentStatus:$paymentStatusRI, "
                        + "onlyForeigners:$onlyForeignersRI, "
                        + "minimumTermMonths:$minimumTermMonthsRI, "
                        + "rentInAdvanceMonth:$rentInAdvanceMonthRI, "
                        + "securityDeposit:$securityDepositRI, "
                        + "rentFee:$rentFeeRI, "
                        + "includeManagementFee:$includeManagementFeeRI, "
                        + "negotiable:$negotiableRI, "
                        + "includingSinkingFund:$includingSinkingFundRI, "
                        + "sinkingFund:$sinkingFundRI"
                        + "})";
            }

            if (!land.getSellerId().isEmpty()) {
                qString += "  WITH p,h MATCH (s:Seller {sellerId:'" + land.getSellerId() + "'}) CREATE (p)-[:" + DAOCommonDataUtil.R_SELLER + "]->(s)";
            }

            if (!land.getLandmarks().isEmpty()) {
                for (DODistance distance : land.getLandmarks()) {
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_LANDMARK + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!land.getTowns().isEmpty()) {
                for (DODistance distance : land.getTowns()) {
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_TOWN + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!land.getBusStops().isEmpty()) {
                for (DODistance distance : land.getBusStops()) {
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_BUS_STOP + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!land.getRailwayStations().isEmpty()) {
                for (DODistance distance : land.getRailwayStations()) {
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_RAILWAY_STATION + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!land.getMetroStations().isEmpty()) {
                for (DODistance distance : land.getMetroStations()) {
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_METRO_STATION + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }

            if (!land.getDocuments().isEmpty()) {
                for (DODocument document : land.getDocuments()) {
                    qString += " WITH h MATCH (dc:Document {documentId: '" + document.getDocumentId() + "'}) SET dc.referenceId = '" + document.getReferenceId() + "', dc.remark = '" + document.getRemark() + "', dc.name = '" + document.getName() + "',dc.description = '" + document.getDescription() + "',dc.type = '" + document.getType() + "' ,dc.sortIndex = " + document.getSortIndex() + ", dc.updatedAt = " + currentTime + " CREATE (h)-[:" + DAOCommonDataUtil.R_DOCUMENT + "]->(dc) ";
                }
            }

            if (!land.getAttachedPhotos().isEmpty()) {
                for (DODocument attachedPhoto : land.getAttachedPhotos()) {
                    qString += " WITH h MATCH (ap:Document {documentId: '" + attachedPhoto.getDocumentId() + "'}) SET ap.sortIndex = " + attachedPhoto.getSortIndex() + " CREATE (h)-[:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]->(ap)";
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
            String queryString = "MATCH (h:Land )-[HAS_PROPERTY]-> (p:Property) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller)  OPTIONAL MATCH (sa:Agent {agentId: p.sellAgentId}) OPTIONAL MATCH (ra:Agent {agentId: p.rentAgentId}) WITH h,p,s,sa,ra WHERE h.pid = '" + pid + "' RETURN h,p,s,sa,ra ";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOLand land = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Record record = result.next();

                        Value propertyValue = record.get("p");
                        Value landValue = record.get("h");
                        Value sellerValue = record.get("s");
                        Value sellAgentValue = record.get("sa");
                        Value rentAgentValue = record.get("ra");
                        land = DAODataFillUtil.getLand(landValue, propertyValue);
                        if (!sellerValue.isNull()) {
                            land.setSellerName(sellerValue.get("fullName").asString());
                        }
                        if (!sellAgentValue.isNull()) {
                            land.setSellAgentName(sellAgentValue.get("fullName").asString());
                            land.setSellAgentMobile(sellAgentValue.get("mobileNumber").asString());
                        }

                        if (!rentAgentValue.isNull()) {
                            land.setRentAgentName(rentAgentValue.get("fullName").asString());
                            land.setRentAgetMobile(rentAgentValue.get("mobileNumber").asString());
                        }

//                        break;
                    }
                    if (land != null) {
                        String landmarkQueryString = "MATCH (h:Land {pid: '" + land.getPid() + "'}) -[:" + DAOCommonDataUtil.R_LANDMARK + "]-(d:Distance) RETURN d";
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

                        String documentQueryString = "MATCH (h:Land {pid:'" + land.getPid() + "'}) -[:" + DAOCommonDataUtil.R_DOCUMENT + "]-(d:Document) RETURN d";
                        result = (Result) tx.run(documentQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            land.getDocuments().add(DAODataFillUtil.getDocument(vData));
                        }

                        String attachPhotosQueryString = "MATCH (h:Land {pid:'" + land.getPid() + "'}) -[:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]-(d:Document) RETURN d order by d.sortIndex";
                        result = (Result) tx.run(attachPhotosQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            land.getAttachedPhotos().add(DAODataFillUtil.getDocument(vData));
                        }

                        if (land.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_RENT) || land.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_BOTH)) {
                            String rentQueryString = "MATCH (p:Property {pid:'" + land.getPid() + "'}) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(r:RentInformation) RETURN r";
                            result = (Result) tx.run(rentQueryString);
                            while (result.hasNext()) {
                                Value vData = result.next().fields().get(0).value();
                                land.setRentInformation(DAODataFillUtil.getRentInformation(vData));
                            }
                        }

                        if (land.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_SELL) || land.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_BOTH)) {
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
            String queryString = "MATCH (h:" + label + ")-[HAS_PROPERTY]-> (p:Property) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) OPTIONAL MATCH (sa:Agent {agentId: p.sellAgentId}) OPTIONAL MATCH (ra:Agent {agentId: p.rentAgentId}) WITH h,p,s,sa,ra,s.fullName as sellerName,ra.fullName as rentAgentName,sa.fullName as sellAgentName WHERE p.deleted = false ";

            String[] values = {"h", "p", "s", "sa", "ra"};
            String[] optional = {"sellerName", "rentAgentName", "sellAgentName"};
            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause(values, optional, (ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }
            queryString = queryString + " RETURN h,p,s,sa,ra ";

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

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOLand> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {
                    DOLand land;

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Record record = result.next();

                        Value propertyValue = record.get("p");
                        Value landValue = record.get("h");
                        Value sellerValue = record.get("s");
                        Value sellAgentValue = record.get("sa");
                        Value rentAgentValue = record.get("ra");
                        land = DAODataFillUtil.getLand(landValue, propertyValue);
                        if (!sellerValue.isNull()) {
                            land.setSellerName(sellerValue.get("fullName").asString());
                        }
                        if (!sellAgentValue.isNull()) {
                            land.setSellAgentName(sellAgentValue.get("fullName").asString());
                            land.setSellAgentMobile(sellAgentValue.get("mobileNumber").asString());
                        }

                        if (!rentAgentValue.isNull()) {
                            land.setRentAgentName(rentAgentValue.get("fullName").asString());
                            land.setRentAgetMobile(rentAgentValue.get("mobileNumber").asString());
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
            String queryString = "MATCH (h:" + label + ")-[HAS_PROPERTY]-> (p:Property) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) WITH h,p,s,s.fullName as sellerName WHERE p.deleted = false ";

            String[] values = {"h", "p", "s"};
            String[] optional = {"sellerName"};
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
}
