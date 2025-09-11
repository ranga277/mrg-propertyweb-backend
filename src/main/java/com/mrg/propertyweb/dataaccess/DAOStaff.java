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
import com.mrg.propertyweb.dataobject.DOFieldOfficer;
import com.mrg.propertyweb.dataobject.DOStaff;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.filters.FilterUtil;
import com.mrg.propertyweb.util.DataUtil;
import com.mrg.propertyweb.util.JsonUtil;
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
            String allocateAreasSearchStr = JsonUtil.getAllocateAreasSearch(staff.getAllocateAreas().toString());

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("staffId", id);
            params.put("agentId", id);
            params.put("salutation", staff.getSalutation());
            params.put("fullName", staff.getFullName());
            params.put("emails", gson.toJson(staff.getEmails()));
            params.put("mobileNumber", staff.getMobileNumber());
            params.put("sameAsMobile", staff.isSameAsMobile());
            params.put("whatsAppNumber", staff.getWhatsAppNumber());
            params.put("otherContactNumbers", gson.toJson(staff.getOtherContactNumbers()));
            params.put("address", staff.getAddress());
            params.put("propertyClass", staff.getPropertyClass());
            params.put("categories", staff.getCategories());
            params.put("transactionType", staff.getTransactionType());
            params.put("idNumber", staff.getIdNumber());
            params.put("idType", staff.getIdType());
            params.put("type", staff.getType());
            params.put("priceRangeMin", staff.getPriceRangeMin());
            params.put("priceRangeMax", staff.getPriceRangeMax());
            params.put("wholeCountry", staff.isWholeCountry());
            params.put("allocateAreas", gson.toJson(staff.getAllocateAreas()));
            params.put("allocateAreasSearch", allocateAreasSearchStr);
            params.put("staff", true);
            params.put("fieldOfficer", staff.isFieldOfficer());
            params.put("status", DataUtil.STATUS_REGISTERED);
            params.put("createdAt", currentTime);

            String queryStr = "";

            if (staff.getType().equals(DataUtil.STAFF_TYPE_BDE)) {
                queryStr = "CREATE (a:Staff:Agent {"
                        + "staffId:$staffId,"
                        + "agentId:$agentId,"
                        + "salutation:$salutation,"
                        + "fullName:$fullName,"
                        + "emails:$emails,"
                        + "mobileNumber:$mobileNumber,"
                        + "sameAsMobile:$sameAsMobile,"
                        + "whatsAppNumber:$whatsAppNumber,"
                        + "otherContactNumbers:$otherContactNumbers,"
                        + "address:$address,"
                        + "idNumber:$idNumber,"
                        + "idType:$idType,"
                        + "propertyClass:$propertyClass,"
                        + "categories:$categories,"
                        + "transactionType:$transactionType,"
                        + "status:$status,"
                        + "priceRangeMin:$priceRangeMin,"
                        + "priceRangeMax:$priceRangeMax,"
                        + "allocateAreas:$allocateAreas,"
                        + "wholeCountry:$wholeCountry,"
                        + "allocateAreasSearch:$allocateAreasSearch,"
                        + "type:$type,"
                        + "staff:$staff,"
                        + "fieldOfficer:$fieldOfficer,"
                        + "status:$status,"
                        + "createdAt : $createdAt,"
                        + "updatedAt : 0} ) RETURN a";
            } else {
                queryStr = "CREATE (a:Staff {"
                        + "staffId:$staffId,"
                        + "salutation:$salutation,"
                        + "fullName:$fullName,"
                        + "emails:$emails,"
                        + "mobileNumber:$mobileNumber,"
                        + "sameAsMobile:$sameAsMobile,"
                        + "whatsAppNumber:$whatsAppNumber,"
                        + "otherContactNumbers:$otherContactNumbers,"
                        + "address:$address,"
                        + "idNumber:$idNumber,"
                        + "idType:$idType,"
                        + "propertyClass:$propertyClass,"
                        + "categories:$categories,"
                        + "transactionType:$transactionType,"
                        + "type:$type,"
                        + "status:$status,"
                        + "priceRangeMin:$priceRangeMin,"
                        + "priceRangeMax:$priceRangeMax,"
                        + "wholeCountry:$wholeCountry,"
                        + "allocateAreas:$allocateAreas,"
                        + "allocateAreasSearch:$allocateAreasSearch,"
                        + "fieldOfficer:$fieldOfficer,"
                        + "createdAt : $createdAt,"
                        + "updatedAt : 0} ) RETURN a";
            }

            String queryString = queryStr;

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });

