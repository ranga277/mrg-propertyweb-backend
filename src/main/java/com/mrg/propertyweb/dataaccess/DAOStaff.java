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
import com.mrg.propertyweb.dataobject.DODocument;
import com.mrg.propertyweb.dataobject.DOLocation;
import com.mrg.propertyweb.dataobject.DOStaff;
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

/**
 *
 * @author Suranga
 */
public class DAOStaff implements IDAOStaff {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    IDbFactory dbFactory;
    Gson gson;

    DAOStaff(IDbFactory db) {
        dbFactory = db;
        gson = new Gson();
    }

    /**
     * Staff create
     *
     * @param staff
     * @return id
     * @throws CustomException
     */
    @Override
    public String create(DOStaff staff) throws CustomException {

        try {

            String id = UUID.randomUUID().toString();

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("staffId", id);
            params.put("agentId", id);
            params.put("fullName", staff.getFullName());
            params.put("email", staff.getEmail());
            params.put("mobileNumber", staff.getMobileNumber());
            params.put("whatsAppNumber", staff.getWhatsAppNumber());
            params.put("address", staff.getAddress());
            params.put("propertyClass", staff.getPropertyClass());
            params.put("categories", staff.getCategories());
            params.put("transactionType", staff.getTransactionType());
            params.put("idNumber", staff.getIdNumber());
            params.put("idType", staff.getIdType());
            params.put("type", staff.getType());
            params.put("staff", true);
            params.put("status", DataUtil.STATUS_REGISTERED);
            params.put("createdAt", currentTime);

            String queryStr = "";

            if (staff.getType().equals(DataUtil.STAFF_TYPE_BDE)) {
                queryStr = "CREATE (a:Staff:Agent {"
                        + "staffId:$staffId,"
                        + "agentId:$agentId,"
                        + "fullName:$fullName,"
                        + "email:$email,"
                        + "mobileNumber:$mobileNumber,"
                        + "whatsAppNumber:$whatsAppNumber,"
                        + "address:$address,"
                        + "idNumber:$idNumber,"
                        + "idType:$idType,"
                        + "propertyClass:$propertyClass,"
                        + "categories:$categories,"
                        + "transactionType:$transactionType,"
                        + "type:$type,"
                        + "staff:$staff,"
                        + "status:$status,"
                        + "createdAt : $createdAt,"
                        + "updatedAt : 0} ) RETURN a";
            } else {
                queryStr = "CREATE (a:Staff {"
                        + "staffId:$staffId,"
                        + "fullName:$fullName,"
                        + "email:$email,"
                        + "mobileNumber:$mobileNumber,"
                        + "whatsAppNumber:$whatsAppNumber,"
                        + "address:$address,"
                        + "idNumber:$idNumber,"
                        + "idType:$idType,"
                        + "propertyClass:$propertyClass,"
                        + "categories:$categories,"
                        + "transactionType:$transactionType,"
                        + "type:$type,"
                        + "status:$status,"
                        + "createdAt : $createdAt,"
                        + "updatedAt : 0} ) RETURN a";
            }

            String queryString = queryStr;

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });

                for (DOLocation allocateArea : staff.getAllocateAreas()) {
                    String allocateAreaId = UUID.randomUUID().toString();
                    String sqlAllocateArea = "MATCH (a:Staff {staffId: '" + id + "'}) CREATE (a)-[:" + DAOCommonDataUtil.R_ALLOCATE_AREA + "]->(z:AllocateArea  {allocateAreaId:'" + allocateAreaId + "', longitude:" + allocateArea.getLongitude() + ", latitude:" + allocateArea.getLatitude()
                            + ", radius:" + allocateArea.getRadius() + ",cities:" + gson.toJson(allocateArea.getCities()) + "} )";
                    session.executeWrite(tx -> {
                        tx.run(sqlAllocateArea);
                        return null;
                    });
                }

                for (DODocument document : staff.getDocuments()) {
                    String sqlDocument = "MATCH (a:Staff {staffId: '" + id + "'}),(d:Document {documentId: '" + document.getDocumentId() + "'}) CREATE (a)-[r:" + DAOCommonDataUtil.R_DOCUMENT + "]->(d)";
                    session.executeWrite(tx -> {
                        tx.run(sqlDocument);
                        return null;
                    });
                }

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
     * Staff update
     *
     * @param staff
     * @throws CustomException
     */
    @Override
    public void update(DOStaff staff) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("staffId", staff.getStaffId());
            params.put("fullName", staff.getFullName());
            params.put("email", staff.getEmail());
            params.put("mobileNumber", staff.getMobileNumber());
            params.put("whatsAppNumber", staff.getWhatsAppNumber());
            params.put("address", staff.getAddress());
            params.put("propertyClass", staff.getPropertyClass());
            params.put("categories", staff.getCategories());
            params.put("transactionType", staff.getTransactionType());
            params.put("idNumber", staff.getIdNumber());
            params.put("idType", staff.getIdType());
            params.put("type", staff.getType());
            params.put("updatedAt", currentTime);

