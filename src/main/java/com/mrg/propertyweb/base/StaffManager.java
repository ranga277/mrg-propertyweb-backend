/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.base;

import com.mrg.propertyweb.dataaccess.IDAODocument;
import com.mrg.propertyweb.dataaccess.IDAOStaff;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.mrg.propertyweb.dataaccess.Neo4jDbDAOFactory;
import com.mrg.propertyweb.util.InputValidatorUtil;
import com.mrg.propertyweb.dataaccess.IDAOFactory;
import com.mrg.propertyweb.dataobject.DODocument;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.service.IStaffManager;
import com.mrg.propertyweb.dataobject.DOStaff;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.dataobject.DOLocation;
import com.mrg.propertyweb.util.DataUtil;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public class StaffManager implements IStaffManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    IDbFactory dbFactory;
    IDAOFactory daoFactory;
    IDAOStaff daoStaff;

    /**
     * Constructor
     *
     * @param db
     * @since 1.0
     */
    public StaffManager(IDbFactory db) {
        this.dbFactory = db;
        daoFactory = new Neo4jDbDAOFactory(db);
    }

    /**
     * Create Staff
     *
     * @param staff
     * @return staff details
     * @throws CustomException
     */
    @Override
    public DOStaff create(DOStaff staff) throws CustomException {
        daoStaff = daoFactory.getStaffDAO();
        IDAODocument daoDocument = daoFactory.getDocumentDAO();
        try {
            //dbs.startTrananaction();
            if (staff == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String fullName = InputValidatorUtil.validateStringProperty("Full Name", staff.getFullName());
            staff.setFullName(fullName);

            String mobileNumber = InputValidatorUtil.validateStringProperty("Mobile Number", staff.getMobileNumber());
            staff.setMobileNumber(mobileNumber);

            String whatsAppNumber = InputValidatorUtil.validateStringProperty("WhatsApp Number", staff.getWhatsAppNumber());
            staff.setWhatsAppNumber(whatsAppNumber);

            String email = InputValidatorUtil.validateStringProperty("Email", staff.getEmail());
            staff.setEmail(email);

            String address = InputValidatorUtil.validateStringProperty("Address", staff.getAddress());
            staff.setAddress(address);

            String idNumber = InputValidatorUtil.validateStringProperty("Id Number", staff.getIdNumber());
            staff.setIdNumber(idNumber);

            String propertyClass = InputValidatorUtil.validateStringProperty("Property Class", staff.getPropertyClass()).toUpperCase();
            staff.setPropertyClass(propertyClass);

            String transactionType = InputValidatorUtil.validateStringProperty("Transaction Type", staff.getTransactionType()).toUpperCase();
            staff.setTransactionType(transactionType);

            if (!propertyClass.equals(DataUtil.PROPERTY_CLASS_APARTMENT) && !propertyClass.equals(DataUtil.PROPERTY_CLASS_LAND) && !propertyClass.equals(DataUtil.PROPERTY_CLASS_HOUSE) && !propertyClass.equals(DataUtil.PROPERTY_CLASS_COMMERCIAL_PROPERTY)) {
                throw new InvalidInputException("Invalid Property Class.");
            }

            if (!transactionType.equals(DataUtil.TRANSACTION_TYPE_SELL) && !transactionType.equals(DataUtil.TRANSACTION_TYPE_RENT) && !transactionType.equals(DataUtil.TRANSACTION_TYPE_BOTH)) {
                throw new InvalidInputException("Invalid Transaction Type.");
            }

            if (daoStaff.isExistsByMobileNumber(mobileNumber)) {
                throw new AlreadyExistException("MobileNumber already exist. MobileNumber : " + mobileNumber);
            }

            if (!InputValidatorUtil.isValidEmail(email)) {
                throw new InvalidInputException("Invalid Email. Email : " + email);
            }

            if (daoStaff.isExistsByEmail(email)) {
                throw new AlreadyExistException("Email already exist. Email : " + email);
            }

            if (daoStaff.isExistsByIdNumber(idNumber)) {
                throw new AlreadyExistException("Id Number already exist. Id Number : " + idNumber);
            }

            ArrayList<DOLocation> allocateAreas = staff.getAllocateAreas();

            if (allocateAreas == null || allocateAreas.isEmpty()) {
                throw new InvalidInputException("Invalid input data. Allocated Areas are Empty.");
            }

            ArrayList<DODocument> documents = staff.getDocuments();
            if (documents == null || documents.isEmpty()) {
                throw new InvalidInputException("Invalid input data. document ids are Empty.");
            } else {
                for (DODocument document : documents) {
                    String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getDocumentId());
                    document.setDocumentId(documentId);

                    if (!daoDocument.isExistsById(documentId)) {
                        throw new DoesNotExistException("Document Id does not exist. Document Id : " + documentId);
                    }
                }
            }

            String staffId = daoStaff.create(staff);

            DOStaff staffData = daoStaff.get(staffId);

            return staffData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * Update Staff
     *
     * @param staff
     * @return staff details
     * @throws CustomException
     */
    @Override
    public DOStaff update(DOStaff staff) throws CustomException {

        daoStaff = daoFactory.getStaffDAO();
        IDAODocument daoDocument = daoFactory.getDocumentDAO();
        try {

            if (staff == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String staffId = InputValidatorUtil.validateStringProperty("Staff Id", staff.getStaffId());
            staff.setStaffId(staffId);

            DOStaff staffResult = daoStaff.get(staffId);

            if (staffResult == null) {
                throw new DoesNotExistException("Staff does not exist. Staff Id : " + staffId);
            }

            String mobileNumber = InputValidatorUtil.fillDefaultPropertyValues(staff.getMobileNumber());
            staff.setMobileNumber(mobileNumber);

            String fullName = InputValidatorUtil.validateStringProperty("Full Name", staff.getFullName());
            staff.setFullName(fullName);

            String email = InputValidatorUtil.fillDefaultPropertyValues(staff.getEmail());
            staff.setEmail(email);
            
             String type = InputValidatorUtil.fillDefaultPropertyValues(staff.getType());
            staff.setType(type);

            String idNumber = InputValidatorUtil.validateStringProperty("Id Number", staff.getIdNumber());
            staff.setIdNumber(idNumber);

            String propertyClass = InputValidatorUtil.validateStringProperty("Property Class", staff.getPropertyClass()).toUpperCase();
            staff.setPropertyClass(propertyClass);

            String transactionType = InputValidatorUtil.validateStringProperty("Transaction Type", staff.getTransactionType()).toUpperCase();
            staff.setTransactionType(transactionType);

            if (!propertyClass.equals(DataUtil.PROPERTY_CLASS_APARTMENT) && !propertyClass.equals(DataUtil.PROPERTY_CLASS_LAND) && !propertyClass.equals(DataUtil.PROPERTY_CLASS_HOUSE) && !propertyClass.equals(DataUtil.PROPERTY_CLASS_COMMERCIAL_PROPERTY)) {
                throw new InvalidInputException("Invalid Property Class.");
            }

            if (!transactionType.equals(DataUtil.TRANSACTION_TYPE_SELL) && !transactionType.equals(DataUtil.TRANSACTION_TYPE_RENT) && !transactionType.equals(DataUtil.TRANSACTION_TYPE_BOTH)) {
                throw new InvalidInputException("Invalid Transaction Type.");
            }

            if (!staffResult.getMobileNumber().equals(mobileNumber)) {
                if (daoStaff.isExistsByMobileNumber(mobileNumber)) {
                    throw new AlreadyExistException("MobileNumber already exist. MobileNumber : " + mobileNumber);
                }
            }

            if (!staffResult.getEmail().equals(email)) {
                if (!InputValidatorUtil.isValidEmail(email)) {
                    throw new InvalidInputException("Invalid Email. Email : " + email);
                }

                if (daoStaff.isExistsByEmail(email)) {
                    throw new AlreadyExistException("Email already exist. Email : " + email);
                }
            }

            if (!staffResult.getIdNumber().equals(idNumber)) {
                if (daoStaff.isExistsByIdNumber(idNumber)) {
                    throw new AlreadyExistException("Id Number already exist. Id Number : " + idNumber);
                }
            }

            ArrayList<DOLocation> allocateAreas = staff.getAllocateAreas();

            if (allocateAreas == null || allocateAreas.isEmpty()) {
                throw new InvalidInputException("Invalid input data. Allocated Areas are Empty.");
            }

            ArrayList<DODocument> documents = staff.getDocuments();
            if (documents == null || documents.isEmpty()) {
                throw new InvalidInputException("Invalid input data. document ids are Empty.");
            } else {
                for (DODocument document : documents) {
                    String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getDocumentId());
                    document.setDocumentId(documentId);

                    if (!daoDocument.isExistsById(documentId)) {
                        throw new DoesNotExistException("Document Id does not exist. Document Id : " + documentId);
                    }
                }
            }

            daoStaff.update(staff);
            DOStaff staffData = daoStaff.get(staffId);

            return staffData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get Staff details
     *
     * @param staffId
     * @return staff details
     * @throws CustomException
     */
    @Override
    public DOStaff get(String staffId) throws CustomException {

        daoStaff = daoFactory.getStaffDAO();
        try {

            staffId = InputValidatorUtil.validateStringProperty("Staff Id", staffId);

            if (!daoStaff.isExistsById(staffId)) {
                throw new DoesNotExistException("Staff Id does not exist. Staff Id : " + staffId);
            }
            return daoStaff.get(staffId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * activate Staff
     *
     * @param staffId
     * @return staff details
     * @throws CustomException
     */
    @Override
    public DOStaff activate(String staffId) throws CustomException {

        daoStaff = daoFactory.getStaffDAO();
        try {

            staffId = InputValidatorUtil.validateStringProperty("Staff Id", staffId);

            DOStaff staffResult = daoStaff.get(staffId);

            if (staffResult == null) {
                throw new DoesNotExistException("Staff does not exist. Staff Id : " + staffId);
            }
            if (staffResult.getStatus().equals(DataUtil.STATUS_ACTIVE)) {
                throw new AlreadyExistException("Staff is already active. Staff Id : " + staffId);
            }
            if (staffResult.getStatus().equals(DataUtil.STATUS_DELETED)) {
                throw new DoesNotExistException("Staff is already deleted. Staff Id : " + staffId);
            }

            daoStaff.activate(staffId);

            return daoStaff.get(staffId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * deactivate Staff
     *
     * @param staffId
     * @return staff details
     * @throws CustomException
     */
    @Override
    public DOStaff deactivate(String staffId) throws CustomException {

        daoStaff = daoFactory.getStaffDAO();
        try {

            staffId = InputValidatorUtil.validateStringProperty("Staff Id", staffId);

            DOStaff staffResult = daoStaff.get(staffId);

            if (staffResult == null) {
                throw new DoesNotExistException("Staff does not exist. Staff Id : " + staffId);
            }
            if (staffResult.getStatus().equals(DataUtil.STATUS_INACTIVE)) {
                throw new AlreadyExistException("Staff is already inactive. Staff Id : " + staffId);
            }
            if (staffResult.getStatus().equals(DataUtil.STATUS_DELETED)) {
                throw new DoesNotExistException("Staff is already deleted. Staff Id : " + staffId);
            }

            daoStaff.deactivate(staffId);

            return daoStaff.get(staffId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * delete staff
     *
     * @param staffId
     * @throws CustomException
     */
    @Override
    public void delete(String staffId) throws CustomException {

        daoStaff = daoFactory.getStaffDAO();
        try {

            staffId = InputValidatorUtil.validateStringProperty("Staff Id", staffId);

            if (!daoStaff.isExistsById(staffId)) {
                throw new DoesNotExistException("Staff Id does not exist. Staff Id : " + staffId);
            }
            daoStaff.delete(staffId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get staff list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return staff list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOStaff> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        daoStaff = daoFactory.getStaffDAO();
        try {

            if (skip <= 0) {
                skip = 0;
            }
            if (limit <= 0) {
                limit = 20;
            }

            return daoStaff.list(skip, limit, filterData, orderFields, isDescending);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     *
     * get staff count
     *
     * @param filterData
     * @return staff count
     * @throws CustomException
     */
    @Override
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException {

        daoStaff = daoFactory.getStaffDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {

            countResult.setCount(daoStaff.count(filterData));

            return countResult;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

}
