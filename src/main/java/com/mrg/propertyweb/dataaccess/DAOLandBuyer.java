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
import com.mrg.propertyweb.dataobject.DOLandBuyerRequirement;
import com.mrg.propertyweb.dataobject.DOLandShare;
import com.mrg.propertyweb.dataobject.DOLocation;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.exceptions.DatabaseException;
import com.mrg.propertyweb.exceptions.InvalidInputException;
import com.mrg.propertyweb.filters.AdvancedFilterUtil;
import com.mrg.propertyweb.filters.DOPropertyFilter;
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

/**
 *
 * @author Suranga
 */
public class DAOLandBuyer implements IDAOLandBuyer {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    IDbFactory dbFactory;
    Gson gson;

    DAOLandBuyer(IDbFactory db) {
        dbFactory = db;
        gson = new Gson();
    }

    @Override
    public String createBuyerRequirement(DOLandBuyerRequirement buyerRequirement) throws CustomException {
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
            params.put("landAreaPerchFilter", buyerRequirement.isLandAreaPerchFilter());
            params.put("landAreaPerchMin", buyerRequirement.getLandAreaPerchMin());
            params.put("landAreaPerchMax", buyerRequirement.getLandAreaPerchMax());
            params.put("budgetFilter", buyerRequirement.isBudgetFilter());
            params.put("budgetMin", buyerRequirement.getBudgetMin());
            params.put("budgetMax", buyerRequirement.getBudgetMax());
            params.put("expectedBudget", buyerRequirement.getExpectedBudget());
            params.put("foreignersOnly", buyerRequirement.isForeignersOnly());
            params.put("approvedSurveyPlan", buyerRequirement.isApprovedSurveyPlan());
            params.put("landShapes", buyerRequirement.getLandShapes());
            params.put("floodRisk", buyerRequirement.isFloodRisk());
            params.put("application", buyerRequirement.getApplication());
            params.put("neighbourhood", buyerRequirement.getNeighbourhood());
            params.put("direction", buyerRequirement.getDirection());
            params.put("noiseAndPopulation", buyerRequirement.getNoiseAndPopulation());
            params.put("level", buyerRequirement.getLevel());
            params.put("views", buyerRequirement.getViews());
            params.put("addressTowns", buyerRequirement.getAddressTowns());
            params.put("accessRoad", buyerRequirement.getAccessRoad());
            params.put("utilitiesAndInfrastructure", buyerRequirement.getUtilitiesAndInfrastructure());
            params.put("boundaries", buyerRequirement.getBoundaries());
            params.put("soilCondition", buyerRequirement.getSoilCondition());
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
                    + "(abr:LandBuyerRequirement {"
                    + "landAreaPerchFilter:$landAreaPerchFilter,"
                    + "landAreaPerchMin:$landAreaPerchMin,"
                    + "landAreaPerchMax:$landAreaPerchMax,"
                    + "budgetFilter:$budgetFilter,"
                    + "budgetMin:$budgetMin,"
                    + "budgetMax:$budgetMax,"
                    + "expectedBudget:$expectedBudget,"
                    + "foreignersOnly:$foreignersOnly,"
                    + "approvedSurveyPlan:$approvedSurveyPlan,"
                    + "landShapes:$landShapes,"
                    + "floodRisk:$floodRisk,"
                    + "application:$application,"
                    + "neighbourhood:$neighbourhood,"
                    + "direction:$direction,"
                    + "noiseAndPopulation:$noiseAndPopulation,"
                    + "level:$level,"
                    + "views:$views,"
                    + "addressTowns:$addressTowns,"
                    + "accessRoad:$accessRoad,"
                    + "utilitiesAndInfrastructure:$utilitiesAndInfrastructure,"
                    + "boundaries:$boundaries,"
                    + "soilCondition:$soilCondition"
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
    public void updateBuyerRequirement(DOLandBuyerRequirement buyerRequirement) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            String deleteQString = "MATCH (br:BuyerRequirement {buyerRequirementId:'" + buyerRequirement.getBuyerRequirementId() + "'})"
                    + " OPTIONAL MATCH (br) -[:" + DAOCommonDataUtil.R_BUYER_REQUIREMENT + "]-(abr:LandBuyerRequirement)"
                    + " OPTIONAL MATCH (br) -[r_d:" + DAOCommonDataUtil.R_ATTACHMENT + "]-(d:Document)"
                    + " OPTIONAL MATCH (br) -[:" + DAOCommonDataUtil.R_LOCATION + "]-(l:Location)"
                    + " DELETE r_d "
                    + " DETACH DELETE abr,l";

            Map<String, Object> params = new HashMap<>();
            params.put("buyerId", buyerRequirement.getBuyerId());
            params.put("buyerRequirementId", buyerRequirement.getBuyerRequirementId());
            params.put("name", buyerRequirement.getName());
            params.put("propertyClass", buyerRequirement.getPropertyClass());
            params.put("categories", buyerRequirement.getCategories());
            params.put("transactionType", buyerRequirement.getTransactionType());
            params.put("createdAt", currentTime);
            params.put("updatedAt", 0);
            params.put("deleted", false);
            params.put("landAreaPerchFilter", buyerRequirement.isLandAreaPerchFilter());
            params.put("landAreaPerchMin", buyerRequirement.getLandAreaPerchMin());
            params.put("landAreaPerchMax", buyerRequirement.getLandAreaPerchMax());
            params.put("budgetFilter", buyerRequirement.isBudgetFilter());
            params.put("budgetMin", buyerRequirement.getBudgetMin());
            params.put("budgetMax", buyerRequirement.getBudgetMax());
            params.put("expectedBudget", buyerRequirement.getExpectedBudget());
            params.put("foreignersOnly", buyerRequirement.isForeignersOnly());
            params.put("approvedSurveyPlan", buyerRequirement.isApprovedSurveyPlan());
            params.put("landShapes", buyerRequirement.getLandShapes());
            params.put("floodRisk", buyerRequirement.isFloodRisk());
            params.put("application", buyerRequirement.getApplication());
            params.put("neighbourhood", buyerRequirement.getNeighbourhood());
            params.put("direction", buyerRequirement.getDirection());
            params.put("noiseAndPopulation", buyerRequirement.getNoiseAndPopulation());
            params.put("level", buyerRequirement.getLevel());
            params.put("views", buyerRequirement.getViews());
            params.put("addressTowns", buyerRequirement.getAddressTowns());
            params.put("accessRoad", buyerRequirement.getAccessRoad());
            params.put("utilitiesAndInfrastructure", buyerRequirement.getUtilitiesAndInfrastructure());
            params.put("boundaries", buyerRequirement.getBoundaries());
            params.put("soilCondition", buyerRequirement.getSoilCondition());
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

            qString += " CREATE (br) -[:" + DAOCommonDataUtil.R_BUYER_REQUIREMENT + "]->(:LandBuyerRequirement  {"
                    + "landAreaPerchFilter:$landAreaPerchFilter,"
                    + "landAreaPerchMin:$landAreaPerchMin,"
                    + "landAreaPerchMax:$landAreaPerchMax,"
                    + "budgetFilter:$budgetFilter,"
                    + "budgetMin:$budgetMin,"
                    + "budgetMax:$budgetMax,"
                    + "expectedBudget:$expectedBudget,"
                    + "foreignersOnly:$foreignersOnly,"
                    + "approvedSurveyPlan:$approvedSurveyPlan,"
                    + "landShapes:$landShapes,"
                    + "floodRisk:$floodRisk,"
                    + "application:$application,"
                    + "neighbourhood:$neighbourhood,"
                    + "direction:$direction,"
                    + "noiseAndPopulation:$noiseAndPopulation,"
                    + "level:$level,"
                    + "views:$views,"
                    + "addressTowns:$addressTowns,"
                    + "accessRoad:$accessRoad,"
                    + "utilitiesAndInfrastructure:$utilitiesAndInfrastructure,"
                    + "boundaries:$boundaries,"
                    + "soilCondition:$soilCondition"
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
    public DOLandBuyerRequirement getBuyerRequirement(String buyerRequirementId) throws CustomException {
        try {
            String queryString = "MATCH (br:BuyerRequirement) WHERE br.buyerRequirementId = '" + buyerRequirementId + "' RETURN br";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOLandBuyerRequirement landBuyerRequirement = null;
                    Value vDataBuyerRequirement = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        vDataBuyerRequirement = result.next().fields().get(0).value();
                        break;
                    }
                    if (vDataBuyerRequirement != null) {

                        String landBuyerRequirementQueryString = "MATCH (br:BuyerRequirement {buyerRequirementId: '" + buyerRequirementId + "'}) -[:" + DAOCommonDataUtil.R_BUYER_REQUIREMENT + "]-(lbr:LandBuyerRequirement) RETURN lbr";
                        result = (Result) tx.run(landBuyerRequirementQueryString);
                        while (result.hasNext()) {
                            Value vDataLandBuyerRequirement = result.next().fields().get(0).value();
                            landBuyerRequirement = DAODataFillUtil.getLandBuyerRequirement(vDataBuyerRequirement, vDataLandBuyerRequirement);
                            break;
                        }

                        if (landBuyerRequirement != null) {
                            String locationQueryString = "MATCH (br:BuyerRequirement {buyerRequirementId: '" + buyerRequirementId + "'}) -[:" + DAOCommonDataUtil.R_LOCATION + "]-(l:Location) RETURN l";
                            result = (Result) tx.run(locationQueryString);
                            while (result.hasNext()) {
                                Value vData = result.next().fields().get(0).value();
                                landBuyerRequirement.getAcceptableLocations().add(DAODataFillUtil.getLocation(vData));
                            }
                        }

                        String queryStringAttachment = "MATCH (br:BuyerRequirement {buyerRequirementId: '" + buyerRequirementId + "'}) -[:" + DAOCommonDataUtil.R_ATTACHMENT + "]-(d:Document) RETURN d ORDER BY d.createdAt";
                        Result resultAttachment = (Result) tx.run(queryStringAttachment);
                        while (resultAttachment.hasNext()) {
                            Value vData = resultAttachment.next().fields().get(0).value();
                            landBuyerRequirement.getAttachments().add(DAODataFillUtil.getDocument(vData));
                        }
                    }

                    return landBuyerRequirement;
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
    public ArrayList<DOLandShare> buyerRequirementMatchList(DOLandBuyerRequirement landBuyerRequirement, int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {
        try {

            String queryString = "  MATCH (l:Land)-[HAS_PROPERTY]-> (p:Property) ";
            String locationString = "";
            String afterQuery = "";

            ArrayList<String> rentOrSell = new ArrayList<>();
            switch (landBuyerRequirement.getTransactionType()) {
                case DataUtil.TRANSACTION_TYPE_BUY:
                    rentOrSell.add(DataUtil.TRANSACTION_TYPE_SELL);
                    //rentOrSell.add(DataUtil.TRANSACTION_TYPE_BOTH);

                    //  queryString = queryString + " MATCH (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(si:SellInformation) WHERE p.deleted = false and p.status IN ['" + DataUtil.STATUS_READY_TO_SELL + "', '" + DataUtil.STATUS_SALE_CONFIRMED + "'] ";
                    queryString = queryString + " MATCH (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(si:SellInformation)  WHERE p.deleted = false ";

                    if (landBuyerRequirement.isBudgetFilter()) {

                        if (landBuyerRequirement.getBudgetMin() > 0) {
                            queryString += " and coalesce(si.price,0) >=" + landBuyerRequirement.getBudgetMin();
                        }

                        if (landBuyerRequirement.getBudgetMax() > 0) {
                            queryString += " and coalesce(si.price,0) <=" + landBuyerRequirement.getBudgetMax();
                        }
                    }

                    break;
                case DataUtil.TRANSACTION_TYPE_RENT:
                    rentOrSell.add(DataUtil.TRANSACTION_TYPE_RENT);
                    //rentOrSell.add(DataUtil.TRANSACTION_TYPE_BOTH);
                    // queryString = queryString + " MATCH (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(ri:RentInformation) WHERE p.deleted = false and p.status IN ['" + DataUtil.STATUS_READY_TO_SELL + "', '" + DataUtil.STATUS_SALE_CONFIRMED + "'] ";
                    queryString = queryString + " MATCH (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(ri:RentInformation)  WHERE p.deleted = false ";

                    if (landBuyerRequirement.isBudgetFilter()) {

                        if (landBuyerRequirement.getBudgetMin() > 0) {
                            queryString += " and coalesce(ri.rentFee,0) >=" + landBuyerRequirement.getBudgetMin();
                        }

                        if (landBuyerRequirement.getBudgetMax() > 0) {
                            queryString += " and coalesce(ri.rentFee, 0) <=" + landBuyerRequirement.getBudgetMax();
                        }
                    }
                    break;
                default:
                    throw new InvalidInputException("Invalid Transaction Type. Transaction Type : " + landBuyerRequirement.getTransactionType());

            }

            if (landBuyerRequirement.isLandAreaPerchFilter()) {

                if (landBuyerRequirement.getLandAreaPerchMin() > 0) {
                    queryString += " and l.landAreaPerch >=" + landBuyerRequirement.getLandAreaPerchMin();
                }

                if (landBuyerRequirement.getLandAreaPerchMax() > 0) {
                    queryString += " and l.landAreaPerch <=" + landBuyerRequirement.getLandAreaPerchMax();
                }
            }

            if (!landBuyerRequirement.getLandShapes().isEmpty()) {
                queryString += " and l.landShape in " + gson.toJson(landBuyerRequirement.getLandShapes());
            }

            if (!landBuyerRequirement.getApplication().isEmpty()) {
                //queryString += " and l.application in " + gson.toJson(landBuyerRequirement.getApplication());
                queryString += " and any(app in " + gson.toJson(landBuyerRequirement.getApplication()) + " where app in l.application) ";
            }
            if (!landBuyerRequirement.getNeighbourhood().isEmpty()) {
                queryString += " and l.neighbourhood in " + gson.toJson(landBuyerRequirement.getNeighbourhood());
            }
            if (!landBuyerRequirement.getDirection().isEmpty()) {
                queryString += " and l.direction in " + gson.toJson(landBuyerRequirement.getDirection());
            }
            if (!landBuyerRequirement.getNoiseAndPopulation().isEmpty()) {
                queryString += " and l.noiseAndPopulation in " + gson.toJson(landBuyerRequirement.getNoiseAndPopulation());
            }
            if (!landBuyerRequirement.getLevel().isEmpty()) {
                queryString += " and l.level in " + gson.toJson(landBuyerRequirement.getLevel());
            }
            if (!landBuyerRequirement.getViews().isEmpty()) {
                queryString += "and any(view in " + gson.toJson(landBuyerRequirement.getViews()) + " where view in l.views) ";
            }

            if (!landBuyerRequirement.getAddressTowns().isEmpty()) {
                queryString += " and l.addressTown in " + gson.toJson(landBuyerRequirement.getAddressTowns());
            }

            if (!landBuyerRequirement.getAccessRoad().isEmpty()) {
                queryString += " and l.accessRoad in " + gson.toJson(landBuyerRequirement.getAccessRoad());
            }

            if (!landBuyerRequirement.getUtilitiesAndInfrastructure().isEmpty()) {
                queryString += " and l.utilitiesAndInfrastructure in " + gson.toJson(landBuyerRequirement.getUtilitiesAndInfrastructure());
            }

            if (!landBuyerRequirement.getBoundaries().isEmpty()) {
                queryString += " and l.boundaries in " + gson.toJson(landBuyerRequirement.getBoundaries());
            }

            if (!landBuyerRequirement.getSoilCondition().isEmpty()) {
                queryString += " and l.soilCondition in " + gson.toJson(landBuyerRequirement.getSoilCondition());
            }

            if (!rentOrSell.isEmpty()) {
                queryString += " and p.rentOrSell in " + gson.toJson(rentOrSell);
            }
            if (!landBuyerRequirement.getCategories().isEmpty()) {
                queryString += " and any(ca in " + gson.toJson(landBuyerRequirement.getCategories()) + " where ca in p.categories)";
            }

            if (!landBuyerRequirement.getAcceptableLocations().isEmpty()) {
                for (DOLocation acceptableLocation : landBuyerRequirement.getAcceptableLocations()) {
                    locationString += " , point({latitude: " + acceptableLocation.getLatitude() + ", longitude: " + acceptableLocation.getLongitude() + "})";
                }
                locationString = locationString.replaceFirst(",", " WITH [") + "] AS centers ";

                afterQuery = " UNWIND centers AS center "
                        + " WITH l,p, center, point.distance(point({latitude: p.locationLatitude, longitude: p.locationLongitude}), center) AS distance "
                        + " WHERE distance <=  " + landBuyerRequirement.getAcceptableLocations().get(0).getRadius() * 1000 + " ";
            }
            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = AdvancedFilterUtil.generateWhereClause((ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }

            queryString = locationString + queryString + afterQuery + " OPTIONAL MATCH (p) -[r:R_SHARE]-(br:BuyerRequirement{buyerRequirementId:'" + landBuyerRequirement.getBuyerRequirementId() + "'} ) OPTIONAL MATCH (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(osi:SellInformation) OPTIONAL MATCH (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(ori:RentInformation) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) OPTIONAL MATCH (sa:Agent {agentId: p.sellAgentId}) OPTIONAL MATCH (ra:Agent {agentId: p.rentAgentId})  RETURN DISTINCT l,p,r,s,osi,ori,ra,sa ";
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

                ArrayList<DOLandShare> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        org.neo4j.driver.Record record = result.next();
                        // Extract property and land unit nodes
                        Value propertyValue = record.get("p");
                        Value landValue = record.get("l");
                        Value shareData = record.get("r");
                        Value rentData = record.get("ori");
                        Value sellData = record.get("osi");
                        Value sellerValue = record.get("s");
                        Value sellAgentValue = record.get("sa");
                        Value rentAgentValue = record.get("ra");
                        DOLandShare landShare = DAODataFillUtil.getLandShare(landValue, propertyValue, shareData);
                        if (!rentData.isNull()) {
                            landShare.setRentInformation(DAODataFillUtil.getRentInformation(rentData));
                        }
                        if (!sellData.isNull()) {
                            landShare.setSellInformation(DAODataFillUtil.getSellInformation(sellData));
                        }
                        if (!sellerValue.isNull()) {
                            landShare.setSellerName(sellerValue.get("fullName").asString());
                            landShare.setSellerType(sellerValue.get("type").asString());
                            landShare.setSellerMobile(sellerValue.get("primaryContactNumber").asString());
                            landShare.setSellerSalutation(sellerValue.get("salutation").asString());
                        }
                        if (!sellAgentValue.isNull()) {
                            landShare.setSellAgentName(sellAgentValue.get("fullName").asString());
                            landShare.setSellAgentSalutation(sellAgentValue.get("salutation").asString());
                            landShare.setSellAgentMobile(sellAgentValue.get("mobileNumber").asString());
                        }

                        if (!rentAgentValue.isNull()) {
                            landShare.setRentAgentName(rentAgentValue.get("fullName").asString());
                            landShare.setRentAgentSalutation(rentAgentValue.get("salutation").asString());
                            landShare.setRentAgetMobile(rentAgentValue.get("mobileNumber").asString());
                        }
                        list.add(landShare);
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
    public int buyerRequirementMatchCount(DOLandBuyerRequirement landBuyerRequirement, List<DOPropertyFilter> filterData) throws CustomException {

        try {

            String queryString = "  MATCH (l:Land)-[HAS_PROPERTY]-> (p:Property) ";
            String locationString = "";
            String afterQuery = "";

            ArrayList<String> rentOrSell = new ArrayList<>();
            switch (landBuyerRequirement.getTransactionType()) {
                case DataUtil.TRANSACTION_TYPE_BUY:
                    rentOrSell.add(DataUtil.TRANSACTION_TYPE_SELL);
                    // queryString = queryString + " MATCH (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(si:SellInformation) WHERE p.deleted = false and p.status IN ['" + DataUtil.STATUS_READY_TO_SELL + "', '" + DataUtil.STATUS_SALE_CONFIRMED + "'] ";
                    queryString = queryString + " MATCH (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(si:SellInformation)  WHERE p.deleted = false ";;

                    if (landBuyerRequirement.isBudgetFilter()) {

                        if (landBuyerRequirement.getBudgetMin() > 0) {
                            queryString += " and coalesce(si.price,0) >=" + landBuyerRequirement.getBudgetMin();
                        }

                        if (landBuyerRequirement.getBudgetMax() > 0) {
                            queryString += " and coalesce(si.price,0) <=" + landBuyerRequirement.getBudgetMax();
                        }
                    }

                    break;
                case DataUtil.TRANSACTION_TYPE_RENT:
                    rentOrSell.add(DataUtil.TRANSACTION_TYPE_RENT);
                    queryString = queryString + " MATCH (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(ri:RentInformation) WHERE p.deleted = false and p.status IN ['" + DataUtil.STATUS_READY_TO_SELL + "', '" + DataUtil.STATUS_SALE_CONFIRMED + "'] ";
                    queryString = queryString + " MATCH (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(ri:RentInformation)  WHERE p.deleted = false ";

                    if (landBuyerRequirement.isBudgetFilter()) {

                        if (landBuyerRequirement.getBudgetMin() > 0) {
                            queryString += " and coalesce(ri.rentFee,0) >=" + landBuyerRequirement.getBudgetMin();
                        }

                        if (landBuyerRequirement.getBudgetMax() > 0) {
                            queryString += " and coalesce(ri.rentFee, 0) <=" + landBuyerRequirement.getBudgetMax();
                        }
                    }
                    break;
                default:
                    throw new InvalidInputException("Invalid Transaction Type. Transaction Type : " + landBuyerRequirement.getTransactionType());

            }

            if (landBuyerRequirement.isLandAreaPerchFilter()) {

                if (landBuyerRequirement.getLandAreaPerchMin() > 0) {
                    queryString += " and l.landAreaPerch >=" + landBuyerRequirement.getLandAreaPerchMin();
                }

                if (landBuyerRequirement.getLandAreaPerchMax() > 0) {
                    queryString += " and l.landAreaPerch <=" + landBuyerRequirement.getLandAreaPerchMax();
                }
            }

            if (!landBuyerRequirement.getLandShapes().isEmpty()) {
                queryString += " and l.landShape in " + gson.toJson(landBuyerRequirement.getLandShapes());
            }

            if (!landBuyerRequirement.getApplication().isEmpty()) {
                //queryString += " and l.application in " + gson.toJson(landBuyerRequirement.getApplication());
                queryString += " and any(app in " + gson.toJson(landBuyerRequirement.getApplication()) + " where app in l.application) ";
            }
            if (!landBuyerRequirement.getNeighbourhood().isEmpty()) {
                queryString += " and l.neighbourhood in " + gson.toJson(landBuyerRequirement.getNeighbourhood());
            }
            if (!landBuyerRequirement.getDirection().isEmpty()) {
                queryString += " and l.direction in " + gson.toJson(landBuyerRequirement.getDirection());
            }
            if (!landBuyerRequirement.getNoiseAndPopulation().isEmpty()) {
                queryString += " and l.noiseAndPopulation in " + gson.toJson(landBuyerRequirement.getNoiseAndPopulation());
            }
            if (!landBuyerRequirement.getLevel().isEmpty()) {
                queryString += " and l.level in " + gson.toJson(landBuyerRequirement.getLevel());
            }
            if (!landBuyerRequirement.getViews().isEmpty()) {
                queryString += "and any(view in " + gson.toJson(landBuyerRequirement.getViews()) + " where view in l.views) ";
            }
            if (!landBuyerRequirement.getAddressTowns().isEmpty()) {
                queryString += " and l.addressTown in " + gson.toJson(landBuyerRequirement.getAddressTowns());
            }

            if (!landBuyerRequirement.getAccessRoad().isEmpty()) {
                queryString += " and l.accessRoad in " + gson.toJson(landBuyerRequirement.getAccessRoad());
            }

            if (!landBuyerRequirement.getUtilitiesAndInfrastructure().isEmpty()) {
                queryString += " and l.utilitiesAndInfrastructure in " + gson.toJson(landBuyerRequirement.getUtilitiesAndInfrastructure());
            }

            if (!landBuyerRequirement.getBoundaries().isEmpty()) {
                queryString += " and l.boundaries in " + gson.toJson(landBuyerRequirement.getBoundaries());
            }

            if (!landBuyerRequirement.getSoilCondition().isEmpty()) {
                queryString += " and l.soilCondition in " + gson.toJson(landBuyerRequirement.getSoilCondition());
            }

            if (!rentOrSell.isEmpty()) {
                queryString += " and p.rentOrSell in " + gson.toJson(rentOrSell);
            }
            if (!landBuyerRequirement.getCategories().isEmpty()) {
                queryString += " and any(ca in " + gson.toJson(landBuyerRequirement.getCategories()) + " where ca in p.categories)";
            }

            if (!landBuyerRequirement.getAcceptableLocations().isEmpty()) {
                for (DOLocation acceptableLocation : landBuyerRequirement.getAcceptableLocations()) {
                    locationString += " , point({latitude: " + acceptableLocation.getLatitude() + ", longitude: " + acceptableLocation.getLongitude() + "})";
                }
                locationString = locationString.replaceFirst(",", " WITH [") + "] AS centers ";

                afterQuery = " UNWIND centers AS center "
                        + " WITH l,p, center, point.distance(point({latitude: p.locationLatitude, longitude: p.locationLongitude}), center) AS distance "
                        + " WHERE distance <=  " + landBuyerRequirement.getAcceptableLocations().get(0).getRadius() * 1000 + " ";
            }

            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = AdvancedFilterUtil.generateWhereClause((ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }
            queryString = locationString + queryString + afterQuery + " OPTIONAL MATCH (p) -[r:R_SHARE]-(br:BuyerRequirement{buyerRequirementId:'" + landBuyerRequirement.getBuyerRequirementId() + "'} ) OPTIONAL MATCH (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(osi:SellInformation) OPTIONAL MATCH (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(ori:RentInformation) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) OPTIONAL MATCH (sa:Agent {agentId: p.sellAgentId}) OPTIONAL MATCH (ra:Agent {agentId: p.rentAgentId}) RETURN COUNT(DISTINCT p) AS propertyCount";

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
    public ArrayList<DOLandShare> buyerRequirementShareList(String buyerRequirementId) throws CustomException {
        try {

            String queryString = "MATCH (br:BuyerRequirement{buyerRequirementId:'" + buyerRequirementId + "'})-[r:R_SHARE]->(p:Property)-[HAS_PROPERTY]-(l:Land) OPTIONAL MATCH (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(osi:SellInformation) OPTIONAL MATCH (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(ori:RentInformation) OPTIONAL MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) OPTIONAL MATCH (sa:Agent {agentId: p.sellAgentId}) OPTIONAL MATCH (ra:Agent {agentId: p.rentAgentId}) RETURN l,p,r,s,osi,ori,ra,sa";

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOLandShare> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {
                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        org.neo4j.driver.Record record = result.next();
                        Value propertyValue = record.get("p");
                        Value landValue = record.get("l");
                        Value shareData = record.get("r");
                        Value rentData = record.get("ori");
                        Value sellData = record.get("osi");
                        Value sellerValue = record.get("s");
                        Value sellAgentValue = record.get("sa");
                        Value rentAgentValue = record.get("ra");
                        DOLandShare landShare = DAODataFillUtil.getLandShare(landValue, propertyValue, shareData);
                        if (!rentData.isNull()) {
                            landShare.setRentInformation(DAODataFillUtil.getRentInformation(rentData));
                        }
                        if (!sellData.isNull()) {
                            landShare.setSellInformation(DAODataFillUtil.getSellInformation(sellData));
                        }
                        if (!sellerValue.isNull()) {
                            landShare.setSellerName(sellerValue.get("fullName").asString());
                            landShare.setSellerType(sellerValue.get("type").asString());
                            landShare.setSellerMobile(sellerValue.get("primaryContactNumber").asString());
                            landShare.setSellerSalutation(sellerValue.get("salutation").asString());
                        }
                        if (!sellAgentValue.isNull()) {
                            landShare.setSellAgentName(sellAgentValue.get("fullName").asString());
                            landShare.setSellAgentSalutation(sellAgentValue.get("salutation").asString());
                            landShare.setSellAgentMobile(sellAgentValue.get("mobileNumber").asString());
                        }

                        if (!rentAgentValue.isNull()) {
                            landShare.setRentAgentName(rentAgentValue.get("fullName").asString());
                            landShare.setRentAgentSalutation(rentAgentValue.get("salutation").asString());
                            landShare.setRentAgetMobile(rentAgentValue.get("mobileNumber").asString());
                        }
                        list.add(landShare);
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

}
