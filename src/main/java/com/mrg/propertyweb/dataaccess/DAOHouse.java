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
import com.mrg.propertyweb.filters.FilterUtil;
import com.mrg.propertyweb.util.DataUtil;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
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
     * @param house
     * @param predefinedDocuments
     * @param noOfRooms
     * @param noOfBathRooms
     * @return id
     * @throws CustomException
     */
    @Override
    public String create(DOHouse house, ArrayList<DOPredefinedDocument> predefinedDocuments, int noOfRooms, int noOfBathRooms) throws CustomException {

        try {

            long currentTime = Instant.now().getEpochSecond();

            String qString = "CREATE (h:House {"
                    + "pid:'" + house.getPid() + "', "
                    + "name:'" + house.getName() + "', "
                    + "address:'" + house.getAddress() + "', "
                    + "description:'" + house.getDescription() + "', "
                    + "localAuthorityArea:'" + house.getLocalAuthorityArea() + "', "
                    + "houseAreaSqft:" + house.getHouseAreaSqft() + ", "
                    + "landAreaPerch:" + house.getLandAreaPerch() + ", "
                    + "houseDirection:'" + house.getHouseDirection() + "', "
                    + "noOfFloors:" + house.getNoOfFloors() + ", "
                    + "noOfOtherBathrooms:" + house.getNoOfOtherBathrooms() + ", "
                    + "noOfCoveredParkings:" + house.getNoOfCoveredParkings() + ", "
                    + "noOfUnCoveredParkings:" + house.getNoOfUnCoveredParkings() + ", "
                    + "furniture:'" + house.getFurniture() + "', "
                    + "inspectionPersonName:'" + house.getInspectionPersonName() + "', "
                    + "hotWater:'" + house.getHotWater() + "', "
                    + "electricity:'" + house.getElectricity() + "', "
                    + "condition:'" + house.getCondition() + "', "
                    + "accessRoad:'" + house.getAccessRoad() + "', "
                    + "roadWidth:" + house.getRoadWidth() + ", "
                    + "application:'" + house.getApplication() + "', "
                    + "views:" + gson.toJson(house.getViews()) + ", "
                    + "noOfRooms:" + noOfRooms + ", "
                    + "noOfBathRooms:" + noOfBathRooms + ", "
                    + "indoorFeatures:'" + gson.toJson(house.getIndoorFeatures()) + "', "
                    + "indoorFeaturesArr:" + gson.toJson(house.getIndoorFeaturesArr()) + ", "
                    + "otherAmenities:'" + gson.toJson(house.getOtherAmenities()) + "', "
                    + "otherAmenitiesArr:" + gson.toJson(house.getOtherAmenitiesArr()) + ", "
                    + "sportingAndRecreational:'" + gson.toJson(house.getSportingAndRecreational()) + "', "
                    + "sportingAndRecreationalArr:" + gson.toJson(house.getSportingAndRecreationalArr()) + ", "
                    + "inspectionPersonContact:'" + house.getInspectionPersonContact() + "', "
                    + "inspectionInstruction:'" + house.getInspectionInstruction() + "' "
                    + "})"
                    + " -[:HAS_PROPERTY]->(p:Property  {"
                    + "pid:'" + house.getPid() + "', "
                    + "locationLatitude:" + house.getLocationLatitude() + ", "
                    + "locationLongitude:" + house.getLocationLongitude() + ", "
                    + "locationCity:'" + house.getLocationCity() + "', "
                    + "status:'" + DataUtil.STATUS_REGISTERED + "', "
                    + "propertyClass:'" + house.getPropertyClass() + "',"
                    + "sellerId:'" + house.getSellerId() + "', "
                    + "rentAgentId:'" + house.getRentAgentId() + "', "
                    + "sellAgentId:'" + house.getSellAgentId() + "', "
                    + "ownership:'" + house.getOwnership() + "', "
                    + "owners:'" + house.getOwners() + "', "
                    + "note:'" + house.getNote() + "', "
                    + "previewImageUrl:'" + house.getPreviewImageUrl() + "', "
                    + "managementFee:" + house.getManagementFee() + ", "
                    + "rentOrSell:'" + house.getRentOrSell() + "', "
                    + "exclusive: " + house.isExclusive() + ", "
                    + "createdAt:" + currentTime + ", "
                    + "updatedAt:0, "
                    + "deleted:false"
                    + "} )";

            if ((house.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_SELL) || house.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_BOTH)) && house.getSellInformation() != null) {
                qString += " ,(p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(s:SellInformation  {"
                        + "paymentStatus:'" + house.getSellInformation().getPaymentStatus() + "',"
                        + "deedStatus:'" + house.getSellInformation().getDeedStatus() + "',"
                        + "managementFee:" + house.getSellInformation().getManagementFee() + ","
                        + "includingSinkingFund: " + house.getSellInformation().isIncludingSinkingFund() + ", "
                        + "sinkingFund:" + house.getSellInformation().getSinkingFund() + ""
                        + "} )";
            }

            if ((house.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_RENT) || house.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_BOTH)) && house.getRentInformation() != null) {
                qString += " ,(p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(r:RentInformation  {"
                        + "paymentStatus:'" + house.getRentInformation().getPaymentStatus() + "',"
                        + "onlyForeigners:" + house.getRentInformation().isOnlyForeigners() + ","
                        + "minimumTermMonths:" + house.getRentInformation().getMinimumTermMonths() + ","
                        + "rentInAdvanceMonth:" + house.getRentInformation().getRentInAdvanceMonth() + ","
                        + "securityDeposit:" + house.getRentInformation().getSecurityDeposit() + ","
                        + "rentFee:" + house.getRentInformation().getRentFee() + ","
                        + "includeManagementFee:" + house.getRentInformation().isIncludeManagementFee() + ","
                        + "managementFee:" + house.getRentInformation().getManagementFee() + ","
                        + "negotiable: " + house.getRentInformation().isNegotiable() + ", "
                        + "includingSinkingFund: " + house.getRentInformation().isIncludingSinkingFund() + ", "
                        + "sinkingFund:" + house.getRentInformation().getSinkingFund() + ""
                        + "} )";
            }

            if (!predefinedDocuments.isEmpty()) {
                for (int i = 0; i < predefinedDocuments.size(); i++) {
                    DOPredefinedDocument predefinedDocument = predefinedDocuments.get(i);
                    String preferedId = UUID.randomUUID().toString();
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_DOCUMENT + "]->(:Document {documentId:'" + preferedId + "', referenceId:'" + house.getPid() + "', remark:'', name:'" + predefinedDocument.getDocumentName() + "',description:'" + predefinedDocument.getDocumentDescription() + "',type:'" + predefinedDocument.getPropertyClass() + "_" + predefinedDocument.getTransactionType() + "',status:'" + DataUtil.STATUS_NEW + "',accepted: false ,received:false,predefined:true,sortIndex:" + i + ", createdAt : " + currentTime + ", updatedAt : 0}  )";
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
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_FLOOR + "]->(:HouseFloor  {name:'" + floor.getName() + "', ground:'" + floor.getGround() + "', noOfBedRooms:" + floor.getNoOfBedRooms() + ", noOfAttachedBathrooms:" + floor.getNoOfAttachedBathrooms() + ", noOfACs:" + floor.getNoOfACs() + "} )";
                }
            }