//                for (DOLocation allocateArea : staff.getAllocateAreas()) {
//                    String allocateAreaId = UUID.randomUUID().toString();
//                    String sqlAllocateArea = "MATCH (a:Staff {staffId: '" + id + "'}) CREATE (a)-[:" + DAOCommonDataUtil.R_ALLOCATE_AREA + "]->(z:AllocateArea  {allocateAreaId:'" + allocateAreaId + "', longitude:" + allocateArea.getLongitude() + ", latitude:" + allocateArea.getLatitude()
//                            + ", radius:" + allocateArea.getRadius() + ",cities:" + gson.toJson(allocateArea.getCities()) + "} )";
//                    session.executeWrite(tx -> {
//                        tx.run(sqlAllocateArea);
//                        return null;
//                    });
//                }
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
            String allocateAreasSearchStr = JsonUtil.getAllocateAreasSearch(staff.getAllocateAreas().toString());

            Map<String, Object> params = new HashMap<>();
            params.put("staffId", staff.getStaffId());
            params.put("salutation", staff.getSalutation());
            params.put("fullName", staff.getFullName());
            params.put("emails", gson.toJson(staff.getEmails()));
            params.put("mobileNumber", staff.getMobileNumber());
            params.put("sameAsMobile", staff.isSameAsMobile());
            params.put("whatsAppNumber", staff.getWhatsAppNumber());
            params.put("otherContactNumbers", gson.toJson(staff.getOtherContactNumbers()));
            params.put("address", staff.getAddress());
            params.put("propertyClass", staff.getPropertyClass());
            params.put("categories", staff.getCategories());
            params.put("transactionType", staff.getTransactionType());
            params.put("idNumber", staff.getIdNumber());
            params.put("idType", staff.getIdType());
            params.put("type", staff.getType());
            params.put("priceRangeMin", staff.getPriceRangeMin());
            params.put("priceRangeMax", staff.getPriceRangeMax());
            params.put("wholeCountry", staff.isWholeCountry());
            params.put("allocateAreas", gson.toJson(staff.getAllocateAreas()));
            params.put("allocateAreasSearch", allocateAreasSearchStr);
            params.put("type", staff.getType());
            params.put("fieldOfficer", staff.isFieldOfficer());
            params.put("updatedAt", currentTime);

            String queryString = "MATCH (a:Staff {staffId:$staffId}) SET "
                    + "a.fullName = $fullName,"
                    + "a.mobileNumber = $mobileNumber,"
                    + "a.emails = $emails,"
                    + "a.whatsAppNumber= $whatsAppNumber,"
                    + "a.sameAsMobile= $sameAsMobile,"
                    + "a.otherContactNumbers= $otherContactNumbers,"
                    + "a.idNumber = $idNumber,"
                    + "a.idType = $idType,"
                    + "a.address = $address,"
                    + "a.propertyClass = $propertyClass,"
                    + "a.categories = $categories,"
                    + "a.transactionType = $transactionType,"
                    + "a.priceRangeMin = $priceRangeMin,"
                    + "a.priceRangeMax = $priceRangeMax,"
                    + "a.wholeCountry = $wholeCountry,"
                    + "a.allocateAreas = $allocateAreas,"
                    + "a.allocateAreasSearch = $allocateAreasSearch,"
                    + "a.type = $type,"
                    + "a.fieldOfficer = $fieldOfficer,"
                    + "a.updatedAt = $updatedAt"
                    + " RETURN a";

            try (Session session = dbFactory.getSession()) {

                String deleteQString = "MATCH (s:Staff {staffId:'" + staff.getStaffId() + "'})"
                        + " OPTIONAL MATCH (s) -[r:" + DAOCommonDataUtil.R_DOCUMENT + "]-(d:Document)"
                        + " DELETE r";

                session.executeWrite(tx -> {
                    tx.run(deleteQString);
                    return null;
                });

                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });

