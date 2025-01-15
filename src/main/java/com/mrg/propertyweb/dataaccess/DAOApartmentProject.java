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
import com.mrg.propertyweb.dataobject.DODistance;
import com.mrg.propertyweb.dataobject.DOSelect;
import com.mrg.propertyweb.dataobject.DOTower;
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
            params.put("contractor", project.getContractor());
            params.put("additionalNotes", project.getAdditionalNotes());
            params.put("garbageCollection", project.getGarbageCollection());
            params.put("deedStatus", project.getDeedStatus());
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
            params.put("createdAt", currentTime);
            params.put("status", DataUtil.STATUS_NEW);

            String qString = "CREATE (ap:ApartmentProject {"
                    + "projectId:$projectId,"
                    + "type:$type,"
                    + "status:$status,"
                    + "name:$name,"
                    + "company:$company,"
                    + "address:$address,"
                    + "contractor:$contractor,"
                    + "additionalNotes:$additionalNotes,"
                    + "garbageCollection:$garbageCollection,"
                    + "deedStatus:$deedStatus,"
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
                    + "createdAt:$createdAt,"
                    + "updatedAt:0 , deleted : false} )"
                    + " -[:" + DAOCommonDataUtil.R_PROJECT + "]->(p:Project  {projectId:$projectId,type:$type} )";

            if (!project.getLandmarks().isEmpty()) {
                for (DODistance distance : project.getLandmarks()) {
                    qString += ",(ap) -[:" + DAOCommonDataUtil.R_LANDMARK + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!project.getTowns().isEmpty()) {
                for (DODistance distance : project.getTowns()) {
                    qString += ",(ap) -[:" + DAOCommonDataUtil.R_TOWN + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!project.getBusStops().isEmpty()) {
                for (DODistance distance : project.getBusStops()) {
                    qString += ",(ap) -[:" + DAOCommonDataUtil.R_BUS_STOP + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!project.getRailwayStations().isEmpty()) {
                for (DODistance distance : project.getRailwayStations()) {
                    qString += ",(ap) -[:" + DAOCommonDataUtil.R_RAILWAY_STATION + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!project.getMetroStations().isEmpty()) {
                for (DODistance distance : project.getMetroStations()) {
                    qString += ",(ap) -[:" + DAOCommonDataUtil.R_METRO_STATION + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }

            if (!project.getTowers().isEmpty()) {
                for (DOTower tower : project.getTowers()) {
                    qString += ",(ap) -[:" + DAOCommonDataUtil.R_TOWER + "]->(:Tower  {name:'" + tower.getName() + "', noOfFloors:" + tower.getNoOfFloors() + ", unitsPerFloor:" + tower.getUnitsPerFloor() + ", noOfElevators:" + tower.getNoOfElevators() + ", features:'" + gson.toJson(tower.getFeatures()) + "'} )";
                }
            }

            if (!project.getParking().isEmpty()) {
                for (DOSelect select : project.getParking()) {
                    qString += ",(ap) -[:" + DAOCommonDataUtil.R_PARKING + "]->(:Select  {name:'" + select.getName() + "', selected:" + select.isSelected() + ", checkBoxVisible:" + select.isCheckBoxVisible() + "} )";
                }
            }
            if (!project.getCommonFacilities().isEmpty()) {
                for (DOSelect select : project.getCommonFacilities()) {
                    qString += ",(ap) -[:" + DAOCommonDataUtil.R_COMMON_FACILITIE + "]->(:Select  {name:'" + select.getName() + "', selected:" + select.isSelected() + ", checkBoxVisible:" + select.isCheckBoxVisible() + "} )";
                }
            }
            if (!project.getAdditionalFeatures().isEmpty()) {
                for (DOSelect select : project.getAdditionalFeatures()) {
                    qString += ",(ap) -[:" + DAOCommonDataUtil.R_ADDITIONAL_FEATURE + "]->(:Select  {name:'" + select.getName() + "', selected:" + select.isSelected() + ", checkBoxVisible:" + select.isCheckBoxVisible() + "} )";
                }
            }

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
            params.put("contractor", project.getContractor());
            params.put("additionalNotes", project.getAdditionalNotes());
            params.put("garbageCollection", project.getGarbageCollection());
            params.put("deedStatus", project.getDeedStatus());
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
            params.put("updatedAt", currentTime);

            String deleteQString = "MATCH (ap:ApartmentProject {projectId: '" + project.getProjectId() + "'}) OPTIONAL MATCH (ap) -[:" + DAOCommonDataUtil.R_LANDMARK + "]-(d1:Distance)"
                    + " OPTIONAL MATCH (ap) -[:" + DAOCommonDataUtil.R_TOWN + "]->(d2:Distance)"
                    + " OPTIONAL MATCH (ap) -[:" + DAOCommonDataUtil.R_BUS_STOP + "]->(d3:Distance)"
                    + " OPTIONAL MATCH (ap) -[:" + DAOCommonDataUtil.R_RAILWAY_STATION + "]->(d4:Distance)"
                    + " OPTIONAL MATCH (ap) -[:" + DAOCommonDataUtil.R_METRO_STATION + "]->(d5:Distance)"
                    + " OPTIONAL MATCH (ap) -[:" + DAOCommonDataUtil.R_TOWER + "]->(t:Tower)"
                    + " OPTIONAL MATCH (ap) -[:" + DAOCommonDataUtil.R_PARKING + "]->(s1:Select)"
                    + " OPTIONAL MATCH (ap) -[:" + DAOCommonDataUtil.R_COMMON_FACILITIE + "]->(s2:Select)"
                    + " OPTIONAL MATCH (ap) -[:" + DAOCommonDataUtil.R_ADDITIONAL_FEATURE + "]->(s3:Select)"
                    + " DETACH DELETE d1,d2,d3,d4,d5,t,s1,s2,s3";

            String qString = "MATCH (ap:ApartmentProject {projectId:$projectId}) SET ap.name = $name"
                    + ", ap.company = $company"
                    + ", ap.address = $address"
                    + ", ap.contractor = $contractor"
                    + ", ap.additionalNotes = $additionalNotes"
                    + ", ap.garbageCollection = $garbageCollection"
                    + ", ap.petFriendly = $petFriendly"
                    + ", ap.deedStatus = $deedStatus"
                    + ", ap.standByGenerator = $standByGenerator"
                    + ",ap.locationLatitude = $locationLatitude"
                    + ",ap.locationLongitude = $locationLongitude"
                    + ",ap.locationCity = $locationCity"
                    + ",ap.dsDivision = $dsDivision"
                    + ",ap.district = $district"
                    + ",ap.province = $province"
                    + ",ap.waterSump = $waterSump"
                    + ",ap.pressurePump = $pressurePump"
                    + ", ap.updatedAt = $updatedAt";

            String qs = "";
            if (!project.getLandmarks().isEmpty()) {
                for (DODistance distance : project.getLandmarks()) {
                    qs += " , (ap) -[:" + DAOCommonDataUtil.R_LANDMARK + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!project.getTowns().isEmpty()) {
                for (DODistance distance : project.getTowns()) {
                    qs += ",(ap) -[:" + DAOCommonDataUtil.R_TOWN + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!project.getBusStops().isEmpty()) {
                for (DODistance distance : project.getBusStops()) {
                    qs += ",(ap) -[:" + DAOCommonDataUtil.R_BUS_STOP + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!project.getRailwayStations().isEmpty()) {
                for (DODistance distance : project.getRailwayStations()) {
                    qs += ",(ap) -[:" + DAOCommonDataUtil.R_RAILWAY_STATION + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }
            if (!project.getMetroStations().isEmpty()) {
                for (DODistance distance : project.getMetroStations()) {
                    qs += ",(ap) -[:" + DAOCommonDataUtil.R_METRO_STATION + "]->(:Distance  {name:'" + distance.getName() + "', distance:" + distance.getDistance() + "} )";
                }
            }

            if (!project.getTowers().isEmpty()) {
                for (DOTower tower : project.getTowers()) {
                    qs += ",(ap) -[:" + DAOCommonDataUtil.R_TOWER + "]->(:Tower  {name:'" + tower.getName() + "', noOfFloors:" + tower.getNoOfFloors() + ", unitsPerFloor:" + tower.getUnitsPerFloor() + ", noOfElevators:" + tower.getNoOfElevators() + ", features:'" + gson.toJson(tower.getFeatures()) + "'} )";
                }
            }

            if (!project.getParking().isEmpty()) {
                for (DOSelect select : project.getParking()) {
                    qs += ",(ap) -[:" + DAOCommonDataUtil.R_PARKING + "]->(:Select  {name:'" + select.getName() + "', selected:" + select.isSelected() + ", checkBoxVisible:" + select.isCheckBoxVisible() + "} )";
                }
            }
            if (!project.getCommonFacilities().isEmpty()) {
                for (DOSelect select : project.getCommonFacilities()) {
                    qs += ",(ap) -[:" + DAOCommonDataUtil.R_COMMON_FACILITIE + "]->(:Select  {name:'" + select.getName() + "', selected:" + select.isSelected() + ", checkBoxVisible:" + select.isCheckBoxVisible() + "} )";
                }
            }
            if (!project.getAdditionalFeatures().isEmpty()) {
                for (DOSelect select : project.getAdditionalFeatures()) {
                    qs += ",(ap) -[:" + DAOCommonDataUtil.R_ADDITIONAL_FEATURE + "]->(:Select  {name:'" + select.getName() + "', selected:" + select.isSelected() + ", checkBoxVisible:" + select.isCheckBoxVisible() + "} )";
                }
            }

            if (!qs.isEmpty()) {
                qs = qs.replaceFirst(",", " CREATE");
            }

            final String deleteQueryString = deleteQString;
            System.out.println("----------------deleteQueryString---------------------------");
            System.out.println(deleteQueryString);

            final String queryString = qString + qs;
            System.out.println("----------------queryString---------------------------");
            System.out.println(qs);
            System.out.println(queryString);

            try (Session session = dbFactory.getSession()) {

                session.executeWrite(tx -> {
                    tx.run(deleteQueryString);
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

                    if (project != null) {
                        String landmarkQueryString = "MATCH (ap:ApartmentProject {projectId: '" + projectId + "'}) -[:" + DAOCommonDataUtil.R_LANDMARK + "]-(d:Distance) RETURN d ORDER BY d.name";
                        result = (Result) tx.run(landmarkQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            project.getLandmarks().add(DAODataFillUtil.getDistance(vData));
                        }

                        String townQueryString = "MATCH (ap:ApartmentProject {projectId: '" + projectId + "'}) -[:" + DAOCommonDataUtil.R_TOWN + "]-(d:Distance) RETURN d ORDER BY d.name";
                        result = (Result) tx.run(townQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            project.getTowns().add(DAODataFillUtil.getDistance(vData));
                        }

                        String busStopQueryString = "MATCH (ap:ApartmentProject {projectId: '" + projectId + "'}) -[:" + DAOCommonDataUtil.R_BUS_STOP + "]-(d:Distance) RETURN d ORDER BY d.name";
                        result = (Result) tx.run(busStopQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            project.getBusStops().add(DAODataFillUtil.getDistance(vData));
                        }

                        String railwayStationQueryString = "MATCH (ap:ApartmentProject {projectId: '" + projectId + "'}) -[:" + DAOCommonDataUtil.R_RAILWAY_STATION + "]-(d:Distance) RETURN d ORDER BY d.name";
                        result = (Result) tx.run(railwayStationQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            project.getRailwayStations().add(DAODataFillUtil.getDistance(vData));
                        }

                        String metroStationQueryString = "MATCH (ap:ApartmentProject {projectId: '" + projectId + "'}) -[:" + DAOCommonDataUtil.R_METRO_STATION + "]-(d:Distance) RETURN d ORDER BY d.name";
                        result = (Result) tx.run(metroStationQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            project.getMetroStations().add(DAODataFillUtil.getDistance(vData));
                        }

                        String towerQueryString = "MATCH (ap:ApartmentProject {projectId: '" + projectId + "'}) -[:" + DAOCommonDataUtil.R_TOWER + "]-(t:Tower) RETURN t ORDER BY t.name";
                        result = (Result) tx.run(towerQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            project.getTowers().add(DAODataFillUtil.getTower(vData));
                        }

                        String parkingQueryString = "MATCH (ap:ApartmentProject {projectId: '" + projectId + "'}) -[:" + DAOCommonDataUtil.R_PARKING + "]-(s:Select) RETURN s ORDER BY toLower(s.name)";
                        result = (Result) tx.run(parkingQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            project.getParking().add(DAODataFillUtil.getSelect(vData));
                        }

                        String commonFacilitieQueryString = "MATCH (ap:ApartmentProject {projectId: '" + projectId + "'}) -[:" + DAOCommonDataUtil.R_COMMON_FACILITIE + "]-(s:Select) RETURN s ORDER BY toLower(s.name)";
                        result = (Result) tx.run(commonFacilitieQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            project.getCommonFacilities().add(DAODataFillUtil.getSelect(vData));
                        }

                        String additionalFeatureQueryString = "MATCH (ap:ApartmentProject {projectId: '" + projectId + "'}) -[:" + DAOCommonDataUtil.R_ADDITIONAL_FEATURE + "]-(s:Select) RETURN s ORDER BY toLower(s.name)";
                        result = (Result) tx.run(additionalFeatureQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            project.getAdditionalFeatures().add(DAODataFillUtil.getSelect(vData));
                        }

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
