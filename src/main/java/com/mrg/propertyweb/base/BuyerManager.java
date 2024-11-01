/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.base;

import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.mrg.propertyweb.dataaccess.Neo4jDbDAOFactory;
import com.mrg.propertyweb.util.InputValidatorUtil;
import com.mrg.propertyweb.dataaccess.IDAOFactory;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.service.IBuyerManager;
import com.mrg.propertyweb.dataaccess.IDAOBuyer;
import com.mrg.propertyweb.dataaccess.IDAODocument;
import com.mrg.propertyweb.dataobject.DOBuyer;
import com.mrg.propertyweb.dataobject.DOBuyerListItem;
import com.mrg.propertyweb.dataobject.DODocument;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.util.DataUtil;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public class BuyerManager implements IBuyerManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    IDAOFactory daoFactory;
    IDAOBuyer daoBuyer;

    /**
     * Constructor
     *
     * @param db
     * @since 1.0
     */
    public BuyerManager(IDbFactory db) {
        daoFactory = new Neo4jDbDAOFactory(db);
    }

    /**
     * Create Buyer
     *
     * @param buyer
     * @return buyer details
     * @throws CustomException
     */
    @Override
    public DOBuyer create(DOBuyer buyer) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();
        IDAODocument daoDocument = daoFactory.getDocumentDAO();
        try {
            if (buyer == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String fullName = InputValidatorUtil.validateStringProperty("Full Name", buyer.getFullName());
            buyer.setFullName(fullName);

            if (fullName.length() > 24) {
                throw new InvalidInputException("Invalid Full Name. maximum character limit : " + 24);
            }
            String mobileNumber = InputValidatorUtil.validateStringProperty("Mobile Number", buyer.getMobileNumber());
            buyer.setMobileNumber(mobileNumber);

            String whatsAppNumber = InputValidatorUtil.validateStringProperty("WhatsApp Number", buyer.getWhatsAppNumber());
            buyer.setWhatsAppNumber(whatsAppNumber);

            String email = InputValidatorUtil.validateStringProperty("Email", buyer.getEmail());
            buyer.setEmail(email);

            String address = InputValidatorUtil.validateStringProperty("Address", buyer.getAddress());
            buyer.setAddress(address);

            String city = InputValidatorUtil.validateStringProperty("City", buyer.getCity());
            buyer.setCity(city);

            String country = InputValidatorUtil.validateStringProperty("Country", buyer.getCountry());
            buyer.setCountry(country);

            if (daoBuyer.isBuyerExistsByMobileNumber(mobileNumber)) {
                throw new AlreadyExistException("MobileNumber already exist. MobileNumber : " + mobileNumber);
            }

            if (!InputValidatorUtil.isValidEmail(email)) {
                throw new InvalidInputException("Invalid Email. Email : " + email);
            }

            if (daoBuyer.isBuyerExistsByEmail(email)) {
                throw new AlreadyExistException("Email already exist. Email : " + email);
            }

            ArrayList<DODocument> documents = buyer.getDocuments();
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

            String buyerId = daoBuyer.create(buyer);

            DOBuyer buyerData = daoBuyer.get(buyerId);

            return buyerData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * Update Buyer
     *
     * @param buyer
     * @return buyer details
     * @throws CustomException
     */
    @Override
    public DOBuyer update(DOBuyer buyer) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();
        IDAODocument daoDocument = daoFactory.getDocumentDAO();
        try {

            if (buyer == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", buyer.getBuyerId());
            buyer.setBuyerId(buyerId);

            DOBuyer buyerResult = daoBuyer.get(buyerId);

            if (buyerResult == null) {
                throw new DoesNotExistException("Buyer does not exist. Buyer Id : " + buyerId);
            }

            String mobileNumber = InputValidatorUtil.fillDefaultPropertyValues(buyer.getMobileNumber());
            buyer.setMobileNumber(mobileNumber);

            String fullName = InputValidatorUtil.validateStringProperty("Full Name", buyer.getFullName());
            buyer.setFullName(fullName);

            if (fullName.length() > 24) {
                throw new InvalidInputException("Invalid Full Name. maximum character limit : " + 24);
            }

            String email = InputValidatorUtil.fillDefaultPropertyValues(buyer.getEmail());
            buyer.setEmail(email);

            if (!buyerResult.getMobileNumber().equals(mobileNumber)) {
                if (daoBuyer.isBuyerExistsByMobileNumber(mobileNumber)) {
                    throw new AlreadyExistException("MobileNumber already exist. MobileNumber : " + mobileNumber);
                }
            }

            if (!buyerResult.getEmail().equals(email)) {
                if (!InputValidatorUtil.isValidEmail(email)) {
                    throw new InvalidInputException("Invalid Email. Email : " + email);
                }

                if (daoBuyer.isBuyerExistsByEmail(email)) {
                    throw new AlreadyExistException("Email already exist. Email : " + email);
                }
            }

            ArrayList<DODocument> documents = buyer.getDocuments();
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

            daoBuyer.update(buyer);
            DOBuyer buyerData = daoBuyer.get(buyerId);

            return buyerData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get Buyer details
     *
     * @param buyerId
     * @return buyer details
     * @throws CustomException
     */
    @Override
    public DOBuyer get(String buyerId) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();
        try {

            buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", buyerId);

            if (!daoBuyer.isExistsById(buyerId)) {
                throw new DoesNotExistException("Buyer Id does not exist. Buyer Id : " + buyerId);
            }
            return daoBuyer.get(buyerId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * activate Buyer
     *
     * @param buyerId
     * @return buyer details
     * @throws CustomException
     */
    @Override
    public DOBuyer activate(String buyerId) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();
        try {

            buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", buyerId);

            DOBuyer buyerResult = daoBuyer.get(buyerId);

            if (buyerResult == null) {
                throw new DoesNotExistException("Buyer does not exist. Buyer Id : " + buyerId);
            }
            if (buyerResult.getStatus().equals(DataUtil.STATUS_ACTIVE)) {
                throw new AlreadyExistException("Buyer is already active. Buyer Id : " + buyerId);
            }
            if (buyerResult.getStatus().equals(DataUtil.STATUS_DELETED)) {
                throw new DoesNotExistException("Buyer is already deleted. Buyer Id : " + buyerId);
            }

            daoBuyer.activate(buyerId);

            return daoBuyer.get(buyerId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * deactivate Buyer
     *
     * @param buyerId
     * @return buyer details
     * @throws CustomException
     */
    @Override
    public DOBuyer deactivate(String buyerId) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();
        try {

            buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", buyerId);

            DOBuyer buyerResult = daoBuyer.get(buyerId);

            if (buyerResult == null) {
                throw new DoesNotExistException("Buyer does not exist. Buyer Id : " + buyerId);
            }
            if (buyerResult.getStatus().equals(DataUtil.STATUS_INACTIVE)) {
                throw new AlreadyExistException("Buyer is already inactive. Buyer Id : " + buyerId);
            }
            if (buyerResult.getStatus().equals(DataUtil.STATUS_DELETED)) {
                throw new DoesNotExistException("Buyer is already deleted. Buyer Id : " + buyerId);
            }

            daoBuyer.deactivate(buyerId);

            return daoBuyer.get(buyerId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * delete buyer
     *
     * @param buyerId
     * @throws CustomException
     */
    @Override
    public void delete(String buyerId) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();
        try {

            buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", buyerId);

            if (!daoBuyer.isExistsById(buyerId)) {
                throw new DoesNotExistException("Buyer Id does not exist. Buyer Id : " + buyerId);
            }
            daoBuyer.delete(buyerId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get buyer list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return buyer list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOBuyerListItem> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();
        try {

            if (skip <= 0) {
                skip = 0;
            }
            if (limit <= 0) {
                limit = 20;
            }

            return daoBuyer.list(skip, limit, filterData, orderFields, isDescending);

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
     * get buyer count
     *
     * @param filterData
     * @return buyer count
     * @throws CustomException
     */
    @Override
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {

            countResult.setCount(daoBuyer.count(filterData));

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
