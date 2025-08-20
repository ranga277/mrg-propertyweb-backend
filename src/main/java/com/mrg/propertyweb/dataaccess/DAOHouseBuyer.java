/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.google.gson.Gson;
import com.mrg.propertyweb.dataaccess.util.DAOCommonDataUtil;
import com.mrg.propertyweb.dataaccess.util.DAODataFillUtil;
import com.mrg.propertyweb.dataobject.DODocument;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOHouseBuyerRequirement;
import com.mrg.propertyweb.dataobject.DOHouseShare;
import com.mrg.propertyweb.dataobject.DOLocation;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.exceptions.DatabaseException;
import com.mrg.propertyweb.exceptions.InvalidInputException;
import com.mrg.propertyweb.filters.AdvancedFilterUtil;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.util.DataUtil;
import java.time.Instant;
import java.time.Year;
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

            Map<String, Object> params = new HashMap<>();
            params.put("buyerRequirementId", id);
            params.put("buyerId", buyerRequirement.getBuyerId());
            params.put("name", buyerRequirement.getName());
            params.put("propertyClass", buyerRequirement.getPropertyClass());
            params.put("categories", buyerRequirement.getCategories());
            params.put("transactionType", buyerRequirement.getTransactionType());
            params.put("createdAt", currentTime);
            params.put("updatedAt", 0);
            params.put("deleted", false);

            params.put("sqftAreaFilter", buyerRequirement.isSqftAreaFilter());
            params.put("sqftAreaMin", buyerRequirement.getSqftAreaMin());
            params.put("sqftAreaMax", buyerRequirement.getSqftAreaMax());
            params.put("landAreaPerchFilter", buyerRequirement.isLandAreaPerchFilter());
            params.put("landAreaPerchMin", buyerRequirement.getLandAreaPerchMin());
            params.put("landAreaPerchMax", buyerRequirement.getLandAreaPerchMax());
            params.put("budgetFilter", buyerRequirement.isBudgetFilter());
            params.put("budgetMin", buyerRequirement.getBudgetMin());
            params.put("budgetMax", buyerRequirement.getBudgetMax());
            params.put("expectedBudget", buyerRequirement.getExpectedBudget());
            params.put("age", buyerRequirement.getAge());
            params.put("foreignersOnly", buyerRequirement.isForeignersOnly());
            params.put("electricity", buyerRequirement.getElectricity());
            params.put("condition", buyerRequirement.getCondition());
            params.put("application", buyerRequirement.getApplication());
            params.put("houseDirection", buyerRequirement.getHouseDirection());
            params.put("views", buyerRequirement.getViews());
            params.put("addressTowns", buyerRequirement.getAddressTowns());
            params.put("accessRoad", buyerRequirement.getAccessRoad());
            params.put("furnishing", buyerRequirement.getFurnishing());
            params.put("hotWater", buyerRequirement.isHotWater());
            params.put("maidsRoom", buyerRequirement.isMaidsRoom());
            params.put("maidToiletAndBathroom", buyerRequirement.isMaidToiletAndBathroom());
            params.put("noOfFloorsFilter", buyerRequirement.isNoOfFloorsFilter());
            params.put("noOfFloors", buyerRequirement.getNoOfFloors());
            params.put("noOfRoomsFilter", buyerRequirement.isNoOfRoomsFilter());
            params.put("noOfRooms", buyerRequirement.getNoOfRooms());
            params.put("noOfAttachedBathroomsFilter", buyerRequirement.isNoOfAttachedBathroomsFilter());
            params.put("noOfAttachedBathrooms", buyerRequirement.getNoOfAttachedBathrooms());
            params.put("noOfParkingsFilter", buyerRequirement.isNoOfParkingsFilter());
            params.put("noOfCoveredParkings", buyerRequirement.getNoOfCoveredParkings());
            params.put("noOfUnCoveredParkings", buyerRequirement.getNoOfUnCoveredParkings());
            params.put("locationVerified", buyerRequirement.isLocationVerified());
            params.put("recommended", buyerRequirement.isRecommended());

            String qString = "CREATE (br:BuyerRequirement {"
                    + "buyerRequirementId:$buyerRequirementId,"
                    + "buyerId:$buyerId,"
                    + "name:$name,"
                    + "propertyClass:$propertyClass,"
                    + "categories:$categories,"
                    + "transactionType:$transactionType,"
                    + "locationVerified:$locationVerified,"
                    + "recommended:$recommended,"
                    + "createdAt:$createdAt,"
                    + "updatedAt:$updatedAt,"
                    + "deleted:$deleted"
                    + "})"
                    + " -[:" + DAOCommonDataUtil.R_BUYER_REQUIREMENT + "]->"
                    + "(abr:HouseBuyerRequirement {"
                    + "sqftAreaFilter:$sqftAreaFilter,"
                    + "sqftAreaMin:$sqftAreaMin,"
                    + "sqftAreaMax:$sqftAreaMax,"
                    + "landAreaPerchFilter:$landAreaPerchFilter,"
                    + "landAreaPerchMin:$landAreaPerchMin,"
                    + "landAreaPerchMax:$landAreaPerchMax,"
                    + "budgetFilter:$budgetFilter,"
                    + "budgetMin:$budgetMin,"
                    + "budgetMax:$budgetMax,"
                    + "expectedBudget:$expectedBudget,"
                    + "age:$age,"
                    + "foreignersOnly:$foreignersOnly,"
                    + "electricity:$electricity,"
                    + "condition:$condition,"
                    + "application:$application,"
                    + "houseDirection:$houseDirection,"
                    + "views:$views,"
                    + "addressTowns:$addressTowns,"
                    + "accessRoad:$accessRoad,"
                    + "furnishing:$furnishing,"
                    + "hotWater:$hotWater,"
                    + "maidsRoom:$maidsRoom,"
                    + "maidToiletAndBathroom:$maidToiletAndBathroom,"
                    + "noOfFloorsFilter:$noOfFloorsFilter,"
                    + "noOfFloors:$noOfFloors,"
                    + "noOfRoomsFilter:$noOfRoomsFilter,"
                    + "noOfRooms:$noOfRooms,"
                    + "noOfAttachedBathroomsFilter:$noOfAttachedBathroomsFilter,"
                    + "noOfAttachedBathrooms:$noOfAttachedBathrooms,"
                    + "noOfParkingsFilter:$noOfParkingsFilter,"
                    + "noOfCoveredParkings:$noOfCoveredParkings,"
                    + "noOfUnCoveredParkings:$noOfUnCoveredParkings"
                    + "})";

            for (DODocument attachment : buyerRequirement.getAttachments()) {
                qString += " WITH br MATCH (d:Document {documentId: '" + attachment.getDocumentId() + "'}) CREATE (br)-[:" + DAOCommonDataUtil.R_ATTACHMENT + "]->(d)";
            }

            if (!buyerRequirement.getAcceptableLocations().isEmpty()) {
                for (DOLocation location : buyerRequirement.getAcceptableLocations()) {
                    if (location.getName() == null) {
                        location.setName("");
                    }
                    if (location.getProvince() == null) {
                        location.setProvince("");
                    }
                    if (location.getDistrict() == null) {
                        location.setDistrict("");
                    }
                    if (location.getDsDivision() == null) {
                        location.setDsDivision("");
                    }
                    qString += ",(br) -[:" + DAOCommonDataUtil.R_LOCATION + "]->(:Location   "
                            + "{latitude:" + location.getLatitude()
                            + ", longitude:" + location.getLongitude()
                            + ", name:'" + location.getName() + "'"
                            + ", province:'" + location.getProvince() + "'"
                            + ", district:'" + location.getDistrict() + "'"
                            + ", dsDivision:'" + location.getDsDivision() + "'"
                            + ", radius:" + location.getRadius()
                            + ",cities:" + gson.toJson(location.getCities()) + "} )";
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

    @Override
    public void updateBuyerRequirement(DOHouseBuyerRequirement buyerRequirement) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            String deleteQString = "MATCH (br:BuyerRequirement {buyerRequirementId:'" + buyerRequirement.getBuyerRequirementId() + "'})"
                    + " OPTIONAL MATCH (br) -[:" + DAOCommonDataUtil.R_BUYER_REQUIREMENT + "]-(abr:HouseBuyerRequirement)"
                    + " OPTIONAL MATCH (br) -[r_d:" + DAOCommonDataUtil.R_ATTACHMENT + "]-(d:Document)"
                    + " OPTIONAL MATCH (br) -[:" + DAOCommonDataUtil.R_LOCATION + "]-(l:Location)"
                    + " DELETE r_d "
                    + " DETACH DELETE abr,l";

            Map<String, Object> params = new HashMap<>();
            params.put("categories", buyerRequirement.getCategories());
            params.put("buyerRequirementId", buyerRequirement.getBuyerRequirementId());
            params.put("name", buyerRequirement.getName());
            params.put("transactionType", buyerRequirement.getTransactionType());
            params.put("updatedAt", currentTime);
            params.put("sqftAreaFilter", buyerRequirement.isSqftAreaFilter());
            params.put("sqftAreaMin", buyerRequirement.getSqftAreaMin());
            params.put("sqftAreaMax", buyerRequirement.getSqftAreaMax());
            params.put("landAreaPerchFilter", buyerRequirement.isLandAreaPerchFilter());
            params.put("landAreaPerchMin", buyerRequirement.getLandAreaPerchMin());
            params.put("landAreaPerchMax", buyerRequirement.getLandAreaPerchMax());
            params.put("budgetFilter", buyerRequirement.isBudgetFilter());
            params.put("budgetMin", buyerRequirement.getBudgetMin());
            params.put("budgetMax", buyerRequirement.getBudgetMax());
            params.put("expectedBudget", buyerRequirement.getExpectedBudget());
            params.put("age", buyerRequirement.getAge());
            params.put("foreignersOnly", buyerRequirement.isForeignersOnly());
            params.put("electricity", buyerRequirement.getElectricity());
            params.put("condition", buyerRequirement.getCondition());
            params.put("application", buyerRequirement.getApplication());
            params.put("houseDirection", buyerRequirement.getHouseDirection());
            params.put("views", buyerRequirement.getViews());
            params.put("addressTowns", buyerRequirement.getAddressTowns());
            params.put("accessRoad", buyerRequirement.getAccessRoad());
            params.put("furnishing", buyerRequirement.getFurnishing());
            params.put("hotWater", buyerRequirement.isHotWater());
            params.put("maidsRoom", buyerRequirement.isMaidsRoom());
            params.put("maidToiletAndBathroom", buyerRequirement.isMaidToiletAndBathroom());
            params.put("noOfFloorsFilter", buyerRequirement.isNoOfFloorsFilter());
            params.put("noOfFloors", buyerRequirement.getNoOfFloors());
            params.put("noOfRoomsFilter", buyerRequirement.isNoOfRoomsFilter());
            params.put("noOfRooms", buyerRequirement.getNoOfRooms());
            params.put("noOfAttachedBathroomsFilter", buyerRequirement.isNoOfAttachedBathroomsFilter());
            params.put("noOfAttachedBathrooms", buyerRequirement.getNoOfAttachedBathrooms());
            params.put("noOfParkingsFilter", buyerRequirement.isNoOfParkingsFilter());
            params.put("noOfCoveredParkings", buyerRequirement.getNoOfCoveredParkings());
            params.put("noOfUnCoveredParkings", buyerRequirement.getNoOfUnCoveredParkings());
            params.put("locationVerified", buyerRequirement.isLocationVerified());
            params.put("recommended", buyerRequirement.isRecommended());

            String qString = "MATCH (br:BuyerRequirement {"
                    + "buyerRequirementId:$buyerRequirementId}) "
                    + "SET  br.name = $name,"
                    + "br.categories = $categories,"
                    + "br.transactionType = $transactionType,"
                    + "br.locationVerified = $locationVerified,"
                    + "br.recommended = $recommended,"
                    + "br.updatedAt = $updatedAt";

            qString += " CREATE (br) -[:" + DAOCommonDataUtil.R_BUYER_REQUIREMENT + "]->(:HouseBuyerRequirement  {"
                    + "sqftAreaFilter:$sqftAreaFilter,"
                    + "sqftAreaMin:$sqftAreaMin,"
                    + "sqftAreaMax:$sqftAreaMax,"
                    + "landAreaPerchFilter:$landAreaPerchFilter,"
                    + "landAreaPerchMin:$landAreaPerchMin,"
                    + "landAreaPerchMax:$landAreaPerchMax,"
                    + "budgetFilter:$budgetFilter,"
                    + "budgetMin:$budgetMin,"
                    + "budgetMax:$budgetMax,"
                    + "expectedBudget:$expectedBudget,"
                    + "age:$age,"
                    + "foreignersOnly:$foreignersOnly,"
                    + "electricity:$electricity,"
                    + "condition:$condition,"
                    + "application:$application,"
                    + "houseDirection:$houseDirection,"
                    + "views:$views,"
                    + "addressTowns:$addressTowns,"
                    + "accessRoad:$accessRoad,"
                    + "furnishing:$furnishing,"
                    + "hotWater:$hotWater,"
                    + "maidsRoom:$maidsRoom,"
                    + "maidToiletAndBathroom:$maidToiletAndBathroom,"
                    + "noOfFloorsFilter:$noOfFloorsFilter,"
                    + "noOfFloors:$noOfFloors,"
                    + "noOfRoomsFilter:$noOfRoomsFilter,"
                    + "noOfRooms:$noOfRooms,"
                    + "noOfAttachedBathroomsFilter:$noOfAttachedBathroomsFilter,"
                    + "noOfAttachedBathrooms:$noOfAttachedBathrooms,"
                    + "noOfParkingsFilter:$noOfParkingsFilter,"
                    + "noOfCoveredParkings:$noOfCoveredParkings,"
                    + "noOfUnCoveredParkings:$noOfUnCoveredParkings"
                    + "})";

            for (DODocument attachment : buyerRequirement.getAttachments()) {
                qString += " WITH br MATCH (d:Document {documentId: '" + attachment.getDocumentId() + "'}) CREATE (br)-[:" + DAOCommonDataUtil.R_ATTACHMENT + "]->(d)";
            }
            if (!buyerRequirement.getAcceptableLocations().isEmpty()) {
                for (DOLocation location : buyerRequirement.getAcceptableLocations()) {
                    if (location.getName() == null) {
                        location.setName("");
                    }
                    if (location.getProvince() == null) {
                        location.setProvince("");
                    }
                    if (location.getDistrict() == null) {
                        location.setDistrict("");
                    }
                    if (location.getDsDivision() == null) {
                        location.setDsDivision("");
                    }
                    qString += ",(br) -[:" + DAOCommonDataUtil.R_LOCATION + "]->(:Location   "
                            + "{latitude:" + location.getLatitude()
                            + ", longitude:" + location.getLongitude()
                            + ", name:'" + location.getName() + "'"
                            + ", province:'" + location.getProvince() + "'"
                            + ", district:'" + location.getDistrict() + "'"
                            + ", dsDivision:'" + location.getDsDivision() + "'"
                            + ", radius:" + location.getRadius()
                            + ",cities:" + gson.toJson(location.getCities()) + "} )";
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

    @Override
    public DOHouseBuyerRequirement getBuyerRequirement(String buyerRequirementId) throws CustomException {
        try {
            String queryString = "MATCH (br:BuyerRequirement) WHERE br.buyerRequirementId = '" + buyerRequirementId + "' RETURN br";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOHouseBuyerRequirement houseBuyerRequirement = null;
                    Value vDataBuyerRequirement = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        vDataBuyerRequirement = result.next().fields().get(0).value();
                        break;
                    }
                    if (vDataBuyerRequirement != null) {

                        String houseBuyerRequirementQueryString = "MATCH (br:BuyerRequirement {buyerRequirementId: '" + buyerRequirementId + "'}) -[:" + DAOCommonDataUtil.R_BUYER_REQUIREMENT + "]-(abr:HouseBuyerRequirement) RETURN abr";
                        result = (Result) tx.run(houseBuyerRequirementQueryString);
                        while (result.hasNext()) {
                            Value vDataHouseBuyerRequirement = result.next().fields().get(0).value();
                            houseBuyerRequirement = DAODataFillUtil.getHouseBuyerRequirement(vDataBuyerRequirement, vDataHouseBuyerRequirement);
                            break;
                        }

                        if (houseBuyerRequirement != null) {
                            String locationQueryString = "MATCH (br:BuyerRequirement {buyerRequirementId: '" + buyerRequirementId + "'}) -[:" + DAOCommonDataUtil.R_LOCATION + "]-(l:Location) RETURN l";
                            result = (Result) tx.run(locationQueryString);
                            while (result.hasNext()) {
                                Value vData = result.next().fields().get(0).value();
                                houseBuyerRequirement.getAcceptableLocations().add(DAODataFillUtil.getLocation(vData));
                            }
                        }

                        String queryStringAttachment = "MATCH (br:BuyerRequirement {buyerRequirementId: '" + buyerRequirementId + "'}) -[:" + DAOCommonDataUtil.R_ATTACHMENT + "]-(d:Document) RETURN d ORDER BY d.createdAt";
                        Result resultAttachment = (Result) tx.run(queryStringAttachment);
                        while (resultAttachment.hasNext()) {
                            Value vData = resultAttachment.next().fields().get(0).value();
                            houseBuyerRequirement.getAttachments().add(DAODataFillUtil.getDocument(vData));
                        }

                    }

                    return houseBuyerRequirement;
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

    @Override
    public ArrayList<DOHouseShare> buyerRequirementMatchList(DOHouseBuyerRequirement houseBuyerRequirement, int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {
        try {

            String queryString = "  MATCH (h:House)-[HAS_PROPERTY]-> (p:Property) ";
            String locationString = "";
            String afterQuery = "";

            ArrayList<String> rentOrSell = new ArrayList<>();
            switch (houseBuyerRequirement.getTransactionType()) {
                case DataUtil.TRANSACTION_TYPE_BUY:
                    rentOrSell.add(DataUtil.TRANSACTION_TYPE_SELL);
                    //rentOrSell.add(DataUtil.TRANSACTION_TYPE_BOTH);

                    // queryString = queryString + " MATCH (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(si:SellInformation) WHERE p.deleted = false and p.status IN ['" + DataUtil.STATUS_READY_TO_SELL + "', '" + DataUtil.STATUS_SALE_CONFIRMED + "'] ";
                    queryString = queryString + " MATCH (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(si:SellInformation)  WHERE p.deleted = false ";
                    if (houseBuyerRequirement.isBudgetFilter()) {

                        if (houseBuyerRequirement.getBudgetMin() > 0) {
                            queryString += " and coalesce(si.price,0) >=" + houseBuyerRequirement.getBudgetMin();
                        }

                        if (houseBuyerRequirement.getBudgetMax() > 0) {
                            queryString += " and coalesce(si.price,0) <=" + houseBuyerRequirement.getBudgetMax();
                        }
                    }

                    break;
                case DataUtil.TRANSACTION_TYPE_RENT:
                    rentOrSell.add(DataUtil.TRANSACTION_TYPE_RENT);
                    //rentOrSell.add(DataUtil.TRANSACTION_TYPE_BOTH);
                    // queryString = queryString + " MATCH (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(ri:RentInformation) WHERE p.deleted = false and p.status IN ['" + DataUtil.STATUS_READY_TO_SELL + "', '" + DataUtil.STATUS_SALE_CONFIRMED + "'] ";
                    queryString = queryString + " MATCH (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(ri:RentInformation)  WHERE p.deleted = false ";
                    if (houseBuyerRequirement.isBudgetFilter()) {

                        if (houseBuyerRequirement.getBudgetMin() > 0) {
                            queryString += " and coalesce(ri.rentFee,0) >=" + houseBuyerRequirement.getBudgetMin();
                        }

                        if (houseBuyerRequirement.getBudgetMax() > 0) {
                            queryString += " and coalesce(ri.rentFee, 0) <=" + houseBuyerRequirement.getBudgetMax();
                        }
                    }

                    if (houseBuyerRequirement.isForeignersOnly()) {
                        queryString += " and ri.onlyForeigners = true ";
                    }

                    break;
                default:
                    throw new InvalidInputException("Invalid Transaction Type. Transaction Type : " + houseBuyerRequirement.getTransactionType());

            }

            if (houseBuyerRequirement.isSqftAreaFilter()) {

                if (houseBuyerRequirement.getSqftAreaMin() > 0) {
                    queryString += " and h.houseAreaSqft >=" + houseBuyerRequirement.getSqftAreaMin();
                }

                if (houseBuyerRequirement.getSqftAreaMax() > 0) {
                    queryString += " and h.houseAreaSqft <=" + houseBuyerRequirement.getSqftAreaMax();
                }
            }

            if (houseBuyerRequirement.isLandAreaPerchFilter()) {

                if (houseBuyerRequirement.getLandAreaPerchMin() > 0) {
                    queryString += " and h.landAreaPerch >=" + houseBuyerRequirement.getLandAreaPerchMin();
                }

                if (houseBuyerRequirement.getLandAreaPerchMax() > 0) {
                    queryString += " and h.landAreaPerch <=" + houseBuyerRequirement.getLandAreaPerchMax();
                }
            }

            if (!houseBuyerRequirement.getFurnishing().isEmpty()) {
                queryString += " and h.furniture in " + gson.toJson(houseBuyerRequirement.getFurnishing());
            }

            if (houseBuyerRequirement.isNoOfParkingsFilter()) {
                if (houseBuyerRequirement.getNoOfCoveredParkings() > 0) {
                    queryString += " and h.noOfCoveredParkings = " + houseBuyerRequirement.getNoOfCoveredParkings();
                }

                if (houseBuyerRequirement.getNoOfUnCoveredParkings() > 0) {
                    queryString += " and h.noOfUnCoveredParkings = " + houseBuyerRequirement.getNoOfUnCoveredParkings();
                }
            }

            if (houseBuyerRequirement.isNoOfAttachedBathroomsFilter()) {
                queryString += " and h.noOfAttachedBathrooms = " + houseBuyerRequirement.getNoOfAttachedBathrooms();
            }

            if (houseBuyerRequirement.isNoOfRoomsFilter()) {
                queryString += " and h.noOfBedrooms + h.noOfOtherRooms  = " + houseBuyerRequirement.getNoOfRooms();
            }

            if (houseBuyerRequirement.isNoOfFloorsFilter()) {
                queryString += " and h.noOfFloors = " + houseBuyerRequirement.getNoOfFloors();
            }

            if (!houseBuyerRequirement.getAge().isEmpty()) {
                int age = getIntValue(houseBuyerRequirement.getAge());
                int year = Year.now().getValue() - (age + 2);
                queryString += " and h.yearOfConstruction > " + year;
            }

            if (!houseBuyerRequirement.getHouseDirection().isEmpty()) {
                queryString += " and h.houseDirection in " + gson.toJson(houseBuyerRequirement.getHouseDirection());
            }

            if (!houseBuyerRequirement.getElectricity().isEmpty()) {
                queryString += " and h.electricity in " + gson.toJson(houseBuyerRequirement.getElectricity());
            }

            if (!houseBuyerRequirement.getCondition().isEmpty()) {
                queryString += " and h.condition in " + gson.toJson(houseBuyerRequirement.getCondition());
            }

            if (!houseBuyerRequirement.getApplication().isEmpty()) {
                //queryString += " and h.application in " + gson.toJson(houseBuyerRequirement.getApplication());
                queryString += " and any(app in " + gson.toJson(houseBuyerRequirement.getApplication()) + " where app in h.application) ";
            }

            if (!houseBuyerRequirement.getViews().isEmpty()) {
                queryString += " and any(view in " + gson.toJson(houseBuyerRequirement.getViews()) + " where view in h.views) ";
            }
            if (!houseBuyerRequirement.getAddressTowns().isEmpty()) {
                queryString += " and h.addressTown in " + gson.toJson(houseBuyerRequirement.getAddressTowns());
            }
            if (!houseBuyerRequirement.getAccessRoad().isEmpty()) {
                queryString += " and h.accessRoad in " + gson.toJson(houseBuyerRequirement.getAccessRoad());
            }

            if (houseBuyerRequirement.isHotWater()) {
                queryString += " and h.hotWater is not null and size(h.hotWater) > 0 ";
            }

            if (houseBuyerRequirement.isMaidsRoom()) {
                queryString += " and 'Maid Room' in h.indoorFeaturesArr ";
            }

            if (houseBuyerRequirement.isMaidToiletAndBathroom()) {
                queryString += " and 'Maid Toilet' in h.indoorFeaturesArr ";
            }

            if (!rentOrSell.isEmpty()) {
                queryString += " and p.rentOrSell in " + gson.toJson(rentOrSell);
            }

            if (!houseBuyerRequirement.getCategories().isEmpty()) {
                queryString += " and any(ca in " + gson.toJson(houseBuyerRequirement.getCategories()) + " where ca in p.categories)";
            }

            if (!houseBuyerRequirement.getAcceptableLocations().isEmpty()) {
                for (DOLocation acceptableLocation : houseBuyerRequirement.getAcceptableLocations()) {
                    locationString += " , point({latitude: " + acceptableLocation.getLatitude() + ", longitude: " + acceptableLocation.getLongitude() + "})";
                }
                locationString = locationString.replaceFirst(",", " WITH [") + "] AS centers ";

                afterQuery = " UNWIND centers AS center "
                        + " WITH h,p, center, point.distance(point({latitude: p.locationLatitude, longitude: p.locationLongitude}), center) AS distance "
                        + " WHERE distance <=  " + houseBuyerRequirement.getAcceptableLocations().get(0).getRadius() * 1000 + " ";
            }
            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = AdvancedFilterUtil.generateWhereClause((ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }

            queryString = locationString + queryString + afterQuery + " OPTIONAL MATCH (p) -[r:R_SHARE]-(br:BuyerRequirement{buyerRequirementId:'" + houseBuyerRequirement.getBuyerRequirementId() + "'} ) OPTIONAL MATCH (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(osi:SellInformation) OPTIONAL MATCH (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(ori:RentInformation) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) OPTIONAL MATCH (sa:Agent {agentId: p.sellAgentId}) OPTIONAL MATCH (ra:Agent {agentId: p.rentAgentId})  RETURN DISTINCT h,p,r,s,osi,ori,ra,sa ";

            if (orderFields != null && !orderFields.isEmpty()) {
                String orderStr = String.join(",", orderFields);
                queryString = queryString + "ORDER BY " + orderStr;
                if (isDescending) {
                    queryString += " DESC";
                }
            } else {
                queryString = queryString + "ORDER BY p.propertyId";
                if (isDescending) {
                    queryString += " DESC";
                }
            }
            if (limit > 0) {
                queryString = queryString + " SKIP " + skip + " LIMIT " + limit;
            }

            System.out.println("---------------------------------------queryString---------------------------------------------------------------");
            System.out.println(queryString);
            System.out.println("---------------------------------------end---------------------------------------------------------------");

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOHouseShare> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        org.neo4j.driver.Record record = result.next();
                        // Extract property and house unit nodes
                        Value propertyValue = record.get("p");
                        Value houseValue = record.get("h");
                        Value shareData = record.get("r");
                        Value rentData = record.get("ori");
                        Value sellData = record.get("osi");
                        Value sellerValue = record.get("s");
                        Value sellAgentValue = record.get("sa");
                        Value rentAgentValue = record.get("ra");
                        DOHouseShare houseShare = DAODataFillUtil.getHouseShare(houseValue, propertyValue, shareData);
                        if (!rentData.isNull()) {
                            houseShare.setRentInformation(DAODataFillUtil.getRentInformation(rentData));
                        }
                        if (!sellData.isNull()) {
                            houseShare.setSellInformation(DAODataFillUtil.getSellInformation(sellData));
                        }

                        if (!sellerValue.isNull()) {
                            houseShare.setSellerName(sellerValue.get("fullName").asString());
                            houseShare.setSellerType(sellerValue.get("type").asString());
                            houseShare.setSellerMobile(sellerValue.get("primaryContactNumber").asString());
                            houseShare.setSellerSalutation(sellerValue.get("salutation").asString());
                        }
                        if (!sellAgentValue.isNull()) {
                            houseShare.setSellAgentName(sellAgentValue.get("fullName").asString());
                            houseShare.setSellAgentSalutation(sellAgentValue.get("salutation").asString());
                            houseShare.setSellAgentMobile(sellAgentValue.get("mobileNumber").asString());
                        }

                        if (!rentAgentValue.isNull()) {
                            houseShare.setRentAgentName(rentAgentValue.get("fullName").asString());
                            houseShare.setRentAgentSalutation(rentAgentValue.get("salutation").asString());
                            houseShare.setRentAgetMobile(rentAgentValue.get("mobileNumber").asString());
                        }

                        list.add(houseShare);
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
    public int buyerRequirementMatchCount(DOHouseBuyerRequirement houseBuyerRequirement, List<DOPropertyFilter> filterData) throws CustomException {
        try {

            String queryString = "  MATCH (h:House)-[HAS_PROPERTY]-> (p:Property) ";
            String locationString = "";
            String afterQuery = "";

            ArrayList<String> rentOrSell = new ArrayList<>();
            switch (houseBuyerRequirement.getTransactionType()) {
                case DataUtil.TRANSACTION_TYPE_BUY:
                    rentOrSell.add(DataUtil.TRANSACTION_TYPE_SELL);
                    //rentOrSell.add(DataUtil.TRANSACTION_TYPE_BOTH);
                 //  queryString = queryString + " MATCH (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(si:SellInformation) WHERE p.deleted = false and p.status IN ['" + DataUtil.STATUS_READY_TO_SELL + "', '" + DataUtil.STATUS_SALE_CONFIRMED + "'] ";
                   
                    queryString = queryString + " MATCH (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(si:SellInformation) WHERE p.deleted = false ";

                    if (houseBuyerRequirement.isBudgetFilter()) {

                        if (houseBuyerRequirement.getBudgetMin() > 0) {
                            queryString += " and coalesce(si.price,0) >=" + houseBuyerRequirement.getBudgetMin();
                        }

                        if (houseBuyerRequirement.getBudgetMax() > 0) {
                            queryString += " and coalesce(si.price,0) <=" + houseBuyerRequirement.getBudgetMax();
                        }
                    }

                    break;
                case DataUtil.TRANSACTION_TYPE_RENT:
                    rentOrSell.add(DataUtil.TRANSACTION_TYPE_RENT);
                    //rentOrSell.add(DataUtil.TRANSACTION_TYPE_BOTH);
//                                        queryString = queryString + " MATCH (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(ri:RentInformation) WHERE p.deleted = false and p.status IN ['" + DataUtil.STATUS_READY_TO_SELL + "', '" + DataUtil.STATUS_SALE_CONFIRMED + "'] ";
                    queryString = queryString + " MATCH (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(ri:RentInformation)  WHERE p.deleted = false ";

                    if (houseBuyerRequirement.isBudgetFilter()) {

                        if (houseBuyerRequirement.getBudgetMin() > 0) {
                            queryString += " and coalesce(ri.rentFee,0) >=" + houseBuyerRequirement.getBudgetMin();
                        }

                        if (houseBuyerRequirement.getBudgetMax() > 0) {
                            queryString += " and coalesce(ri.rentFee, 0) <=" + houseBuyerRequirement.getBudgetMax();
                        }
                    }

                    if (houseBuyerRequirement.isForeignersOnly()) {
                        queryString += " and ri.onlyForeigners = true ";
                    }

                    break;
                default:
                    throw new InvalidInputException("Invalid Transaction Type. Transaction Type : " + houseBuyerRequirement.getTransactionType());

            }

            if (houseBuyerRequirement.isSqftAreaFilter()) {

                if (houseBuyerRequirement.getSqftAreaMin() > 0) {
                    queryString += " and h.houseAreaSqft >=" + houseBuyerRequirement.getSqftAreaMin();
                }

                if (houseBuyerRequirement.getSqftAreaMax() > 0) {
                    queryString += " and h.houseAreaSqft <=" + houseBuyerRequirement.getSqftAreaMax();
                }
            }

            if (houseBuyerRequirement.isLandAreaPerchFilter()) {

                if (houseBuyerRequirement.getLandAreaPerchMin() > 0) {
                    queryString += " and h.landAreaPerch >=" + houseBuyerRequirement.getLandAreaPerchMin();
                }

                if (houseBuyerRequirement.getLandAreaPerchMax() > 0) {
                    queryString += " and h.landAreaPerch <=" + houseBuyerRequirement.getLandAreaPerchMax();
                }
            }

            if (!houseBuyerRequirement.getFurnishing().isEmpty()) {
                queryString += " and h.furniture in " + gson.toJson(houseBuyerRequirement.getFurnishing());
            }

            if (houseBuyerRequirement.isNoOfParkingsFilter()) {
                if (houseBuyerRequirement.getNoOfCoveredParkings() > 0) {
                    queryString += " and h.noOfCoveredParkings = " + houseBuyerRequirement.getNoOfCoveredParkings();
                }

                if (houseBuyerRequirement.getNoOfUnCoveredParkings() > 0) {
                    queryString += " and h.noOfUnCoveredParkings = " + houseBuyerRequirement.getNoOfUnCoveredParkings();
                }
            }

            if (houseBuyerRequirement.isNoOfAttachedBathroomsFilter()) {
                queryString += " and h.noOfAttachedBathrooms = " + houseBuyerRequirement.getNoOfAttachedBathrooms();
            }

            if (houseBuyerRequirement.isNoOfRoomsFilter()) {
                queryString += " and h.noOfBedrooms + h.noOfOtherRooms  = " + houseBuyerRequirement.getNoOfRooms();
            }

            if (houseBuyerRequirement.isNoOfFloorsFilter()) {
                queryString += " and h.noOfFloors = " + houseBuyerRequirement.getNoOfFloors();
            }

            if (!houseBuyerRequirement.getAge().isEmpty()) {
                int age = getIntValue(houseBuyerRequirement.getAge());
                int year = Year.now().getValue() - (age + 2);
                queryString += " and h.yearOfConstruction > " + year;
            }

            if (!houseBuyerRequirement.getHouseDirection().isEmpty()) {
                queryString += " and h.houseDirection in " + gson.toJson(houseBuyerRequirement.getHouseDirection());
            }

            if (!houseBuyerRequirement.getElectricity().isEmpty()) {
                queryString += " and h.electricity in " + gson.toJson(houseBuyerRequirement.getElectricity());
            }

            if (!houseBuyerRequirement.getCondition().isEmpty()) {
                queryString += " and h.condition in " + gson.toJson(houseBuyerRequirement.getCondition());
            }

            if (!houseBuyerRequirement.getApplication().isEmpty()) {
                //queryString += " and h.application in " + gson.toJson(houseBuyerRequirement.getApplication());
                queryString += " and any(app in " + gson.toJson(houseBuyerRequirement.getApplication()) + " where app in h.application) ";
            }

            if (!houseBuyerRequirement.getViews().isEmpty()) {
                queryString += " and any(view in " + gson.toJson(houseBuyerRequirement.getViews()) + " where view in h.views) ";
            }
            if (!houseBuyerRequirement.getAddressTowns().isEmpty()) {
                queryString += " and h.addressTown in " + gson.toJson(houseBuyerRequirement.getAddressTowns());
            }

            if (!houseBuyerRequirement.getAccessRoad().isEmpty()) {
                queryString += " and h.accessRoad in " + gson.toJson(houseBuyerRequirement.getAccessRoad());
            }

            if (houseBuyerRequirement.isHotWater()) {
                queryString += " and h.hotWater is not null and size(h.hotWater) > 0 ";
            }

            if (houseBuyerRequirement.isMaidsRoom()) {
                queryString += " and 'Maid Room' in h.indoorFeaturesArr ";
            }

            if (houseBuyerRequirement.isMaidToiletAndBathroom()) {
                queryString += " and 'Maid Toilet' in h.indoorFeaturesArr ";
            }

            if (!rentOrSell.isEmpty()) {
                queryString += " and p.rentOrSell in " + gson.toJson(rentOrSell);
            }

            if (!houseBuyerRequirement.getCategories().isEmpty()) {
                queryString += " and any(ca in " + gson.toJson(houseBuyerRequirement.getCategories()) + " where ca in p.categories)";
            }

            if (!houseBuyerRequirement.getAcceptableLocations().isEmpty()) {
                for (DOLocation acceptableLocation : houseBuyerRequirement.getAcceptableLocations()) {
                    locationString += " , point({latitude: " + acceptableLocation.getLatitude() + ", longitude: " + acceptableLocation.getLongitude() + "})";
                }
                locationString = locationString.replaceFirst(",", " WITH [") + "] AS centers ";

                afterQuery = " UNWIND centers AS center "
                        + " WITH h,p, center, point.distance(point({latitude: p.locationLatitude, longitude: p.locationLongitude}), center) AS distance "
                        + " WHERE distance <=  " + houseBuyerRequirement.getAcceptableLocations().get(0).getRadius() * 1000 + " ";
            }
            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = AdvancedFilterUtil.generateWhereClause((ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }

            queryString = locationString + queryString + afterQuery + " OPTIONAL MATCH (p) -[r:R_SHARE]-(br:BuyerRequirement{buyerRequirementId:'" + houseBuyerRequirement.getBuyerRequirementId() + "'} ) OPTIONAL MATCH (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(osi:SellInformation) OPTIONAL MATCH (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(ori:RentInformation) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) OPTIONAL MATCH (sa:Agent {agentId: p.sellAgentId}) OPTIONAL MATCH (ra:Agent {agentId: p.rentAgentId})  RETURN COUNT(DISTINCT p) AS propertyCount";

            System.out.println("---------------------------------------queryString---------------------------------------------------------------");
            System.out.println(queryString);
            System.out.println("---------------------------------------end---------------------------------------------------------------");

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
    public ArrayList<DOHouseShare> buyerRequirementShareList(String buyerRequirementId) throws CustomException {
        try {

            String queryString = "MATCH (br:BuyerRequirement{buyerRequirementId:'" + buyerRequirementId + "'})-[r:R_SHARE]->(p:Property)-[HAS_PROPERTY]-(h:House) OPTIONAL MATCH (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(osi:SellInformation) OPTIONAL MATCH (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(ori:RentInformation) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) OPTIONAL MATCH (sa:Agent {agentId: p.sellAgentId}) OPTIONAL MATCH (ra:Agent {agentId: p.rentAgentId}) RETURN h,p,r,s,osi,ori,ra,sa";

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOHouseShare> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {
                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        org.neo4j.driver.Record record = result.next();
                        Value propertyValue = record.get("p");
                        Value houseValue = record.get("h");
                        Value shareData = record.get("r");
                        Value rentData = record.get("ori");
                        Value sellData = record.get("osi");
                        Value sellerValue = record.get("s");
                        Value sellAgentValue = record.get("sa");
                        Value rentAgentValue = record.get("ra");
                        DOHouseShare houseShare = DAODataFillUtil.getHouseShare(houseValue, propertyValue, shareData);
                        if (!rentData.isNull()) {
                            houseShare.setRentInformation(DAODataFillUtil.getRentInformation(rentData));
                        }
                        if (!sellData.isNull()) {
                            houseShare.setSellInformation(DAODataFillUtil.getSellInformation(sellData));
                        }
                        if (!sellerValue.isNull()) {
                            houseShare.setSellerName(sellerValue.get("fullName").asString());
                            houseShare.setSellerType(sellerValue.get("type").asString());
                            houseShare.setSellerMobile(sellerValue.get("primaryContactNumber").asString());
                            houseShare.setSellerSalutation(sellerValue.get("salutation").asString());
                        }
                        if (!sellAgentValue.isNull()) {
                            houseShare.setSellAgentName(sellAgentValue.get("fullName").asString());
                            houseShare.setSellAgentSalutation(sellAgentValue.get("salutation").asString());
                            houseShare.setSellAgentMobile(sellAgentValue.get("mobileNumber").asString());
                        }

                        if (!rentAgentValue.isNull()) {
                            houseShare.setRentAgentName(rentAgentValue.get("fullName").asString());
                            houseShare.setRentAgentSalutation(rentAgentValue.get("salutation").asString());
                            houseShare.setRentAgetMobile(rentAgentValue.get("mobileNumber").asString());
                        }
                        list.add(houseShare);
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

    private int getIntValue(String value) {
        int v = 0;
        value = value.trim();
        try {
            v = Integer.parseInt(value);
        } catch (Exception e) {
        }
        return v;
    }

}
