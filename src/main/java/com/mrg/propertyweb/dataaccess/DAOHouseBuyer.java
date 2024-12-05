/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.google.gson.Gson;
import com.mrg.propertyweb.dataaccess.util.DAOCommonDataUtil;
import com.mrg.propertyweb.dataaccess.util.DAODataFillUtil;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOHouseBuyerRequirement;
import com.mrg.propertyweb.dataobject.DOLocation;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.exceptions.DatabaseException;
import java.time.Instant;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.neo4j.driver.Value;

/**
 *
 * @author Suranga
 */
public class DAOHouseBuyer implements IDAOHouseBuyer {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    IDbFactory dbFactory;
    Gson gson;

    DAOHouseBuyer(IDbFactory db) {
        dbFactory = db;
        gson = new Gson();
    }

    @Override
    public String createBuyerRequirement(DOHouseBuyerRequirement buyerRequirement) throws CustomException {
        try {

            String id = UUID.randomUUID().toString();

            long currentTime = Instant.now().getEpochSecond();

            String qString = "CREATE (br:BuyerRequirement {"
                    + "buyerRequirementId:'" + id + "', "
                    + "buyerId:'" + buyerRequirement.getBuyerId() + "', "
                    + "name:'" + buyerRequirement.getName() + "', "
                    + "propertyClass:'" + buyerRequirement.getPropertyClass() + "', "
                    + "transactionType:'" + buyerRequirement.getTransactionType() + "', "
                    + "createdAt:" + currentTime + ", "
                    + "updatedAt:0, "
                    + "deleted:false"
                    + "})"
                    + " -[:" + DAOCommonDataUtil.R_BUYER_REQUIREMENT + "]->"
                    + "(abr:HouseBuyerRequirement  {"
                    + "sqftAreaFilter:" + buyerRequirement.isSqftAreaFilter() + ", "
                    + "sqftAreaMin:" + buyerRequirement.getSqftAreaMin() + ", "
                    + "sqftAreaMax:" + buyerRequirement.getSqftAreaMax() + ", "
                    + "landAreaPerchFilter:" + buyerRequirement.isLandAreaPerchFilter() + ", "
                    + "landAreaPerchMin:" + buyerRequirement.getLandAreaPerchMin() + ", "
                    + "landAreaPerchMax:" + buyerRequirement.getLandAreaPerchMax() + ", "
                    + "rentOrBuyingCostFilter:" + buyerRequirement.isRentOrBuyingCostFilter() + ", "
                    + "rentOrBuyingCostMin:" + buyerRequirement.getRentOrBuyingCostMin() + ", "
                    + "rentOrBuyingCostMax:" + buyerRequirement.getRentOrBuyingCostMax() + ", "
                    + "foreignersOnly:" + buyerRequirement.isForeignersOnly() + ", "
                    + "electricityFilter:" + buyerRequirement.isElectricityFilter() + ", "
                    + "electricity:" + gson.toJson(buyerRequirement.getElectricity()) + ", "
                    + "furnishing:" + gson.toJson(buyerRequirement.getFurnishing()) + ", "
                    + "hotWater:" + buyerRequirement.isHotWater() + ", "
                    + "maidsRoom:" + buyerRequirement.isMaidsRoom() + ", "
                    + "maidToiletAndBathroom:" + buyerRequirement.isMaidToiletAndBathroom() + ", "
                    + "noOfFloorsFilter:" + buyerRequirement.isNoOfFloorsFilter() + ", "
                    + "noOfFloors:" + buyerRequirement.getNoOfFloors() + ", "
                    + "noOfRoomsFilter:" + buyerRequirement.isNoOfRoomsFilter() + ", "
                    + "noOfRooms:" + buyerRequirement.getNoOfRooms() + ", "
                    + "noOfBathRoomsFilter:" + buyerRequirement.isNoOfBathRoomsFilter() + ", "
                    + "noOfBathRooms:" + buyerRequirement.getNoOfBathRooms() + ", "
                    + "noOfParkingsFilter:" + buyerRequirement.isNoOfParkingsFilter() + ", "
                    + "noOfCoveredParkings:" + buyerRequirement.getNoOfCoveredParkings() + ", "
                    + "noOfUnCoveredParkings:" + buyerRequirement.getNoOfUnCoveredParkings() + ", "
                    + "houseDirectionFilter:" + buyerRequirement.isHouseDirectionFilter() + ", "
                    + "houseDirection:" + gson.toJson(buyerRequirement.getHouseDirection())
                    + "})";

            if (!buyerRequirement.getAcceptableLocations().isEmpty()) {
                for (DOLocation location : buyerRequirement.getAcceptableLocations()) {
                    qString += ",(br) -[:" + DAOCommonDataUtil.R_LOCATION + "]->(:Location   {latitude:" + location.getLatitude() + ", longitude:" + location.getLongitude() + ", radius:" + location.getRadius() + ",cities:" + gson.toJson(location.getCities()) + "} )";
                }
            }

            final String queryString = qString;
            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString);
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

    @Override
    public void updateBuyerRequirement(DOHouseBuyerRequirement buyerRequirement) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            String deleteQString = "MATCH (br:BuyerRequirement {buyerRequirementId:'" + buyerRequirement.getBuyerRequirementId() + "'})"
                    + " OPTIONAL MATCH (br) -[:" + DAOCommonDataUtil.R_BUYER_REQUIREMENT + "]-(abr:HouseBuyerRequirement)"
                    + " OPTIONAL MATCH (br) -[:" + DAOCommonDataUtil.R_LOCATION + "]-(l:Location)"
                    + " DETACH DELETE abr,l";

            String qString = "MATCH (br:BuyerRequirement {buyerRequirementId:'" + buyerRequirement.getBuyerRequirementId() + "'}) "
                    + "SET  br.name = '" + buyerRequirement.getName() + "', "
                    + "br.transactionType = '" + buyerRequirement.getTransactionType() + "', "
                    + "br.updatedAt = " + currentTime;

            qString += " CREATE (br) -[:" + DAOCommonDataUtil.R_BUYER_REQUIREMENT + "]->(:HouseBuyerRequirement  {"
                    + "sqftAreaFilter:" + buyerRequirement.isSqftAreaFilter() + ", "
                    + "sqftAreaMin:" + buyerRequirement.getSqftAreaMin() + ", "
                    + "sqftAreaMax:" + buyerRequirement.getSqftAreaMax() + ", "
                    + "landAreaPerchFilter:" + buyerRequirement.isLandAreaPerchFilter() + ", "
                    + "landAreaPerchMin:" + buyerRequirement.getLandAreaPerchMin() + ", "
                    + "landAreaPerchMax:" + buyerRequirement.getLandAreaPerchMax() + ", "
                    + "rentOrBuyingCostFilter:" + buyerRequirement.isRentOrBuyingCostFilter() + ", "
                    + "rentOrBuyingCostMin:" + buyerRequirement.getRentOrBuyingCostMin() + ", "
                    + "rentOrBuyingCostMax:" + buyerRequirement.getRentOrBuyingCostMax() + ", "
                    + "foreignersOnly:" + buyerRequirement.isForeignersOnly() + ", "
                    + "electricityFilter:" + buyerRequirement.isElectricityFilter() + ", "
                    + "electricity:" + gson.toJson(buyerRequirement.getElectricity()) + ", "
                    + "furnishing:" + gson.toJson(buyerRequirement.getFurnishing()) + ", "
                    + "hotWater:" + buyerRequirement.isHotWater() + ", "
                    + "maidsRoom:" + buyerRequirement.isMaidsRoom() + ", "
                    + "maidToiletAndBathroom:" + buyerRequirement.isMaidToiletAndBathroom() + ", "
                    + "noOfFloorsFilter:" + buyerRequirement.isNoOfFloorsFilter() + ", "
                    + "noOfFloors:" + buyerRequirement.getNoOfFloors() + ", "
                    + "noOfRoomsFilter:" + buyerRequirement.isNoOfRoomsFilter() + ", "
                    + "noOfRooms:" + buyerRequirement.getNoOfRooms() + ", "
                    + "noOfBathRoomsFilter:" + buyerRequirement.isNoOfBathRoomsFilter() + ", "
                    + "noOfBathRooms:" + buyerRequirement.getNoOfBathRooms() + ", "
                    + "noOfParkingsFilter:" + buyerRequirement.isNoOfParkingsFilter() + ", "
                    + "noOfCoveredParkings:" + buyerRequirement.getNoOfCoveredParkings() + ", "
                    + "noOfUnCoveredParkings:" + buyerRequirement.getNoOfUnCoveredParkings() + ", "
                    + "houseDirectionFilter:" + buyerRequirement.isHouseDirectionFilter() + ", "
                    + "houseDirection:" + gson.toJson(buyerRequirement.getHouseDirection())
                    + "} )";

            if (!buyerRequirement.getAcceptableLocations().isEmpty()) {
                for (DOLocation location : buyerRequirement.getAcceptableLocations()) {
                    qString += ",(br) -[:" + DAOCommonDataUtil.R_LOCATION + "]->(:Location   {latitude:" + location.getLatitude() + ", longitude:" + location.getLongitude() + ", radius:" + location.getRadius() + ",cities:" + gson.toJson(location.getCities()) + "} )";
                }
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

    @Override
    public DOHouseBuyerRequirement getBuyerRequirement(String buyerRequirementId) throws CustomException {
        try {
            String queryString = "MATCH (br:BuyerRequirement) WHERE br.buyerRequirementId = '" + buyerRequirementId + "' RETURN br";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOHouseBuyerRequirement apartmentBuyerRequirement = null;
                    Value vDataBuyerRequirement = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        vDataBuyerRequirement = result.next().fields().get(0).value();
                        break;
                    }
                    if (vDataBuyerRequirement != null) {

                        String apartmentBuyerRequirementQueryString = "MATCH (br:BuyerRequirement {buyerRequirementId: '" + buyerRequirementId + "'}) -[:" + DAOCommonDataUtil.R_BUYER_REQUIREMENT + "]-(abr:HouseBuyerRequirement) RETURN abr";
                        result = (Result) tx.run(apartmentBuyerRequirementQueryString);
                        while (result.hasNext()) {
                            Value vDataHouseBuyerRequirement = result.next().fields().get(0).value();
                            apartmentBuyerRequirement = DAODataFillUtil.getHouseBuyerRequirement(vDataBuyerRequirement, vDataHouseBuyerRequirement);
                            break;
                        }

                        if (apartmentBuyerRequirement != null) {
                            String locationQueryString = "MATCH (br:BuyerRequirement {buyerRequirementId: '" + buyerRequirementId + "'}) -[:" + DAOCommonDataUtil.R_LOCATION + "]-(l:Location) RETURN l";
                            result = (Result) tx.run(locationQueryString);
                            while (result.hasNext()) {
                                Value vData = result.next().fields().get(0).value();
                                apartmentBuyerRequirement.getAcceptableLocations().add(DAODataFillUtil.getLocation(vData));
                            }
                        }
                    }

                    return apartmentBuyerRequirement;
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
    public void deleteBuyerRequirement(String buyerRequirementId) throws CustomException {
        try {
            String queryString = "MATCH (a:BuyerRequirement {buyerRequirementId:'" + buyerRequirementId + "'}) SET a.deleted = true RETURN a";
            try (Session session = dbFactory.getSession()) {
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

    @Override
    public boolean isExistsByBuyerRequirementId(String buyerRequirementId) throws CustomException {
        try {
            String queryString = "MATCH (a:BuyerRequirement) WHERE a.deleted = false and  a.buyerRequirementId = '" + buyerRequirementId + "' RETURN a";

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

}