//            if (!house.getIndoorFeatures().isEmpty()) {
//                for (DOSelect indoorFeature : house.getIndoorFeatures()) {
//                    qString += ",(h) -[:" + DAOCommonDataUtil.R_INDOOR_FEATURES + "]->(:Select  {name:'" + indoorFeature.getName() + "', selected:" + indoorFeature.isSelected() + ", checkBoxVisible:" + indoorFeature.isCheckBoxVisible() + "} )";
//                }
//            }
//
//            if (!house.getOtherAmenities().isEmpty()) {
//                for (DOSelect otherAmenitie : house.getOtherAmenities()) {
//                    qString += ",(h) -[:" + DAOCommonDataUtil.R_OTHER_AMENITIES + "]->(:Select  {name:'" + otherAmenitie.getName() + "', selected:" + otherAmenitie.isSelected() + ", checkBoxVisible:" + otherAmenitie.isCheckBoxVisible() + "} )";
//                }
//            }
//
//            if (!house.getSportingAndRecreational().isEmpty()) {
//                for (DOSelect sportingAndRecreational : house.getSportingAndRecreational()) {
//                    qString += ",(h) -[:" + DAOCommonDataUtil.R_SPORTING_AND_RECREATIONAL + "]->(:Select  {name:'" + sportingAndRecreational.getName() + "', selected:" + sportingAndRecreational.isSelected() + ", checkBoxVisible:" + sportingAndRecreational.isCheckBoxVisible() + "} )";
//                }
//            }
            if (!house.getAttachedPhotos().isEmpty()) {
                for (DODocument attachedPhoto : house.getAttachedPhotos()) {
                    qString += " WITH h MATCH (ap:Document {documentId: '" + attachedPhoto.getDocumentId() + "'}) SET ap.sortIndex = " + attachedPhoto.getSortIndex() + " CREATE (h)-[:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]->(ap)";
                }
            }

            if (!house.getSellerId().isEmpty()) {
                qString += "  WITH h MATCH (s:Seller {sellerId:'" + house.getSellerId() + "'}) CREATE (h)-[:" + DAOCommonDataUtil.R_SELLER + "]->(s)";
            }

            final String queryString = qString;
            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString);
                    return null;
                });
            }

            return house.getPid();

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
     * @param noOfBathRooms
     * @throws CustomException
     */
    @Override
    public void update(DOHouse house, int noOfRooms, int noOfBathRooms) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            String deleteQString = "MATCH (h:House {pid:'" + house.getPid() + "'}) -[HAS_PROPERTY]-> (pr:Property) "
                    + "OPTIONAL MATCH (h) -[:" + DAOCommonDataUtil.R_LANDMARK + "]-(d1:Distance)"
                    + " OPTIONAL MATCH (h) -[:" + DAOCommonDataUtil.R_TOWN + "]->(d2:Distance)"
                    + " OPTIONAL MATCH (h) -[:" + DAOCommonDataUtil.R_BUS_STOP + "]->(d3:Distance)"
                    + " OPTIONAL MATCH (h) -[:" + DAOCommonDataUtil.R_RAILWAY_STATION + "]->(d4:Distance)"
                    + " OPTIONAL MATCH (h) -[:" + DAOCommonDataUtil.R_METRO_STATION + "]->(d5:Distance)"
                    + " OPTIONAL MATCH (h) -[:" + DAOCommonDataUtil.R_FLOOR + "]->(fl:HouseFloor)"
                    //                    + " OPTIONAL MATCH (h) -[:" + DAOCommonDataUtil.R_INDOOR_FEATURES + "]->(if:Select)"
                    //                    + " OPTIONAL MATCH (h) -[:" + DAOCommonDataUtil.R_OTHER_AMENITIES + "]->(oa:Select)"
                    //                    + " OPTIONAL MATCH (h) -[:" + DAOCommonDataUtil.R_SPORTING_AND_RECREATIONAL + "]->(sr:Select)"
                    + " OPTIONAL MATCH (h) -[r_s:" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller)"
                    + " OPTIONAL MATCH (h) -[r_ap:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]->(ap:Document)"
                    + " OPTIONAL MATCH (h) -[r_d:" + DAOCommonDataUtil.R_DOCUMENT + "]->(d:Document)"
                    + " OPTIONAL MATCH (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(si:SellInformation)"
                    + " OPTIONAL MATCH (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(r:RentInformation)"
                    + " WHERE d.predefined = false "
                    + " DELETE r_ap,r_d,r_s "
                    + " DETACH DELETE  d1,d2,d3,d4,d5,fl,r,si";

            String qString = "MATCH (h:House {pid:'" + house.getPid() + "'}),(p:Property {pid:'" + house.getPid() + "'}) "
                    + "SET  h.name = '" + house.getName() + "', "
                    + "h.address = '" + house.getAddress() + "', "
                    + "h.description = '" + house.getDescription() + "', "
                    + "h.localAuthorityArea = '" + house.getLocalAuthorityArea() + "', "
                    + "h.furniture = '" + house.getFurniture() + "', "
                    + "h.houseAreaSqft = " + house.getHouseAreaSqft() + ", "
                    + "h.landAreaPerch = " + house.getLandAreaPerch() + ", "
                    + "h.houseDirection = '" + house.getHouseDirection() + "', "
                    + "h.noOfFloors = " + house.getNoOfFloors() + ", "
                    + "h.noOfOtherBathrooms = " + house.getNoOfOtherBathrooms() + ", "
                    + "h.noOfCoveredParkings = " + house.getNoOfCoveredParkings() + ", "
                    + "h.noOfUnCoveredParkings = " + house.getNoOfUnCoveredParkings() + ", "
                    + "h.hotWater = '" + house.getHotWater() + "', "
                    + "h.electricity = '" + house.getElectricity() + "', "
                    + "h.condition = '" + house.getCondition() + "', "
                    + "h.accessRoad = '" + house.getAccessRoad() + "', "
                    + "h.roadWidth = " + house.getRoadWidth() + ", "
                    + "h.application = '" + house.getApplication() + "', "
                    + "h.views = " + gson.toJson(house.getViews()) + ", "
                    + "h.noOfRooms = " + noOfRooms + ", "
                    + "h.noOfBathRooms = " + noOfBathRooms + ", "
                    + "h.indoorFeatures = '" + gson.toJson(house.getIndoorFeatures()) + "', "
                    + "h.indoorFeaturesArr = " + gson.toJson(house.getIndoorFeaturesArr()) + ", "
                    + "h.otherAmenities = '" + gson.toJson(house.getOtherAmenities()) + "', "
                    + "h.otherAmenitiesArr = " + gson.toJson(house.getOtherAmenitiesArr()) + ", "
                    + "h.sportingAndRecreational = '" + gson.toJson(house.getSportingAndRecreational()) + "', "
                    + "h.sportingAndRecreationalArr = " + gson.toJson(house.getSportingAndRecreationalArr()) + ", "
                    + "h.inspectionPersonName = '" + house.getInspectionPersonName() + "', "
                    + "h.inspectionInstruction = '" + house.getInspectionInstruction() + "', "
                    + "h.inspectionPersonContact = '" + house.getInspectionPersonContact() + "', "
                    + "p.sellerId = '" + house.getSellerId() + "', "
                    + "p.locationLatitude = " + house.getLocationLatitude() + ", "
                    + "p.locationLongitude = " + house.getLocationLongitude() + ", "
                    + "p.locationCity = '" + house.getLocationCity() + "', "
                    + "p.rentAgentId = '" + house.getRentAgentId() + "', "
                    + "p.sellAgentId = '" + house.getSellAgentId() + "', "
                    + "p.ownership = '" + house.getOwnership() + "', "
                    + "p.owners = '" + house.getOwners() + "', "
                    + "p.note = '" + house.getNote() + "', "
                    + "p.propertyClass = '" + house.getPropertyClass() + "', "
                    + "p.previewImageUrl='" + house.getPreviewImageUrl() + "', "
                    + "p.managementFee = " + house.getManagementFee() + ", "
                    + "p.rentOrSell = '" + house.getRentOrSell() + "', "
                    + "p.exclusive = " + house.isExclusive() + ", "
                    + "p.updatedAt = " + currentTime;

            if ((house.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_SELL) || house.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_BOTH)) && house.getSellInformation() != null) {
                qString += " CREATE (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(:SellInformation  {"
                        + "paymentStatus:'" + house.getSellInformation().getPaymentStatus() + "',"
                        + "deedStatus:'" + house.getSellInformation().getDeedStatus() + "',"
                        + "managementFee:" + house.getSellInformation().getManagementFee() + ","
                        + "includingSinkingFund: " + house.getSellInformation().isIncludingSinkingFund() + ", "
                        + "sinkingFund:" + house.getSellInformation().getSinkingFund() + ""
                        + "} )";
            }

            if ((house.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_RENT) || house.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_BOTH)) && house.getRentInformation() != null) {
                qString += " CREATE (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(:RentInformation  {"
                        + "paymentStatus:'" + house.getRentInformation().getPaymentStatus() + "',"
                        + "onlyForeigners:" + house.getRentInformation().isOnlyForeigners() + ","
                        + "minimumTermMonths:" + house.getRentInformation().getMinimumTermMonths() + ","
                        + "rentInAdvanceMonth:" + house.getRentInformation().getRentInAdvanceMonth() + ","
                        + "securityDeposit:" + house.getRentInformation().getSecurityDeposit() + ","
                        + "rentFee:" + house.getRentInformation().getRentFee() + ","
                        + "includeManagementFee:" + house.getRentInformation().isIncludeManagementFee() + ","
                        + "managementFee:" + house.getRentInformation().getManagementFee() + ","
                        + "negotiable: " + house.getRentInformation().isNegotiable() + ", "
                        + "includingSinkingFund: " + house.getRentInformation().isIncludingSinkingFund() + ", "
                        + "sinkingFund:" + house.getRentInformation().getSinkingFund() + ""
                        + "} )";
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
                    qString += ",(h) -[:" + DAOCommonDataUtil.R_FLOOR + "]->(:HouseFloor  {name:'" + floor.getName() + "', ground:'" + floor.getGround() + "', noOfBedRooms:" + floor.getNoOfBedRooms() + ", noOfAttachedBathrooms:" + floor.getNoOfAttachedBathrooms() + ", noOfACs:" + floor.getNoOfACs() + "} )";
                }
            }