//                for (DOLocation allocateArea : staff.getAllocateAreas()) {
//                    String allocateAreaId = UUID.randomUUID().toString();
//                    String sqlAllocateArea = "MATCH (a:Staff {staffId: '" + staff.getStaffId() + "'}) CREATE (a)-[:" + DAOCommonDataUtil.R_ALLOCATE_AREA + "]->(z:AllocateArea  {allocateAreaId:'" + allocateAreaId + "', longitude:" + allocateArea.getLongitude() + ", latitude:" + allocateArea.getLatitude()
//                            + ", radius:" + allocateArea.getRadius() + ",cities:" + gson.toJson(allocateArea.getCities()) + "} )";
//                    session.executeWrite(tx -> {
//                        tx.run(sqlAllocateArea);
//                        return null;
//                    });
//                }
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
            String queryString = "MATCH (a:Staff) WHERE a.staffId = '" + staffId + "' OPTIONAL MATCH (c:Account) WHERE c.accountId = a.staffId RETURN a,c";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOStaff staff = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        org.neo4j.driver.Record record = result.next();
                        Value vData = record.get("a");
                        Value vAccount = record.get("c");
                        staff = DAODataFillUtil.getStaff(vData, false);
                        if (!vAccount.isNull()) {
                            staff.setHasAccount(true);
                        }
                        break;
                    }

                    if (staff != null) {
//                        String queryString2 = "MATCH (a:Staff {staffId: '" + staffId + "'}) -[:" + DAOCommonDataUtil.R_ALLOCATE_AREA + "]-(z:AllocateArea) RETURN z";
//                        Result result2 = (Result) tx.run(queryString2);
//                        while (result2.hasNext()) {
//                            Value vData2 = result2.next().fields().get(0).value();
//                            staff.getAllocateAreas().add(DAODataFillUtil.getLocation(vData2));
//                        }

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
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause("a", (ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " WHERE " + whereClause;
            }
            queryString = queryString + " OPTIONAL MATCH (c:Account) WHERE c.accountId = a.staffId RETURN a,c ";

            if (orderFields != null && !orderFields.isEmpty()) {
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
                        org.neo4j.driver.Record record = result.next();
                        Value vData = record.get("a");
                        Value vAccount = record.get("c");
                        DOStaff staff = DAODataFillUtil.getStaff(vData, true);
                        if (!vAccount.isNull()) {
                            staff.setHasAccount(true);
                        }
                        list.add(staff);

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
            if (filterData != null && !filterData.isEmpty()) {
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

    @Override
    public ArrayList<DOFieldOfficer> fieldOfficerList() throws CustomException {
        try {

            try (Session session = dbFactory.getSession()) {
                ArrayList<DOFieldOfficer> list = new ArrayList<>();
                final String sqlStaff = "MATCH (s:Staff) where s.fieldOfficer = true and s.type <> 'BDE' RETURN s ORDER BY s.createdAt";
                final String sqlAgent = "MATCH (a:Agent) where a.fieldOfficer = true RETURN a ORDER BY a.createdAt";
                return session.executeRead(tx -> {
                    Result resultStaff = (Result) tx.run(sqlStaff);
                    Result resultAgent = (Result) tx.run(sqlAgent);
                    while (resultStaff.hasNext()) {
                        org.neo4j.driver.Record record = resultStaff.next();
                        Value vDataStaff = record.get("s");
                        DOFieldOfficer fo = new DOFieldOfficer();
                        fo.setId(DAODataFillUtil.getAsString(vDataStaff.get("staffId")));
                        fo.setFullName(DAODataFillUtil.getAsString(vDataStaff.get("fullName")));
                        fo.setMobileNumber(DAODataFillUtil.getAsString(vDataStaff.get("mobileNumber")));
                        fo.setSalutation(DAODataFillUtil.getAsString(vDataStaff.get("salutation")));  
                        fo.setEmails(DAODataFillUtil.getAsJsonArray(vDataStaff.get("emails")));
                        fo.setOfficerType("Staff");
                        list.add(fo);
                    }
                    while (resultAgent.hasNext()) {
                        org.neo4j.driver.Record record = resultAgent.next();
                        Value vDataAgent = record.get("a");
                        DOFieldOfficer fo = new DOFieldOfficer();
                        fo.setId(DAODataFillUtil.getAsString(vDataAgent.get("agentId")));
                        fo.setFullName(DAODataFillUtil.getAsString(vDataAgent.get("fullName")));
                        fo.setMobileNumber(DAODataFillUtil.getAsString(vDataAgent.get("mobileNumber")));
                        fo.setSalutation(DAODataFillUtil.getAsString(vDataAgent.get("salutation")));
                        fo.setEmails(DAODataFillUtil.getAsJsonArray(vDataAgent.get("emails")));
                        fo.setOfficerType("Agent");
                        list.add(fo);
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
