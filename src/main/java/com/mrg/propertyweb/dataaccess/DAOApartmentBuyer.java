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
import com.mrg.propertyweb.dataobject.DOApartmentBuyerRequirement;
import com.mrg.propertyweb.dataobject.DOApartmentUnitShare;
import com.mrg.propertyweb.dataobject.DODocument;
import com.mrg.propertyweb.dataobject.DOLocation;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.exceptions.DatabaseException;
import com.mrg.propertyweb.exceptions.InvalidInputException;
import com.mrg.propertyweb.filters.AdvancedFilterUtil;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.filters.FilterUtil;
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
public class DAOApartmentBuyer implements IDAOApartmentBuyer {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    IDbFactory dbFactory;
    Gson gson;

    DAOApartmentBuyer(IDbFactory db) {
        dbFactory = db;
        gson = new Gson();
    }

    @Override
    public String createBuyerRequirement(DOApartmentBuyerRequirement buyerRequirement) throws CustomException {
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
            params.put("preferedProjectId", buyerRequirement.getPreferedProjectId());
            params.put("lookForOther", buyerRequirement.isLookForOther());
            params.put("budgetFilter", buyerRequirement.isBudgetFilter());
            params.put("budgetMin", buyerRequirement.getBudgetMin());
            params.put("budgetMax", buyerRequirement.getBudgetMax());
            params.put("expectedBudget", buyerRequirement.getExpectedBudget());
            params.put("age", buyerRequirement.getAge());
            params.put("sqftAreaFilter", buyerRequirement.isSqftAreaFilter());
            params.put("sqftAreaMin", buyerRequirement.getSqftAreaMin());
            params.put("sqftAreaMax", buyerRequirement.getSqftAreaMax());
            params.put("foreignersOnly", buyerRequirement.isForeignersOnly());
            params.put("condition", buyerRequirement.getCondition());
            params.put("unitDirection", buyerRequirement.getUnitDirection());
            params.put("furnishing", buyerRequirement.getFurnishing());
            params.put("occupation", buyerRequirement.getOccupation());
            params.put("views", buyerRequirement.getViews());
            params.put("addressTowns", buyerRequirement.getAddressTowns());
            params.put("noOfRoomsFilter", buyerRequirement.isNoOfRoomsFilter());
            params.put("noOfRooms", buyerRequirement.getNoOfRooms());
            params.put("noOfAttachedBathroomsFilter", buyerRequirement.isNoOfAttachedBathroomsFilter());
            params.put("noOfAttachedBathrooms", buyerRequirement.getNoOfAttachedBathrooms());
            params.put("noOfParkingsFilter", buyerRequirement.isNoOfParkingsFilter());
            params.put("noOfParkings", buyerRequirement.getNoOfParkings());
            params.put("maidsRoom", buyerRequirement.isMaidsRoom());
            params.put("maidToiletAndBathroom", buyerRequirement.isMaidToiletAndBathroom());
            params.put("locationVerified", buyerRequirement.isLocationVerified());
            params.put("recommended", buyerRequirement.isRecommended());
            params.put("status", DataUtil.STATUS_REGISTERED);
            params.put("createdAt", currentTime);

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
                    + "updatedAt:0,"
                    + "deleted:false"
                    + "})"
                    + " -[:" + DAOCommonDataUtil.R_BUYER_REQUIREMENT + "]->"
                    + "(abr:ApartmentBuyerRequirement  {"
                    + "preferedProjectId:$preferedProjectId,"
                    + "lookForOther:$lookForOther,"
                    + "budgetFilter:$budgetFilter,"
                    + "budgetMin:$budgetMin,"
                    + "budgetMax:$budgetMax,"
                    + "expectedBudget:$expectedBudget,"
                    + "age:$age,"
                    + "sqftAreaFilter:$sqftAreaFilter,"
                    + "sqftAreaMin:$sqftAreaMin,"
                    + "sqftAreaMax:$sqftAreaMax,"
                    + "foreignersOnly:$foreignersOnly,"
                    + "condition:$condition,"
                    + "unitDirection:$unitDirection,"
                    + "furnishing:$furnishing,"
                    + "occupation:$occupation,"
                    + "views:$views,"
                    + "addressTowns:$addressTowns,"
                    + "noOfRoomsFilter:$noOfRoomsFilter,"
                    + "noOfRooms:$noOfRooms,"
                    + "noOfAttachedBathroomsFilter:$noOfAttachedBathroomsFilter,"
                    + "noOfAttachedBathrooms:$noOfAttachedBathrooms,"
                    + "noOfParkingsFilter:$noOfParkingsFilter,"
                    + "noOfParkings:$noOfParkings,"
                    + "maidsRoom:$maidsRoom,"
                    + "maidToiletAndBathroom:$maidToiletAndBathroom"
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
    public void updateBuyerRequirement(DOApartmentBuyerRequirement buyerRequirement) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("buyerRequirementId", buyerRequirement.getBuyerRequirementId());
            params.put("buyerId", buyerRequirement.getBuyerId());
            params.put("name", buyerRequirement.getName());
            params.put("propertyClass", buyerRequirement.getPropertyClass());
            params.put("categories", buyerRequirement.getCategories());
            params.put("transactionType", buyerRequirement.getTransactionType());
            params.put("preferedProjectId", buyerRequirement.getPreferedProjectId());
            params.put("lookForOther", buyerRequirement.isLookForOther());
            params.put("budgetFilter", buyerRequirement.isBudgetFilter());
            params.put("budgetMin", buyerRequirement.getBudgetMin());
            params.put("budgetMax", buyerRequirement.getBudgetMax());
            params.put("expectedBudget", buyerRequirement.getExpectedBudget());
            params.put("age", buyerRequirement.getAge());
            params.put("sqftAreaFilter", buyerRequirement.isSqftAreaFilter());
            params.put("sqftAreaMin", buyerRequirement.getSqftAreaMin());
            params.put("sqftAreaMax", buyerRequirement.getSqftAreaMax());
            params.put("foreignersOnly", buyerRequirement.isForeignersOnly());
            params.put("condition", buyerRequirement.getCondition());
            params.put("unitDirection", buyerRequirement.getUnitDirection());
            params.put("furnishing", buyerRequirement.getFurnishing());
            params.put("occupation", buyerRequirement.getOccupation());
            params.put("views", buyerRequirement.getViews());
            params.put("addressTowns", buyerRequirement.getAddressTowns());
            params.put("noOfRoomsFilter", buyerRequirement.isNoOfRoomsFilter());
            params.put("noOfRooms", buyerRequirement.getNoOfRooms());
            params.put("noOfAttachedBathroomsFilter", buyerRequirement.isNoOfAttachedBathroomsFilter());
            params.put("noOfAttachedBathrooms", buyerRequirement.getNoOfAttachedBathrooms());
            params.put("noOfParkingsFilter", buyerRequirement.isNoOfParkingsFilter());
            params.put("noOfParkings", buyerRequirement.getNoOfParkings());
            params.put("maidsRoom", buyerRequirement.isMaidsRoom());
            params.put("maidToiletAndBathroom", buyerRequirement.isMaidToiletAndBathroom());
            params.put("locationVerified", buyerRequirement.isLocationVerified());
            params.put("recommended", buyerRequirement.isRecommended());
            params.put("updatedAt", currentTime);

            String deleteQString = "MATCH (br:BuyerRequirement {buyerRequirementId:'" + buyerRequirement.getBuyerRequirementId() + "'})"
                    + " OPTIONAL MATCH (br) -[:" + DAOCommonDataUtil.R_BUYER_REQUIREMENT + "]-(abr:ApartmentBuyerRequirement)"
                    + " OPTIONAL MATCH (br) -[r_d:" + DAOCommonDataUtil.R_ATTACHMENT + "]-(d:Document)"
                    + " OPTIONAL MATCH (br) -[:" + DAOCommonDataUtil.R_LOCATION + "]-(l:Location)"
                    + " DELETE r_d "
                    + " DETACH DELETE abr,l";

            String qString = "MATCH (br:BuyerRequirement {"
                    + "buyerRequirementId:$buyerRequirementId}) "
                    + "SET  br.name = $name,"
                    + "br.categories = $categories,"
                    + "br.transactionType = $transactionType,"
                    + "br.locationVerified = $locationVerified,"
                    + "br.recommended = $recommended,"
                    + "br.updatedAt = $updatedAt";

            qString += " CREATE (br) -[:" + DAOCommonDataUtil.R_BUYER_REQUIREMENT + "]->(:ApartmentBuyerRequirement  {"
                    + "preferedProjectId:$preferedProjectId,"
                    + "lookForOther:$lookForOther,"
                    + "budgetFilter:$budgetFilter,"
                    + "budgetMin:$budgetMin,"
                    + "budgetMax:$budgetMax,"
                    + "expectedBudget:$expectedBudget,"
                    + "age:$age,"
                    + "sqftAreaFilter:$sqftAreaFilter,"
                    + "sqftAreaMin:$sqftAreaMin,"
                    + "sqftAreaMax:$sqftAreaMax,"
                    + "foreignersOnly:$foreignersOnly,"
                    + "condition:$condition,"
                    + "unitDirection:$unitDirection,"
                    + "furnishing:$furnishing,"
                    + "occupation:$occupation,"
                    + "views:$views,"
                    + "addressTowns:$addressTowns,"
                    + "noOfRoomsFilter:$noOfRoomsFilter,"
                    + "noOfRooms:$noOfRooms,"
                    + "noOfAttachedBathroomsFilter:$noOfAttachedBathroomsFilter,"
                    + "noOfAttachedBathrooms:$noOfAttachedBathrooms,"
                    + "noOfParkingsFilter:$noOfParkingsFilter,"
                    + "noOfParkings:$noOfParkings,"
                    + "maidsRoom:$maidsRoom,"
                    + "maidToiletAndBathroom:$maidToiletAndBathroom"
                    + "} )";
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
    public DOApartmentBuyerRequirement getBuyerRequirement(String buyerRequirementId) throws CustomException {
        try {
            String queryString = "MATCH (br:BuyerRequirement) WHERE br.buyerRequirementId = '" + buyerRequirementId + "' RETURN br";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOApartmentBuyerRequirement apartmentBuyerRequirement = null;
                    Value vDataBuyerRequirement = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        vDataBuyerRequirement = result.next().fields().get(0).value();
                        break;
                    }
                    if (vDataBuyerRequirement != null) {

                        String apartmentBuyerRequirementQueryString = "MATCH (br:BuyerRequirement {buyerRequirementId: '" + buyerRequirementId + "'}) -[:" + DAOCommonDataUtil.R_BUYER_REQUIREMENT + "]-(abr:ApartmentBuyerRequirement) RETURN abr";
                        result = (Result) tx.run(apartmentBuyerRequirementQueryString);
                        while (result.hasNext()) {
                            Value vDataApartmentBuyerRequirement = result.next().fields().get(0).value();
                            apartmentBuyerRequirement = DAODataFillUtil.getApartmentBuyerRequirement(vDataBuyerRequirement, vDataApartmentBuyerRequirement);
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
                        String queryStringAttachment = "MATCH (br:BuyerRequirement {buyerRequirementId: '" + buyerRequirementId + "'}) -[:" + DAOCommonDataUtil.R_ATTACHMENT + "]-(d:Document) RETURN d ORDER BY d.createdAt";
                        Result resultAttachment = (Result) tx.run(queryStringAttachment);
                        while (resultAttachment.hasNext()) {
                            Value vData = resultAttachment.next().fields().get(0).value();
                            apartmentBuyerRequirement.getAttachments().add(DAODataFillUtil.getDocument(vData));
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

    @Override
    public ArrayList<DOApartmentUnitShare> buyerRequirementMatchList(DOApartmentBuyerRequirement apartmentBuyerRequirement, int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {
        try {

            String queryString = "MATCH (au:ApartmentUnit)-[HAS_PROPERTY]-> (p:Property)";
            String locationString = "";
            String afterQuery = "";

            ArrayList<String> rentOrSell = new ArrayList<>();
            switch (apartmentBuyerRequirement.getTransactionType()) {
                case DataUtil.TRANSACTION_TYPE_BUY:
                    rentOrSell.add(DataUtil.TRANSACTION_TYPE_SELL);
                    //rentOrSell.add(DataUtil.TRANSACTION_TYPE_BOTH);

                    //  queryString = queryString + " MATCH (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(si:SellInformation) WHERE p.deleted = false and p.status IN ['" + DataUtil.STATUS_READY_TO_SELL + "', '" + DataUtil.STATUS_SALE_CONFIRMED + "'] ";
                    queryString = queryString + " MATCH (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(si:SellInformation)  WHERE p.deleted = false ";
                    if (apartmentBuyerRequirement.isBudgetFilter()) {

                        if (apartmentBuyerRequirement.getBudgetMin() > 0) {
                            queryString += " and coalesce(si.price,0)  >=" + apartmentBuyerRequirement.getBudgetMin();
                        }

                        if (apartmentBuyerRequirement.getBudgetMax() > 0) {
                            queryString += " and coalesce(si.price,0) <=" + apartmentBuyerRequirement.getBudgetMax();
                        }
                    }

                    break;
                case DataUtil.TRANSACTION_TYPE_RENT:
                    rentOrSell.add(DataUtil.TRANSACTION_TYPE_RENT);
                    //rentOrSell.add(DataUtil.TRANSACTION_TYPE_BOTH);
                    //queryString = queryString + " MATCH (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(ri:RentInformation) WHERE p.deleted = false and p.status IN ['" + DataUtil.STATUS_READY_TO_SELL + "', '" + DataUtil.STATUS_SALE_CONFIRMED + "'] ";
                    queryString = queryString + " MATCH (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(ri:RentInformation)  WHERE p.deleted = false ";

                    if (apartmentBuyerRequirement.isBudgetFilter()) {

                        if (apartmentBuyerRequirement.getBudgetMin() > 0) {
                            queryString += " and coalesce(ri.rentFee,0) >=" + apartmentBuyerRequirement.getBudgetMin();
                        }

                        if (apartmentBuyerRequirement.getBudgetMax() > 0) {
                            queryString += " and coalesce(ri.rentFee, 0) <=" + apartmentBuyerRequirement.getBudgetMax();
                        }
                    }

                    if (apartmentBuyerRequirement.isForeignersOnly()) {
                        queryString += " and ri.onlyForeigners = true ";
                    }
                    break;
                default:
                    throw new InvalidInputException("Invalid Transaction Type. Transaction Type : " + apartmentBuyerRequirement.getTransactionType());

            }

            if (apartmentBuyerRequirement.isSqftAreaFilter()) {

                if (apartmentBuyerRequirement.getSqftAreaMin() > 0) {
                    queryString += " and au.unitAreaSqft >=" + apartmentBuyerRequirement.getSqftAreaMin();
                }

                if (apartmentBuyerRequirement.getSqftAreaMax() > 0) {
                    queryString += " and au.unitAreaSqft <=" + apartmentBuyerRequirement.getSqftAreaMax();
                }
            }

            if (!apartmentBuyerRequirement.getAge().isEmpty()) {
                int age = getIntValue(apartmentBuyerRequirement.getAge());
                int year = Year.now().getValue() - (age + 2);
                queryString += " and au.yearOfConstruction > " + year;
            }

            if (apartmentBuyerRequirement.isNoOfRoomsFilter()) {
                queryString += " and au.noOfRooms =" + apartmentBuyerRequirement.getNoOfRooms();
            }

            if (apartmentBuyerRequirement.isNoOfParkingsFilter()) {
                queryString += " and au.noOfParkings =" + apartmentBuyerRequirement.getNoOfParkings();
            }

            if (apartmentBuyerRequirement.isNoOfAttachedBathroomsFilter()) {
                queryString += " and au.noOfAttachedBathrooms =" + apartmentBuyerRequirement.getNoOfAttachedBathrooms();
            }

            if (apartmentBuyerRequirement.isMaidsRoom()) {
                queryString += " and au.maidRoom =" + apartmentBuyerRequirement.isMaidsRoom();
            }
            if (apartmentBuyerRequirement.isMaidToiletAndBathroom()) {
                queryString += " and au.maidToiletAndBathroom =" + apartmentBuyerRequirement.isMaidToiletAndBathroom();
            }

            if (!apartmentBuyerRequirement.getCondition().isEmpty()) {
                queryString += " and au.condition in " + gson.toJson(apartmentBuyerRequirement.getCondition());
            }
            if (!apartmentBuyerRequirement.getUnitDirection().isEmpty()) {
                queryString += " and au.unitDirection in " + gson.toJson(apartmentBuyerRequirement.getUnitDirection());
            }
            if (!apartmentBuyerRequirement.getFurnishing().isEmpty()) {
                queryString += " and au.furniture in " + gson.toJson(apartmentBuyerRequirement.getFurnishing());
            }
            if (!apartmentBuyerRequirement.getOccupation().isEmpty()) {
                queryString += " and au.occupation in " + gson.toJson(apartmentBuyerRequirement.getOccupation());
            }
            if (!apartmentBuyerRequirement.getViews().isEmpty()) {
                queryString += " and any(views in " + gson.toJson(apartmentBuyerRequirement.getViews()) + " where views in au.views)";
            }
            if (!apartmentBuyerRequirement.getAddressTowns().isEmpty()) {
                queryString += " and au.addressTown in " + gson.toJson(apartmentBuyerRequirement.getAddressTowns());
            }

            if (!rentOrSell.isEmpty()) {
                queryString += " and p.rentOrSell in " + gson.toJson(rentOrSell);
            }

            if (!apartmentBuyerRequirement.getCategories().isEmpty()) {
                queryString += " and any(ca in " + gson.toJson(apartmentBuyerRequirement.getCategories()) + " where ca in p.categories)";
            }

            if (apartmentBuyerRequirement.getPreferedProjectId() != null && !apartmentBuyerRequirement.getPreferedProjectId().isEmpty() && !apartmentBuyerRequirement.isLookForOther()) {
                queryString += " and au.projectId = '" + apartmentBuyerRequirement.getPreferedProjectId() + "' ";
            } else {
                if (!apartmentBuyerRequirement.getAcceptableLocations().isEmpty()) {

                    for (DOLocation acceptableLocation : apartmentBuyerRequirement.getAcceptableLocations()) {
                        locationString += " , point({latitude: " + acceptableLocation.getLatitude() + ", longitude: " + acceptableLocation.getLongitude() + "})";
                    }
                    locationString = locationString.replaceFirst(",", " WITH [") + "] AS centers ";

                    if (apartmentBuyerRequirement.getPreferedProjectId() != null && !apartmentBuyerRequirement.getPreferedProjectId().isEmpty()) {

                        afterQuery = " WITH au, p, centers WHERE ( ANY(center IN centers WHERE point.distance(point({latitude: p.locationLatitude, longitude: p.locationLongitude}), center) <= " + apartmentBuyerRequirement.getAcceptableLocations().get(0).getRadius() * 1000 + ") OR au.projectId = '" + apartmentBuyerRequirement.getPreferedProjectId() + "')";

                    } else {
                        afterQuery = " UNWIND centers AS center WITH au,p, center, point.distance(point({latitude: p.locationLatitude, longitude: p.locationLongitude}), center) AS distance "
                                + " WHERE distance <=  " + apartmentBuyerRequirement.getAcceptableLocations().get(0).getRadius() * 1000 + " ";

                    }

                }
            }
            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = AdvancedFilterUtil.generateWhereClause((ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }

            queryString = locationString + queryString + afterQuery + " OPTIONAL MATCH (p) -[r:R_SHARE]-(br:BuyerRequirement{buyerRequirementId:'" + apartmentBuyerRequirement.getBuyerRequirementId() + "'} )" + " OPTIONAL MATCH (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(osi:SellInformation) OPTIONAL MATCH (p)" + " -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(ori:RentInformation) "
                    + "OPTIONAL MATCH (au)-[" + DAOCommonDataUtil.R_PROJECT + "]->(pr:ApartmentProject) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) OPTIONAL MATCH " + " (sa:Agent {agentId: p.sellAgentId}) OPTIONAL MATCH (ra:Agent {agentId: p.rentAgentId}) ";

            queryString = queryString + "RETURN DISTINCT au,p,pr,r,ori,osi,s,ra,sa ";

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

            System.out.println("---------------------------------------search query String---------------------------------------------------------------");
            System.out.println(queryString);
            System.out.println("---------------------------------------end---------------------------------------------------------------");

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOApartmentUnitShare> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        org.neo4j.driver.Record record = result.next();
                        // Extract property and apartment unit nodes
                        Value propertyValue = record.get("p");
                        Value apartmentUnitValue = record.get("au");
                        Value shareData = record.get("r");
                        Value rentData = record.get("ori");
                        Value sellData = record.get("osi");
                        Value apartmentProjectValue = record.get("pr");
                        Value sellerValue = record.get("s");
                        Value sellAgentValue = record.get("sa");
                        Value rentAgentValue = record.get("ra");
                        DOApartmentUnitShare apartmentUnitShare = DAODataFillUtil.getApartmentUnitShare(apartmentUnitValue, propertyValue, shareData);
                        if (!rentData.isNull()) {
                            apartmentUnitShare.setRentInformation(DAODataFillUtil.getRentInformation(rentData));
                        }
                        if (!sellData.isNull()) {
                            apartmentUnitShare.setSellInformation(DAODataFillUtil.getSellInformation(sellData));
                        }
                        if (!apartmentProjectValue.isNull()) {
                            apartmentUnitShare.setProjectName(apartmentProjectValue.get("name").asString());
                        }

                        if (!sellerValue.isNull()) {
                            apartmentUnitShare.setSellerName(sellerValue.get("fullName").asString());
                            apartmentUnitShare.setSellerType(sellerValue.get("type").asString());
                            apartmentUnitShare.setSellerMobile(sellerValue.get("primaryContactNumber").asString());
                            apartmentUnitShare.setSellerSalutation(sellerValue.get("salutation").asString());
                        }
                        if (!sellAgentValue.isNull()) {
                            apartmentUnitShare.setSellAgentName(sellAgentValue.get("fullName").asString());
                            apartmentUnitShare.setSellAgentSalutation(sellAgentValue.get("salutation").asString());
                            apartmentUnitShare.setSellAgentMobile(sellAgentValue.get("mobileNumber").asString());
                        }

                        if (!rentAgentValue.isNull()) {
                            apartmentUnitShare.setRentAgentName(rentAgentValue.get("fullName").asString());
                            apartmentUnitShare.setRentAgentSalutation(rentAgentValue.get("salutation").asString());
                            apartmentUnitShare.setRentAgetMobile(rentAgentValue.get("mobileNumber").asString());
                        }

                        list.add(apartmentUnitShare);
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
    public int buyerRequirementMatchCount(DOApartmentBuyerRequirement apartmentBuyerRequirement, List<DOPropertyFilter> filterData) throws CustomException {
        try {

            String queryString = "MATCH (au:ApartmentUnit)-[HAS_PROPERTY]-> (p:Property)";
            String locationString = "";
            String afterQuery = "";

            ArrayList<String> rentOrSell = new ArrayList<>();
            switch (apartmentBuyerRequirement.getTransactionType()) {
                case DataUtil.TRANSACTION_TYPE_BUY:
                    rentOrSell.add(DataUtil.TRANSACTION_TYPE_SELL);
                    //rentOrSell.add(DataUtil.TRANSACTION_TYPE_BOTH);

//                    queryString = queryString + " MATCH (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(si:SellInformation) WHERE p.deleted = false and p.status IN ['" + DataUtil.STATUS_READY_TO_SELL + "', '" + DataUtil.STATUS_SALE_CONFIRMED + "'] ";
                    queryString = queryString + " MATCH (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(si:SellInformation) WHERE p.deleted = false ";

                    if (apartmentBuyerRequirement.isBudgetFilter()) {

                        if (apartmentBuyerRequirement.getBudgetMin() > 0) {
                            queryString += " and coalesce(si.price,0)  >=" + apartmentBuyerRequirement.getBudgetMin();
                        }

                        if (apartmentBuyerRequirement.getBudgetMax() > 0) {
                            queryString += " and coalesce(si.price,0) <=" + apartmentBuyerRequirement.getBudgetMax();
                        }
                    }

                    break;
                case DataUtil.TRANSACTION_TYPE_RENT:
                    rentOrSell.add(DataUtil.TRANSACTION_TYPE_RENT);
                    //rentOrSell.add(DataUtil.TRANSACTION_TYPE_BOTH);

//                    queryString = queryString + " MATCH (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(ri:RentInformation) WHERE p.deleted = false and p.status IN ['" + DataUtil.STATUS_READY_TO_SELL + "', '" + DataUtil.STATUS_SALE_CONFIRMED + "'] ";
                    queryString = queryString + " MATCH (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(ri:RentInformation) WHERE p.deleted = false ";

                    if (apartmentBuyerRequirement.isBudgetFilter()) {

                        if (apartmentBuyerRequirement.getBudgetMin() > 0) {
                            queryString += " and coalesce(ri.rentFee,0) >=" + apartmentBuyerRequirement.getBudgetMin();
                        }

                        if (apartmentBuyerRequirement.getBudgetMax() > 0) {
                            queryString += " and coalesce(ri.rentFee, 0) <=" + apartmentBuyerRequirement.getBudgetMax();
                        }
                    }

                    if (apartmentBuyerRequirement.isForeignersOnly()) {
                        queryString += " and ri.onlyForeigners = true ";
                    }
                    break;
                default:
                    throw new InvalidInputException("Invalid Transaction Type. Transaction Type : " + apartmentBuyerRequirement.getTransactionType());

            }

            if (apartmentBuyerRequirement.isSqftAreaFilter()) {

                if (apartmentBuyerRequirement.getSqftAreaMin() > 0) {
                    queryString += " and au.unitAreaSqft >=" + apartmentBuyerRequirement.getSqftAreaMin();
                }

                if (apartmentBuyerRequirement.getSqftAreaMax() > 0) {
                    queryString += " and au.unitAreaSqft <=" + apartmentBuyerRequirement.getSqftAreaMax();
                }
            }

            if (!apartmentBuyerRequirement.getAge().isEmpty()) {
                int age = getIntValue(apartmentBuyerRequirement.getAge());
                int year = Year.now().getValue() - (age + 2);
                queryString += " and au.yearOfConstruction > " + year;
            }

            if (apartmentBuyerRequirement.isNoOfRoomsFilter()) {
                queryString += " and au.noOfRooms =" + apartmentBuyerRequirement.getNoOfRooms();
            }

            if (apartmentBuyerRequirement.isNoOfParkingsFilter()) {
                queryString += " and au.noOfParkings =" + apartmentBuyerRequirement.getNoOfParkings();
            }

            if (apartmentBuyerRequirement.isNoOfAttachedBathroomsFilter()) {
                queryString += " and au.noOfAttachedBathrooms =" + apartmentBuyerRequirement.getNoOfAttachedBathrooms();
            }

            if (apartmentBuyerRequirement.isMaidsRoom()) {
                queryString += " and au.maidRoom =" + apartmentBuyerRequirement.isMaidsRoom();
            }
            if (apartmentBuyerRequirement.isMaidToiletAndBathroom()) {
                queryString += " and au.maidToiletAndBathroom =" + apartmentBuyerRequirement.isMaidToiletAndBathroom();
            }

            if (!apartmentBuyerRequirement.getCondition().isEmpty()) {
                queryString += " and au.condition in " + gson.toJson(apartmentBuyerRequirement.getCondition());
            }
            if (!apartmentBuyerRequirement.getUnitDirection().isEmpty()) {
                queryString += " and au.unitDirection in " + gson.toJson(apartmentBuyerRequirement.getUnitDirection());
            }
            if (!apartmentBuyerRequirement.getFurnishing().isEmpty()) {
                queryString += " and au.furniture in " + gson.toJson(apartmentBuyerRequirement.getFurnishing());
            }
            if (!apartmentBuyerRequirement.getOccupation().isEmpty()) {
                queryString += " and au.occupation in " + gson.toJson(apartmentBuyerRequirement.getOccupation());
            }
            if (!apartmentBuyerRequirement.getViews().isEmpty()) {
                queryString += " and any(views in " + gson.toJson(apartmentBuyerRequirement.getViews()) + " where views in au.views)";
            }
            if (!apartmentBuyerRequirement.getAddressTowns().isEmpty()) {
                queryString += " and au.addressTown in " + gson.toJson(apartmentBuyerRequirement.getAddressTowns());
            }

            if (!rentOrSell.isEmpty()) {
                queryString += " and p.rentOrSell in " + gson.toJson(rentOrSell);
            }

            if (!apartmentBuyerRequirement.getCategories().isEmpty()) {
                queryString += " and any(ca in " + gson.toJson(apartmentBuyerRequirement.getCategories()) + " where ca in p.categories)";
            }

            if (apartmentBuyerRequirement.getPreferedProjectId() != null && !apartmentBuyerRequirement.getPreferedProjectId().isEmpty() && !apartmentBuyerRequirement.isLookForOther()) {
                queryString += " and au.projectId = '" + apartmentBuyerRequirement.getPreferedProjectId() + "' ";
            } else {
                if (!apartmentBuyerRequirement.getAcceptableLocations().isEmpty()) {

                    for (DOLocation acceptableLocation : apartmentBuyerRequirement.getAcceptableLocations()) {
                        locationString += " , point({latitude: " + acceptableLocation.getLatitude() + ", longitude: " + acceptableLocation.getLongitude() + "})";
                    }
                    locationString = locationString.replaceFirst(",", " WITH [") + "] AS centers ";

                    if (apartmentBuyerRequirement.getPreferedProjectId() != null && !apartmentBuyerRequirement.getPreferedProjectId().isEmpty()) {

                        afterQuery = " WITH au, p, centers WHERE ( ANY(center IN centers WHERE point.distance(point({latitude: p.locationLatitude, longitude: p.locationLongitude}), center) <= " + apartmentBuyerRequirement.getAcceptableLocations().get(0).getRadius() * 1000 + ") OR au.projectId = '" + apartmentBuyerRequirement.getPreferedProjectId() + "')";

                    } else {
                        afterQuery = " UNWIND centers AS center WITH au,p, center, point.distance(point({latitude: p.locationLatitude, longitude: p.locationLongitude}), center) AS distance "
                                + " WHERE distance <=  " + apartmentBuyerRequirement.getAcceptableLocations().get(0).getRadius() * 1000 + " ";

                    }

                }
            }
            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = AdvancedFilterUtil.generateWhereClause((ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }

            queryString = locationString + queryString + afterQuery + " OPTIONAL MATCH (p) -[r:R_SHARE]-(br:BuyerRequirement{buyerRequirementId:'" + apartmentBuyerRequirement.getBuyerRequirementId() + "'} ) OPTIONAL MATCH (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(osi:SellInformation) OPTIONAL MATCH (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(ori:RentInformation) OPTIONAL MATCH (au)-[" + DAOCommonDataUtil.R_PROJECT + "]->(pr:ApartmentProject) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) OPTIONAL MATCH (sa:Agent {agentId: p.sellAgentId}) OPTIONAL MATCH (ra:Agent {agentId: p.rentAgentId}) RETURN COUNT(DISTINCT p) AS propertyCount";

            System.out.println("---------------------------------------search count query String---------------------------------------------------------------");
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
    public ArrayList<DOApartmentUnitShare> buyerRequirementShareList(String buyerRequirementId) throws CustomException {
        try {

            String queryString = "MATCH (br:BuyerRequirement{buyerRequirementId:'" + buyerRequirementId + "'})-[r:R_SHARE]->(p:Property)-[HAS_PROPERTY]-(au:ApartmentUnit) OPTIONAL MATCH (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(osi:SellInformation) OPTIONAL MATCH (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(ori:RentInformation) OPTIONAL MATCH (au)-[" + DAOCommonDataUtil.R_PROJECT + "]->(pr:ApartmentProject) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) OPTIONAL MATCH (sa:Agent {agentId: p.sellAgentId}) OPTIONAL MATCH (ra:Agent {agentId: p.rentAgentId}) RETURN au,p,r,ori,osi,s,ra,sa,pr";

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOApartmentUnitShare> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {
                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        org.neo4j.driver.Record record = result.next();
                        Value propertyValue = record.get("p");
                        Value apartmentUnitValue = record.get("au");
                        Value shareData = record.get("r");
                        Value rentData = record.get("ori");
                        Value sellData = record.get("osi");
                        Value apartmentProjectValue = record.get("pr");
                        Value sellerValue = record.get("s");
                        Value sellAgentValue = record.get("sa");
                        Value rentAgentValue = record.get("ra");
                        DOApartmentUnitShare apartmentUnitShare = DAODataFillUtil.getApartmentUnitShare(apartmentUnitValue, propertyValue, shareData);
                        if (!rentData.isNull()) {
                            apartmentUnitShare.setRentInformation(DAODataFillUtil.getRentInformation(rentData));
                        }
                        if (!sellData.isNull()) {
                            apartmentUnitShare.setSellInformation(DAODataFillUtil.getSellInformation(sellData));
                        }
                        if (!apartmentProjectValue.isNull()) {
                            apartmentUnitShare.setProjectName(apartmentProjectValue.get("name").asString());
                        }
                        if (!sellerValue.isNull()) {
                            apartmentUnitShare.setSellerName(sellerValue.get("fullName").asString());
                            apartmentUnitShare.setSellerType(sellerValue.get("type").asString());
                            apartmentUnitShare.setSellerMobile(sellerValue.get("primaryContactNumber").asString());
                            apartmentUnitShare.setSellerSalutation(sellerValue.get("salutation").asString());
                        }
                        if (!sellAgentValue.isNull()) {
                            apartmentUnitShare.setSellAgentName(sellAgentValue.get("fullName").asString());
                            apartmentUnitShare.setSellAgentSalutation(sellAgentValue.get("salutation").asString());
                            apartmentUnitShare.setSellAgentMobile(sellAgentValue.get("mobileNumber").asString());
                        }

                        if (!rentAgentValue.isNull()) {
                            apartmentUnitShare.setRentAgentName(rentAgentValue.get("fullName").asString());
                            apartmentUnitShare.setRentAgentSalutation(rentAgentValue.get("salutation").asString());
                            apartmentUnitShare.setRentAgetMobile(rentAgentValue.get("mobileNumber").asString());
                        }
                        list.add(apartmentUnitShare);

                        // list.add(DAODataFillUtil.getApartmentUnitShare(apartmentUnitValue, propertyValue, shareData));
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