//            if (!house.getIndoorFeatures().isEmpty()) {
//                for (DOSelect indoorFeature : house.getIndoorFeatures()) {
//                    qString += ",(h) -[:" + DAOCommonDataUtil.R_INDOOR_FEATURES + "]->(:Select  {name:'" + indoorFeature.getName() + "', selected:" + indoorFeature.isSelected() + ", checkBoxVisible:" + indoorFeature.isCheckBoxVisible() + "} )";
//                }
//            }
//
//            if (!house.getOtherAmenities().isEmpty()) {
//                for (DOSelect otherAmenitie : house.getOtherAmenities()) {
//                    qString += ",(h) -[:" + DAOCommonDataUtil.R_OTHER_AMENITIES + "]->(:Select  {name:'" + otherAmenitie.getName() + "', selected:" + otherAmenitie.isSelected() + ", checkBoxVisible:" + otherAmenitie.isCheckBoxVisible() + "} )";
//                }
//            }
//
//            if (!house.getSportingAndRecreational().isEmpty()) {
//                for (DOSelect sportingAndRecreational : house.getSportingAndRecreational()) {
//                    qString += ",(h) -[:" + DAOCommonDataUtil.R_SPORTING_AND_RECREATIONAL + "]->(:Select  {name:'" + sportingAndRecreational.getName() + "', selected:" + sportingAndRecreational.isSelected() + ", checkBoxVisible:" + sportingAndRecreational.isCheckBoxVisible() + "} )";
//                }
//            }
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

            if (!house.getSellerId().isEmpty()) {
                qString += "  WITH h MATCH (s:Seller {sellerId:'" + house.getSellerId() + "'}) CREATE (h)-[:" + DAOCommonDataUtil.R_SELLER + "]->(s)";
            }

            final String queryString = qString;
            System.out.println(deleteQString);
            try (Session session = dbFactory.getSession()) {

                session.executeWrite(tx -> {
                    tx.run(deleteQString);
                    return null;
                });

                session.executeWrite(tx -> {
                    tx.run(queryString);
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
            String queryString = "MATCH (h:House )-[HAS_PROPERTY]-> (p:Property) OPTIONAL MATCH (h)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller)  OPTIONAL MATCH (sa:Agent {agentId: p.sellAgentId}) OPTIONAL MATCH (ra:Agent {agentId: p.rentAgentId}) WITH h,p,s,sa,ra WHERE h.pid = '" + pid + "' RETURN h,p,s,sa,ra ";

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
                        }
                        if (!sellAgentValue.isNull()) {
                            house.setSellAgentName(sellAgentValue.get("fullName").asString());
                            house.setSellAgentMobile(sellAgentValue.get("mobileNumber").asString());
                        }

                        if (!rentAgentValue.isNull()) {
                            house.setRentAgentName(rentAgentValue.get("fullName").asString());
                            house.setRentAgetMobile(rentAgentValue.get("mobileNumber").asString());
                        }

//                        break;
                    }
                    if (house != null) {
                        String landmarkQueryString = "MATCH (h:House {pid: '" + house.getPid() + "'}) -[:" + DAOCommonDataUtil.R_LANDMARK + "]-(d:Distance) RETURN d";
                        result = (Result) tx.run(landmarkQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            house.getLandmarks().add(DAODataFillUtil.getDistance(vData));
                        }

                        String townQueryString = "MATCH (ap:House {pid: '" + house.getPid() + "'}) -[:" + DAOCommonDataUtil.R_TOWN + "]-(d:Distance) RETURN d";
                        result = (Result) tx.run(townQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            house.getTowns().add(DAODataFillUtil.getDistance(vData));
                        }

                        String busStopQueryString = "MATCH (ap:House {pid: '" + house.getPid() + "'}) -[:" + DAOCommonDataUtil.R_BUS_STOP + "]-(d:Distance) RETURN d";
                        result = (Result) tx.run(busStopQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            house.getBusStops().add(DAODataFillUtil.getDistance(vData));
                        }

                        String railwayStationQueryString = "MATCH (ap:House {pid: '" + house.getPid() + "'}) -[:" + DAOCommonDataUtil.R_RAILWAY_STATION + "]-(d:Distance) RETURN d";
                        result = (Result) tx.run(railwayStationQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            house.getRailwayStations().add(DAODataFillUtil.getDistance(vData));
                        }

                        String metroStationQueryString = "MATCH (ap:House {pid: '" + house.getPid() + "'}) -[:" + DAOCommonDataUtil.R_METRO_STATION + "]-(d:Distance) RETURN d";
                        result = (Result) tx.run(metroStationQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            house.getMetroStations().add(DAODataFillUtil.getDistance(vData));
                        }

                        String documentQueryString = "MATCH (h:House {pid:'" + house.getPid() + "'}) -[:" + DAOCommonDataUtil.R_DOCUMENT + "]-(d:Document) RETURN d";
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

//                        String facilityQueryString = "MATCH (h:House {pid:'" + house.getPid() + "'}) -[:" + DAOCommonDataUtil.R_INDOOR_FEATURES + "]-(s1:Select) RETURN s1";
//                        result = (Result) tx.run(facilityQueryString);
//                        while (result.hasNext()) {
//                            Value vData = result.next().fields().get(0).value();
//                            house.getIndoorFeatures().add(DAODataFillUtil.getSelect(vData));
//                        }
//
//                        facilityQueryString = "MATCH (h:House {pid:'" + house.getPid() + "'}) -[:" + DAOCommonDataUtil.R_OTHER_AMENITIES + "]-(s2:Select) RETURN s2";
//                        result = (Result) tx.run(facilityQueryString);
//                        while (result.hasNext()) {
//                            Value vData = result.next().fields().get(0).value();
//                            house.getOtherAmenities().add(DAODataFillUtil.getSelect(vData));
//                        }
//
//                        facilityQueryString = "MATCH (h:House {pid:'" + house.getPid() + "'}) -[:" + DAOCommonDataUtil.R_SPORTING_AND_RECREATIONAL + "]-(s3:Select) RETURN s3";
//                        result = (Result) tx.run(facilityQueryString);
//                        while (result.hasNext()) {
//                            Value vData = result.next().fields().get(0).value();
//                            house.getSportingAndRecreational().add(DAODataFillUtil.getSelect(vData));
//                        }
                        String attachPhotosQueryString = "MATCH (h:House {pid:'" + house.getPid() + "'}) -[:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]-(d:Document) RETURN d order by d.sortIndex";
                        result = (Result) tx.run(attachPhotosQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            house.getAttachedPhotos().add(DAODataFillUtil.getDocument(vData));
                        }

                        if (house.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_RENT) || house.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_BOTH)) {
                            String rentQueryString = "MATCH (p:Property {pid:'" + house.getPid() + "'}) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(r:RentInformation) RETURN r";
                            result = (Result) tx.run(rentQueryString);
                            while (result.hasNext()) {
                                Value vData = result.next().fields().get(0).value();
                                house.setRentInformation(DAODataFillUtil.getRentInformation(vData));
                            }
                        }

                        if (house.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_SELL) || house.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_BOTH)) {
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
            String queryString = "MATCH (h:" + label + ")-[HAS_PROPERTY]-> (p:Property) OPTIONAL MATCH (h)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) OPTIONAL MATCH (sa:Agent {agentId: p.sellAgentId}) OPTIONAL MATCH (ra:Agent {agentId: p.rentAgentId}) WITH h,p,s,sa,ra,s.fullName as sellerName,ra.fullName as rentAgentName,sa.fullName as sellAgentName WHERE p.deleted = false ";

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

                ArrayList<DOHouse> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {
                    DOHouse house;

                    Result result = (Result) tx.run(sql);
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
                        }
                        if (!sellAgentValue.isNull()) {
                            house.setSellAgentName(sellAgentValue.get("fullName").asString());
                            house.setSellAgentMobile(sellAgentValue.get("mobileNumber").asString());
                        }

                        if (!rentAgentValue.isNull()) {
                            house.setRentAgentName(rentAgentValue.get("fullName").asString());
                            house.setRentAgetMobile(rentAgentValue.get("mobileNumber").asString());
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
            String queryString = "MATCH (h:" + label + ")-[HAS_PROPERTY]-> (p:Property) OPTIONAL MATCH (h)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) WITH h,p,s,s.fullName as sellerName WHERE p.deleted = false ";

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
