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
import com.mrg.propertyweb.dataobject.DOApartmentProject;
import com.mrg.propertyweb.dataobject.DOApartmentProjectListItem;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.filters.FilterUtil;
import com.mrg.propertyweb.util.DataUtil;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.neo4j.driver.Value;

/**
 *
 * @author Suranga
 */
public class DAOApartmentProject implements IDAOApartmentProject {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    IDbFactory dbFactory;
    Gson gson = new Gson();

    DAOApartmentProject(IDbFactory db) {
        dbFactory = db;
    }

    /**
     * Project create
     *
     * @param project
     * @return id
     * @throws CustomException
     */
    @Override
    public String create(DOApartmentProject project) throws CustomException {

        try {

            String id = DAOIDGenerator.getNumberId("ApartmentProject");

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("projectId", id);
            params.put("type", project.getType());
            params.put("name", project.getName());
            params.put("company", project.getCompany());
            params.put("address", project.getAddress());
            params.put("localAuthorityArea", project.getLocalAuthorityArea());
            params.put("addressTown", project.getAddressTown());
            params.put("contractor", project.getContractor());
            params.put("additionalNotes", project.getAdditionalNotes());
            params.put("garbageCollection", project.getGarbageCollection());
            params.put("petFriendly", project.getPetFriendly());
            params.put("standByGenerator", project.getStandByGenerator());
            params.put("locationLatitude", project.getLocationLatitude());
            params.put("locationLongitude", project.getLocationLongitude());
            params.put("locationCity", project.getLocationCity());
            params.put("dsDivision", project.getDsDivision());
            params.put("district", project.getDistrict());
            params.put("province", project.getProvince());
            params.put("waterSump", project.isWaterSump());
            params.put("pressurePump", project.isPressurePump());
            params.put("landmarks", gson.toJson(project.getLandmarks()));
            params.put("towns", gson.toJson(project.getTowns()));
            params.put("busStops", gson.toJson(project.getBusStops()));
            params.put("railwayStations", gson.toJson(project.getRailwayStations()));
            params.put("metroStations", gson.toJson(project.getMetroStations()));
            params.put("towers", gson.toJson(project.getTowers()));
            params.put("parking", gson.toJson(project.getParking()));
            params.put("commonFacilities", gson.toJson(project.getCommonFacilities()));
            params.put("additionalFeatures", gson.toJson(project.getAdditionalFeatures()));
            params.put("createdAt", currentTime);
            params.put("status", DataUtil.STATUS_NEW);

            String qString = "CREATE (ap:ApartmentProject {"
                    + "projectId:$projectId,"
                    + "type:$type,"
                    + "status:$status,"
                    + "name:$name,"
                    + "company:$company,"
                    + "address:$address,"
                    + "addressTown:$addressTown,"
                    + "localAuthorityArea:$localAuthorityArea,"
                    + "contractor:$contractor,"
                    + "additionalNotes:$additionalNotes,"
                    + "garbageCollection:$garbageCollection,"
                    + "petFriendly:$petFriendly,"
                    + "standByGenerator:$standByGenerator,"
                    + "locationLatitude:$locationLatitude,"
                    + "locationLongitude:$locationLongitude,"
                    + "locationCity:$locationCity,"
                    + "dsDivision:$dsDivision,"
                    + "district:$district,"
                    + "province:$province,"
                    + "waterSump:$waterSump,"
                    + "pressurePump:$pressurePump,"
                    + "landmarks:$landmarks,"
                    + "towns:$towns,"
                    + "busStops:$busStops,"
                    + "railwayStations:$railwayStations,"
                    + "metroStations:$metroStations,"
                    + "towers:$towers,"
                    + "parking:$parking,"
                    + "commonFacilities:$commonFacilities,"
                    + "additionalFeatures:$additionalFeatures,"
                    + "createdAt:$createdAt,"
                    + "updatedAt:0 , deleted : false} )"
                    + " -[:" + DAOCommonDataUtil.R_PROJECT + "]->(p:Project  {projectId:$projectId,type:$type} )";

            final String queryString = qString;
            System.out.println(queryString);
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
     * Project update
     *
     * @param project
     * @throws CustomException
     */
    @Override
    public void update(DOApartmentProject project) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("projectId", project.getProjectId());
            params.put("type", project.getType());
            params.put("name", project.getName());
            params.put("company", project.getCompany());
            params.put("address", project.getAddress());
            params.put("localAuthorityArea", project.getLocalAuthorityArea());
            params.put("addressTown", project.getAddressTown());
            params.put("contractor", project.getContractor());
            params.put("additionalNotes", project.getAdditionalNotes());
            params.put("garbageCollection", project.getGarbageCollection());
            params.put("petFriendly", project.getPetFriendly());
            params.put("standByGenerator", project.getStandByGenerator());
            params.put("locationLatitude", project.getLocationLatitude());
            params.put("locationLongitude", project.getLocationLongitude());
            params.put("locationCity", project.getLocationCity());
            params.put("dsDivision", project.getDsDivision());
            params.put("district", project.getDistrict());
            params.put("province", project.getProvince());
            params.put("waterSump", project.isWaterSump());
            params.put("pressurePump", project.isPressurePump());
            params.put("landmarks", gson.toJson(project.getLandmarks()));
            params.put("towns", gson.toJson(project.getTowns()));
            params.put("busStops", gson.toJson(project.getBusStops()));
            params.put("railwayStations", gson.toJson(project.getRailwayStations()));
            params.put("metroStations", gson.toJson(project.getMetroStations()));
            params.put("towers", gson.toJson(project.getTowers()));
            params.put("parking", gson.toJson(project.getParking()));
            params.put("commonFacilities", gson.toJson(project.getCommonFacilities()));
            params.put("additionalFeatures", gson.toJson(project.getAdditionalFeatures()));
            params.put("updatedAt", currentTime);

            String qString = "MATCH (ap:ApartmentProject {projectId:$projectId}) SET "
                    + "ap.name = $name,"
                    + "ap.company = $company,"
                    + "ap.address = $address,"
                    + "ap.localAuthorityArea = $localAuthorityArea, "
                    + "ap.addressTown = $addressTown,"
                    + "ap.contractor = $contractor,"
                    + "ap.additionalNotes = $additionalNotes,"
                    + "ap.garbageCollection = $garbageCollection,"
                    + "ap.petFriendly = $petFriendly,"
                    + "ap.standByGenerator = $standByGenerator,"
                    + "ap.locationLatitude = $locationLatitude,"
                    + "ap.locationLongitude = $locationLongitude,"
                    + "ap.locationCity = $locationCity,"
                    + "ap.dsDivision = $dsDivision,"
                    + "ap.district = $district,"
                    + "ap.province = $province,"
                    + "ap.waterSump = $waterSump,"
                    + "ap.pressurePump = $pressurePump,"
                    + "ap.landmarks = $landmarks,"
                    + "ap.towns = $towns,"
                    + "ap.busStops = $busStops,"
                    + "ap.railwayStations = $railwayStations,"
                    + "ap.metroStations = $metroStations,"
                    + "ap.towers = $towers,"
                    + "ap.parking = $parking,"
                    + "ap.commonFacilities = $commonFacilities,"
                    + "ap.additionalFeatures = $additionalFeatures,"
                    + "ap.updatedAt = $updatedAt";

            final String queryString = qString;
            System.out.println("----------------queryString---------------------------");
            System.out.println(queryString);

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

    /**
     * Project details get
     *
     * @param projectId
     * @return Project details
     * @throws CustomException
     */
    @Override
    public DOApartmentProject get(String projectId) throws CustomException {
        try {
            String queryString = "MATCH (ap:ApartmentProject) WHERE ap.projectId = '" + projectId + "' RETURN ap";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOApartmentProject project = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        project = DAODataFillUtil.getApartmentProject(vData);
                        break;
                    }
                    return project;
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
     * Project delete
     *
     * @param projectId
     * @return deleted or not
     * @throws CustomException
     */
    @Override
    public boolean delete(String projectId) throws CustomException {
        boolean isDeleted = false;
        try {
            String queryString = "MATCH (a:ApartmentProject {projectId:'" + projectId + "'}) SET a.deleted = true RETURN a";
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
     * Project is exists by projectId
     *
     *
     * @param projectId
     * @return isExist or not
     * @throws CustomException
     */
    @Override
    public boolean isExistsById(String projectId) throws CustomException {
        try {
            String queryString = "MATCH (a:ApartmentProject) WHERE a.deleted = false and  a.projectId = '" + projectId + "' RETURN a";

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
     * Project list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return Project list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOApartmentProjectListItem> list(int skip, int limit, List<DOPropertyFilter> filterData,
            ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        try {

            String label = "ApartmentProject";
            String queryString = "MATCH (a:" + label + ") WHERE a.deleted = false ";

            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause("a", (ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }
            queryString = queryString + " RETURN a ";

            if (orderFields != null && !orderFields.isEmpty()) {
                String orderStr = String.join(",a.", orderFields);
                queryString = queryString + "ORDER BY a." + orderStr;
                if (isDescending) {
                    queryString += " DESC";
                }
            } else {
                queryString = queryString + "ORDER BY a.projectId";
                if (isDescending) {
                    queryString += " DESC";
                }
            }
            queryString = queryString + " SKIP " + skip + " LIMIT " + limit;

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOApartmentProjectListItem> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        list.add(DAODataFillUtil.getApartmentProjectListItem(vData));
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
     * Project count
     *
     * @param filterData
     * @return Project count
     * @throws CustomException
     */
    @Override
    public int count(List<DOPropertyFilter> filterData) throws CustomException {

        try {

            String whereClause = "";
            String label = "ApartmentProject";
            String queryString = "MATCH (a:" + label + ") WHERE a.deleted = false ";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause("a", (ArrayList<DOPropertyFilter>) filterData);
            }

            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }

            queryString = queryString + " RETURN count(a) as count ";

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
    public void commonFacilityCreate(String name) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("name", name);
            params.put("createdAt", currentTime);

            String queryString = "CREATE (c:CommonFacility {"
                    + "name:$name,"
                    + "createdAt : $createdAt"
                    + "} )";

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

    @Override
    public ArrayList<String> commonFacilityList() throws CustomException {

        try {

            String queryString = "MATCH (c:CommonFacility) RETURN c ORDER BY c.createdAt";

            try (Session session = dbFactory.getSession()) {

                ArrayList<String> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        list.add(vData.get("name").asString());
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
    public boolean isExistsByCommonFacility(String name) throws CustomException {
        try {
            String queryString = "MATCH (c:CommonFacility) WHERE c.name = '" + name + "' RETURN c";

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