            String queryString = "MATCH (a:Staff {staffId:$staffId}) SET "
                    + "a.fullName = $fullName,"
                    + "a.mobileNumber = $mobileNumber,"
                    + "a.email = $email,"
                    + "a.whatsAppNumber= $whatsAppNumber,"
                    + "a.idNumber = $idNumber,"
                    + "a.idType = $idType,"
                    + "a.address = $address,"
                    + "a.type = $type,"
                    + "a.propertyClass = $propertyClass,"
                    + "a.categories = $categories,"
                    + "a.transactionType = $transactionType,"
                    + "a.updatedAt = $updatedAt"
                    + " RETURN a";

            try (Session session = dbFactory.getSession()) {

                String deleteQString = "MATCH (s:Staff {staffId:'" + staff.getStaffId() + "'})"
                        + " OPTIONAL MATCH (s) -[r:" + DAOCommonDataUtil.R_DOCUMENT + "]-(d:Document)"
                        + " OPTIONAL MATCH (s) -[:" + DAOCommonDataUtil.R_ALLOCATE_AREA + "]-(l:AllocateArea)"
                        + " DELETE r DETACH DELETE l";

                session.executeWrite(tx -> {
                    tx.run(deleteQString);
                    return null;
                });

                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });

                for (DOLocation allocateArea : staff.getAllocateAreas()) {
                    String allocateAreaId = UUID.randomUUID().toString();
                    String sqlAllocateArea = "MATCH (a:Staff {staffId: '" + staff.getStaffId() + "'}) CREATE (a)-[:" + DAOCommonDataUtil.R_ALLOCATE_AREA + "]->(z:AllocateArea  {allocateAreaId:'" + allocateAreaId + "', longitude:" + allocateArea.getLongitude() + ", latitude:" + allocateArea.getLatitude()
                            + ", radius:" + allocateArea.getRadius() + ",cities:" + gson.toJson(allocateArea.getCities()) + "} )";
                    session.executeWrite(tx -> {
                        tx.run(sqlAllocateArea);
                        return null;
                    });
                }

                for (DODocument document : staff.getDocuments()) {
                    String sqlDocument = "MATCH (a:Staff {staffId: '" + staff.getStaffId() + "'}),(d:Document {documentId: '" + document.getDocumentId() + "'}) CREATE (a)-[r:" + DAOCommonDataUtil.R_DOCUMENT + "]->(d)";
                    session.executeWrite(tx -> {
                        tx.run(sqlDocument);
                        return null;
                    });
                }
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    /**
     * Staff details get
     *
     * @param staffId
     * @return Staff details
     * @throws CustomException
     */
    @Override
    public DOStaff get(String staffId) throws CustomException {
        try {
            String queryString = "MATCH (a:Staff) WHERE a.staffId = '" + staffId + "' RETURN a";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOStaff staff = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        staff = DAODataFillUtil.getStaff(vData);
                        break;
                    }

                    if (staff != null) {
                        String queryString2 = "MATCH (a:Staff {staffId: '" + staffId + "'}) -[:" + DAOCommonDataUtil.R_ALLOCATE_AREA + "]-(z:AllocateArea) RETURN z";
                        Result result2 = (Result) tx.run(queryString2);
                        while (result2.hasNext()) {
                            Value vData2 = result2.next().fields().get(0).value();
                            staff.getAllocateAreas().add(DAODataFillUtil.getLocation(vData2));
                        }

                        String queryString3 = "MATCH (a:Staff {staffId: '" + staffId + "'}) -[:" + DAOCommonDataUtil.R_DOCUMENT + "]-(d:Document) RETURN d";
                        Result result3 = (Result) tx.run(queryString3);
                        while (result3.hasNext()) {
                            Value vData3 = result3.next().fields().get(0).value();
                            staff.getDocuments().add(DAODataFillUtil.getDocument(vData3));
                        }
                    }
                    return staff;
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
    public void activate(String staffId) throws CustomException {
        try {
            String queryString = "MATCH (a:Staff {staffId:'" + staffId + "'}) SET a.status = '" + DataUtil.STATUS_ACTIVE + "' RETURN a";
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
    public void deactivate(String staffId) throws CustomException {
        try {
            String queryString = "MATCH (a:Staff {staffId:'" + staffId + "'}) SET a.status = '" + DataUtil.STATUS_INACTIVE + "' RETURN a";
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

    /**
     * Staff delete
     *
     * @param staffId
     * @throws CustomException
     */
    @Override
    public void delete(String staffId) throws CustomException {
        try {
            String queryString = "MATCH (a:Staff {staffId:'" + staffId + "'}) SET a.status = '" + DataUtil.STATUS_DELETED + "' RETURN a";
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

    /**
     * Staff is exists by staffId
     *
     *
     * @param staffId
     * @return isExist or not
     * @throws CustomException
     */
    @Override
    public boolean isExistsById(String staffId) throws CustomException {
        try {
            String queryString = "MATCH (a:Staff) WHERE a.staffId = '" + staffId + "' RETURN a";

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

    public boolean isExists(String staffId) throws CustomException {

        try {

            String queryString = "MATCH (a:StaffDeleted) WHERE a.staffId = '" + staffId + "' RETURN a";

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
     * Staff is exists by mobile number
     *
     * @param mobileNumber
     * @return is exist or not
     * @throws CustomException
     */
    @Override
    public boolean isExistsByMobileNumber(String mobileNumber) throws CustomException {

        try {

            String queryString = "MATCH (a:Staff {mobileNumber: '" + mobileNumber + "'} ) WHERE a:Staff RETURN a";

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
     * Staff is exists by email
     *
     * @param email
     * @return is exist or not
     * @throws CustomException
     */
    @Override
    public boolean isExistsByEmail(String email) throws CustomException {

        try {

            String queryString = "MATCH (a:Staff {email: '" + email + "'} ) WHERE a:Staff RETURN a";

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
     * Staff is exists by Id Number
     *
     * @param idNumber
     * @return is exist or not
     * @throws CustomException
     */
    @Override
    public boolean isExistsByIdNumber(String idNumber) throws CustomException {

        try {

            String queryString = "MATCH (a:Staff {idNumber: '" + idNumber + "'} ) WHERE a:Staff RETURN a";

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
     * Staff list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return Staff list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOStaff> list(int skip, int limit, List<DOPropertyFilter> filterData,
            ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        try {

            String label = "Staff";
            String queryString = "MATCH (a:" + label + ") ";

            String whereClause = "";
            if (filterData != null && filterData.size() > 0) {
                whereClause = FilterUtil.generateWhereClause("a", (ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " WHERE " + whereClause;
            }
            queryString = queryString + " RETURN a ";

            if (orderFields != null && orderFields.size() > 0) {
                String orderStr = String.join(",a.", orderFields);
                queryString = queryString + "ORDER BY a." + orderStr;
                if (isDescending) {
                    queryString += " DESC";
                }
            } else {
                queryString = queryString + "ORDER BY a.staffId";
                if (isDescending) {
                    queryString += " DESC";
                }
            }
            queryString = queryString + " SKIP " + skip + " LIMIT " + limit;

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOStaff> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        list.add(DAODataFillUtil.getStaff(vData));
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
     * Staff count
     *
     * @param filterData
     * @return Staff count
     * @throws CustomException
     */
    @Override
    public int count(List<DOPropertyFilter> filterData) throws CustomException {

        try {

            String whereClause = "";
            String label = "Staff";
            String queryString = "MATCH (a:" + label + ") ";
            if (filterData != null && filterData.size() > 0) {
                whereClause = FilterUtil.generateWhereClause("a", (ArrayList<DOPropertyFilter>) filterData);
            }

            if (!whereClause.isEmpty()) {
                queryString = queryString + " WHERE " + whereClause;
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
    public void setStatus(String staffId, String status) throws CustomException {
        try {
            long currentTime = Instant.now().getEpochSecond();

            String queryString = "MATCH (a:Staff {staffId:'" + staffId + "'}) SET a.status = '" + status + "', a.updatedAt = " + currentTime + " RETURN a";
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
    public String getStatus(String staffId) throws CustomException {
        try {
            String queryString = "MATCH (a:Staff) WHERE a.staffId = '" + staffId + "' RETURN a";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    String sellerStatus = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        sellerStatus = vData.get("status").asString();
                        break;
                    }
                    return sellerStatus;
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
