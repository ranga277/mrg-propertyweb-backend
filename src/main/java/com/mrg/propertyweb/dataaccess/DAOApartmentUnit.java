/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.mrg.propertyweb.dataaccess.util.DAOCommonDataUtil;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.DatabaseException;
import com.mrg.propertyweb.dataaccess.util.DAODataFillUtil;
import com.mrg.propertyweb.dataobject.DOApartmentUnit;
import com.mrg.propertyweb.dataobject.DOApartmentUnitParking;
import com.mrg.propertyweb.dataobject.DODocument;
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

/**
 *
 * @author Suranga
 */
public class DAOApartmentUnit implements IDAOApartmentUnit {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    IDbFactory dbFactory;

    DAOApartmentUnit(IDbFactory db) {
        dbFactory = db;
    }

    /**
     * Apartment Unit create
     *
     * @param apartmentUnit
     * @return id
     * @throws CustomException
     */
    @Override
    public String create(DOApartmentUnit apartmentUnit) throws CustomException {

        try {

            String id = UUID.randomUUID().toString();

            long currentTime = Instant.now().getEpochSecond();

            String qString = "CREATE (au:ApartmentUnit {"
                    + "pid:'" + id + "', "
                    + "pType:'" + apartmentUnit.getType() + "', "
                    + "locationLatitude:" + apartmentUnit.getLocationLatitude() + ", "
                    + "locationLongitude:" + apartmentUnit.getLocationLongitude() + ", "
                    + "status:'" + DataUtil.STATUS_NEW + "', "
                    + "projectId:'" + apartmentUnit.getProjectId() + "', "
                    + "sellerId:'" + apartmentUnit.getSellerId() + "', "
                    + "agentId:'" + apartmentUnit.getAgentId() + "', "
                    + "ownership:'" + apartmentUnit.getOwnership() + "', "
                    + "owners:'" + apartmentUnit.getOwners() + "', "
                    + "note:'" + apartmentUnit.getNote() + "', "
                    + "type:'" + apartmentUnit.getType() + "', "
                    + "unitNo:'" + apartmentUnit.getUnitNo() + "', "
                    + "noOfUnitsOnFloor:" + apartmentUnit.getNoOfUnitsOnFloor() + ", "
                    + "towerNoOrName:'" + apartmentUnit.getTowerNoOrName() + "', "
                    + "floorNo:" + apartmentUnit.getFloorNo() + ", "
                    + "noOfRooms:" + apartmentUnit.getNoOfRooms() + ", "
                    + "noOfACs:" + apartmentUnit.getNoOfACs() + ", "
                    + "noOfAttachedBathrooms:" + apartmentUnit.getNoOfAttachedBathrooms() + ", "
                    + "noOfCommonBathrooms:" + apartmentUnit.getNoOfCommonBathrooms() + ", "
                    + "unitAreaSqft:" + apartmentUnit.getUnitAreaSqft() + ", "
                    + "noOfBalconies:" + apartmentUnit.getNoOfBalconies() + ", "
                    + "furniture:'" + apartmentUnit.getFurniture() + "', "
                    + "noOfParkings:" + apartmentUnit.getNoOfParkings() + ", "
                    + "inspectionPersonName:'" + apartmentUnit.getInspectionPersonName() + "', "
                    + "inspectionPersonContact:'" + apartmentUnit.getInspectionPersonContact() + "', "
                    + "managementFee:" + apartmentUnit.getManagementFee() + ", "
                    + "rentOrSell:'" + apartmentUnit.getRentOrSell() + "', "
                    + "createdAt:" + currentTime + ", "
                    + "updatedAt:0, "
                    + "deleted:false"
                    + "})"
                    + " -[:HAS_PROPERTY]->(p:Property  {pid:'" + id + "', pType:'" + apartmentUnit.getpType() + "'} )";

            if ((apartmentUnit.getRentOrSell().equals(DataUtil.TYPE_SELL) || apartmentUnit.getRentOrSell().equals(DataUtil.TYPE_BOTH)) && apartmentUnit.getSellInformation() != null) {
                qString += " ,(au) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(s:SellInformation  {"
                        + "exclusive: " + apartmentUnit.getSellInformation().isExclusive() + ", "
                        + "paymentStatus:'" + apartmentUnit.getSellInformation().getPaymentStatus() + "',"
                        + "deedStatus:'" + apartmentUnit.getSellInformation().getDeedStatus() + "',"
                        + "managementFee:" + apartmentUnit.getSellInformation().getManagementFee() + ""
                        + "} )";
            }

            if ((apartmentUnit.getRentOrSell().equals(DataUtil.TYPE_RENT) || apartmentUnit.getRentOrSell().equals(DataUtil.TYPE_BOTH)) && apartmentUnit.getRentInformation() != null) {
                qString += " ,(au) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(r:RentInformation  {"
                        + "exclusive: " + apartmentUnit.getRentInformation().isExclusive() + ", "
                        + "onlyForeigners:" + apartmentUnit.getRentInformation().isOnlyForeigners() + ","
                        + "minimumTermMonths:" + apartmentUnit.getRentInformation().getMinimumTermMonths() + ","
                        + "rentInAdvanceMonth:" + apartmentUnit.getRentInformation().getRentInAdvanceMonth() + ","
                        + "securityDeposit:" + apartmentUnit.getRentInformation().getSecurityDeposit() + ","
                        + "rentFee:" + apartmentUnit.getRentInformation().getRentFee() + ","
                        + "includeManagementFee:" + apartmentUnit.getRentInformation().isIncludeManagementFee() + ","
                        + "managementFee:" + apartmentUnit.getRentInformation().getManagementFee() + ""
                        + "} )";
            }

            if (!apartmentUnit.getParkings().isEmpty()) {
                for (DOApartmentUnitParking apartmentUnitParking : apartmentUnit.getParkings()) {
                    qString += ",(au) -[:" + DAOCommonDataUtil.R_PARKING + "]->(:ApartmentUnitParking  {covered:'" + apartmentUnitParking.getCovered() + "', identification:'" + apartmentUnitParking.getIdentification() + "'} )";
                }
            }

            String layoutQuery = "";
            if (!apartmentUnit.getUnitLayouts().isEmpty()) {
                for (DODocument unitLayout : apartmentUnit.getUnitLayouts()) {
                    layoutQuery += " WITH au MATCH (lo:Document {documentId: '" + unitLayout.getDocumentId() + "'}) CREATE (au)-[:" + DAOCommonDataUtil.R_UNIT_LAYOUT + "]->(lo)";
                }
            }

            String attachedPhotoQuery = "";
            if (!apartmentUnit.getAttachedPhotos().isEmpty()) {
                for (DODocument attachedPhoto : apartmentUnit.getAttachedPhotos()) {
                    layoutQuery += " WITH au MATCH (ap:Document {documentId: '" + attachedPhoto.getDocumentId() + "'}) CREATE (au)-[:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]->(ap)";
                }
            }

            final String queryString = qString + layoutQuery + attachedPhotoQuery;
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

    /**
     * Apartment Unit update
     *
     * @param apartmentUnit
     * @throws CustomException
     */
    @Override
    public void update(DOApartmentUnit apartmentUnit) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            String deleteQString = "MATCH (au:ApartmentUnit {pid:'" + apartmentUnit.getPid() + "'})"
                    + " OPTIONAL MATCH (au) -[:" + DAOCommonDataUtil.R_PARKING + "]-(p:ApartmentUnitParking)"
                    + " OPTIONAL MATCH (au) -[r_ul:" + DAOCommonDataUtil.R_UNIT_LAYOUT + "]->(ul:Document)"
                    + " OPTIONAL MATCH (au) -[r_ap:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]->(ap:Document)"
                    + " OPTIONAL MATCH (au) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(s:SellInformation)"
                    + " OPTIONAL MATCH (au) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(r:RentInformation)"
                    + " DELETE r_ul,r_ap "
                    + " DETACH DELETE p,s,r";

            String qString = "MATCH (au:ApartmentUnit {pid:'" + apartmentUnit.getPid() + "'}) "
                    + "SET  au.projectId = '" + apartmentUnit.getProjectId() + "', "
                    + "au.sellerId = '" + apartmentUnit.getSellerId() + "', "
                    + "au.locationLatitude = " + apartmentUnit.getLocationLatitude() + ", "
                    + "au.locationLongitude = " + apartmentUnit.getLocationLongitude() + ", "
                    + "au.agentId = '" + apartmentUnit.getAgentId() + "', "
                    + "au.ownership = '" + apartmentUnit.getOwnership() + "', "
                    + "au.owners = '" + apartmentUnit.getOwners() + "', "
                    + "au.note = '" + apartmentUnit.getNote() + "', "
                    + "au.type = '" + apartmentUnit.getType() + "', "
                    + "au.unitNo = '" + apartmentUnit.getUnitNo() + "', "
                    + "au.noOfUnitsOnFloor = " + apartmentUnit.getNoOfUnitsOnFloor() + ", "
                    + "au.towerNoOrName = '" + apartmentUnit.getTowerNoOrName() + "', "
                    + "au.floorNo = " + apartmentUnit.getFloorNo() + ", "
                    + "au.noOfRooms = " + apartmentUnit.getNoOfRooms() + ", "
                    + "au.noOfACs = " + apartmentUnit.getNoOfACs() + ", "
                    + "au.noOfAttachedBathrooms = " + apartmentUnit.getNoOfAttachedBathrooms() + ", "
                    + "au.noOfCommonBathrooms = " + apartmentUnit.getNoOfCommonBathrooms() + ", "
                    + "au.unitAreaSqft = " + apartmentUnit.getUnitAreaSqft() + ", "
                    + "au.noOfBalconies = " + apartmentUnit.getNoOfBalconies() + ", "
                    + "au.furniture = '" + apartmentUnit.getFurniture() + "', "
                    + "au.noOfParkings = " + apartmentUnit.getNoOfParkings() + ", "
                    + "au.inspectionPersonName = '" + apartmentUnit.getInspectionPersonName() + "', "
                    + "au.inspectionPersonContact = '" + apartmentUnit.getInspectionPersonContact() + "', "
                    + "au.managementFee = " + apartmentUnit.getManagementFee() + ", "
                    + "au.rentOrSell = '" + apartmentUnit.getRentOrSell() + "', "
                    + "au.updatedAt = " + currentTime;

            if ((apartmentUnit.getRentOrSell().equals(DataUtil.TYPE_SELL) || apartmentUnit.getRentOrSell().equals(DataUtil.TYPE_BOTH)) && apartmentUnit.getSellInformation() != null) {
                qString += " CREATE (au) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(:SellInformation  {"
                        + "exclusive: " + apartmentUnit.getSellInformation().isExclusive() + ", "
                        + "paymentStatus:'" + apartmentUnit.getSellInformation().getPaymentStatus() + "',"
                        + "deedStatus:'" + apartmentUnit.getSellInformation().getDeedStatus() + "',"
                        + "managementFee:" + apartmentUnit.getSellInformation().getManagementFee() + ""
                        + "} )";
            }

            if ((apartmentUnit.getRentOrSell().equals(DataUtil.TYPE_RENT) || apartmentUnit.getRentOrSell().equals(DataUtil.TYPE_BOTH)) && apartmentUnit.getRentInformation() != null) {
                qString += " CREATE (au) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(:RentInformation  {"
                        + "exclusive: " + apartmentUnit.getRentInformation().isExclusive() + ", "
                        + "onlyForeigners:" + apartmentUnit.getRentInformation().isOnlyForeigners() + ","
                        + "minimumTermMonths:" + apartmentUnit.getRentInformation().getMinimumTermMonths() + ","
                        + "rentInAdvanceMonth:" + apartmentUnit.getRentInformation().getRentInAdvanceMonth() + ","
                        + "securityDeposit:" + apartmentUnit.getRentInformation().getSecurityDeposit() + ","
                        + "rentFee:" + apartmentUnit.getRentInformation().getRentFee() + ","
                        + "includeManagementFee:" + apartmentUnit.getRentInformation().isIncludeManagementFee() + ","
                        + "managementFee:" + apartmentUnit.getRentInformation().getManagementFee() + ""
                        + "} )";
            }

            if (!apartmentUnit.getParkings().isEmpty()) {
                for (DOApartmentUnitParking apartmentUnitParking : apartmentUnit.getParkings()) {
                    qString += ",(au) -[:" + DAOCommonDataUtil.R_PARKING + "]->(:ApartmentUnitParking  {covered:'" + apartmentUnitParking.getCovered() + "', identification:'" + apartmentUnitParking.getIdentification() + "'} )";
                }
            }

            String layoutQuery = "";
            if (!apartmentUnit.getUnitLayouts().isEmpty()) {
                for (DODocument unitLayout : apartmentUnit.getUnitLayouts()) {
                    layoutQuery += " WITH au MATCH (lo:Document {documentId: '" + unitLayout.getDocumentId() + "'}) CREATE (au)-[:" + DAOCommonDataUtil.R_UNIT_LAYOUT + "]->(lo)";
                }
            }

            String attachedPhotoQuery = "";
            if (!apartmentUnit.getAttachedPhotos().isEmpty()) {
                for (DODocument attachedPhoto : apartmentUnit.getAttachedPhotos()) {
                    layoutQuery += " WITH au MATCH (ap:Document {documentId: '" + attachedPhoto.getDocumentId() + "'}) CREATE (au)-[:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]->(ap)";
                }
            }

            final String queryString = qString + layoutQuery + attachedPhotoQuery;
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
     * Apartment Unit details get
     *
     * @param pid
     * @return Apartment Unit details
     * @throws CustomException
     */
    @Override
    public DOApartmentUnit get(String pid) throws CustomException {
        try {
            String queryString = "MATCH (au:ApartmentUnit ) WHERE au.pid = '" + pid + "' RETURN au";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOApartmentUnit apartmentUnit = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        apartmentUnit = DAODataFillUtil.getApartmentUnit(vData);
                        break;
                    }
                    if (apartmentUnit != null) {
                        String parkingQueryString = "MATCH (au:ApartmentUnit {pid:'" + apartmentUnit.getPid() + "'}) -[:" + DAOCommonDataUtil.R_PARKING + "]-(p:ApartmentUnitParking) RETURN p";
                        result = (Result) tx.run(parkingQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            apartmentUnit.getParkings().add(DAODataFillUtil.getApartmentUnitParking(vData));
                        }

                        String layoutQueryString = "MATCH (au:ApartmentUnit {pid:'" + apartmentUnit.getPid() + "'}) -[:" + DAOCommonDataUtil.R_UNIT_LAYOUT + "]-(d:Document) RETURN d";
                        result = (Result) tx.run(layoutQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            apartmentUnit.getUnitLayouts().add(DAODataFillUtil.getDocument(vData));
                        }

                        String attachPhotosQueryString = "MATCH (au:ApartmentUnit {pid:'" + apartmentUnit.getPid() + "'}) -[:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]-(d:Document) RETURN d";
                        result = (Result) tx.run(attachPhotosQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            apartmentUnit.getAttachedPhotos().add(DAODataFillUtil.getDocument(vData));
                        }

                        if (apartmentUnit.getRentOrSell().equals(DataUtil.TYPE_RENT) || apartmentUnit.getRentOrSell().equals(DataUtil.TYPE_BOTH)) {
                            String rentQueryString = "MATCH (au:ApartmentUnit {pid:'" + apartmentUnit.getPid() + "'}) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(r:RentInformation) RETURN r";
                            result = (Result) tx.run(rentQueryString);
                            while (result.hasNext()) {
                                Value vData = result.next().fields().get(0).value();
                                apartmentUnit.setRentInformation(DAODataFillUtil.getRentInformation(vData));
                            }
                        }

                        if (apartmentUnit.getRentOrSell().equals(DataUtil.TYPE_SELL) || apartmentUnit.getRentOrSell().equals(DataUtil.TYPE_BOTH)) {
                            String sellQueryString = "MATCH (au:ApartmentUnit {pid:'" + apartmentUnit.getPid() + "'}) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(s:SellInformation) RETURN s";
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
            String queryString = "MATCH (au:ApartmentUnit ) WHERE au.deleted = false and  au.pid = '" + pid + "' RETURN au";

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
            String queryString = "MATCH (au:" + label + ") WHERE au.deleted = false ";

            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause("au", (ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }
            queryString = queryString + " RETURN au ";

            if (orderFields != null && !orderFields.isEmpty()) {
                String orderStr = String.join(",au.", orderFields);
                queryString = queryString + "ORDER BY au." + orderStr;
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

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOApartmentUnit> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        list.add(DAODataFillUtil.getApartmentUnit(vData));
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
            String queryString = "MATCH (au:" + label + ") WHERE au.deleted = false ";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause("au", (ArrayList<DOPropertyFilter>) filterData);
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
