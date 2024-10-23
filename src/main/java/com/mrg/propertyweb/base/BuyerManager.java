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
import com.mrg.propertyweb.dataobject.DOBuyer;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public class BuyerManager implements IBuyerManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    IDbFactory dbFactory;
    IDAOFactory daoFactory;
    IDAOBuyer daoBuyer;

    /**
     * Constructor
     *
     * @param db
     * @since 1.0
     */
    public BuyerManager(IDbFactory db) {
        this.dbFactory = db;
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
        try {
            //dbs.startTrananaction();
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

            if (!mobileNumber.isEmpty()) {
                if (daoBuyer.isBuyerExistsByPhoneNumber(mobileNumber)) {
                    throw new AlreadyExistException("MobileNumber already exist. MobileNumber : " + mobileNumber);
                }
            }

            if (!email.isEmpty()) {
                if (!InputValidatorUtil.isValidEmail(email)) {
                    throw new InvalidInputException("Invalid Email. Email : " + email);
                }

                if (daoBuyer.isBuyerExistsByEmail(email)) {
                    throw new AlreadyExistException("Email already exist. Email : " + email);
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
        try {

            if (buyer == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", buyer.getId());
            buyer.setId(buyerId);

            if (!daoBuyer.isExistsById(buyerId)) {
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

            DOBuyer buyerResult = daoBuyer.get(buyer.getId());

            if (!buyerResult.getMobileNumber().equals(mobileNumber)) {
                if (daoBuyer.isBuyerExistsByPhoneNumber(mobileNumber)) {
                    throw new AlreadyExistException("MobileNumber already exist. MobileNumber : " + mobileNumber);
                }
            }

            if (!email.isEmpty()) {
                if (!InputValidatorUtil.isValidEmail(email)) {
                    throw new InvalidInputException("Invalid Email. Email : " + email);
                }

                if (!buyerResult.getEmail().equals(email)) {
                    if (daoBuyer.isBuyerExistsByEmail(email)) {
                        throw new AlreadyExistException("Email already exist. Email : " + email);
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
     * delete buyer
     *
     * @param buyerId
     * @return true/false deleted or not
     * @throws CustomException
     */
    @Override
    public boolean delete(String buyerId) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();
        try {

            buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", buyerId);

            if (!daoBuyer.isExistsById(buyerId)) {
                throw new DoesNotExistException("Buyer Id does not exist. Buyer Id : " + buyerId);
            }
            boolean result = daoBuyer.delete(buyerId);

            return result;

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
     * remove buyer
     *
     * @param buyerId
     * @return true/false removed or not
     * @throws CustomException
     */
    @Override
    public boolean remove(String buyerId) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();

        try {

            buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", buyerId);

            DOBuyer buyerResult = daoBuyer.getDeletedBuyer(buyerId);
            if (buyerResult == null) {
                throw new DoesNotExistException("Buyer Id does not exist. Buyer Id : " + buyerId);
            }

            boolean result = daoBuyer.remove(buyerId);

            return result;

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
     * @param deleted
     * @return buyer list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOBuyer> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending, boolean deleted) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();
        try {

            if (skip <= 0) {
                skip = 0;
            }
            if (limit <= 0) {
                limit = 20;
            }

            return daoBuyer.list(skip, limit, filterData, orderFields, isDescending, deleted);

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
     * @param deleted
     * @return buyer count
     * @throws CustomException
     */
    @Override
    public DOListCountResult count(List<DOPropertyFilter> filterData, boolean deleted) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {

            countResult.setCount(daoBuyer.count(filterData, deleted));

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
