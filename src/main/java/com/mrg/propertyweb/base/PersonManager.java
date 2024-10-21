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
import com.mrg.propertyweb.service.IPersonManager;
import com.mrg.propertyweb.dataaccess.IDAOPerson;
import com.mrg.propertyweb.dataobject.DOPerson;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public class PersonManager implements IPersonManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    IDbFactory dbFactory;
    IDAOFactory daoFactory;
    IDAOPerson daoPerson;

    /**
     * Constructor
     *
     * @param db
     * @since 1.0
     */
    public PersonManager(IDbFactory db) {
        this.dbFactory = db;
        daoFactory = new Neo4jDbDAOFactory(db);
    }

    /**
     * Create Person
     *
     * @param person
     * @return person details
     * @throws CustomException
     */
    @Override
    public DOPerson create(DOPerson person) throws CustomException {
        daoPerson = daoFactory.getPersonDAO();
        try {
            //dbs.startTrananaction();
            if (person == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String type = InputValidatorUtil.validateStringProperty("Type", person.getType().toUpperCase());
            person.setType(type);

            switch (type) {
                case "STAFF":
                    break;
                case "AGENT":
                default:
                    throw new InvalidInputException("Invalid person type . type : " + type);

            }

            String phoneNumber = InputValidatorUtil.fillDefaultPropertyValues(person.getPhoneNumber());
            person.setPhoneNumber(phoneNumber);

            String fullName = InputValidatorUtil.validateStringProperty("Full Name", person.getFullName());
            person.setFullName(fullName);

            if (fullName.length() > 24) {
                throw new InvalidInputException("Invalid Full Name. maximum character limit : " + 24);
            }

            String email = InputValidatorUtil.fillDefaultPropertyValues(person.getEmail());
            person.setEmail(email);

            if (!phoneNumber.isEmpty()) {
                if (daoPerson.isPersonExistsByPhoneNumber(phoneNumber)) {
                    throw new AlreadyExistException("PhoneNumber already exist. PhoneNumber : " + phoneNumber);
                }
            }

            if (!email.isEmpty()) {
                if (!InputValidatorUtil.isValidEmail(email)) {
                    throw new InvalidInputException("Invalid Email. Email : " + email);
                }

                if (daoPerson.isPersonExistsByEmail(email)) {
                    throw new AlreadyExistException("Email already exist. Email : " + email);
                }

            }

            String personId = daoPerson.create(person);

            DOPerson personData = daoPerson.get(personId);

            return personData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        } 
    }

    /**
     * Update Person
     *
     * @param person
     * @return person details
     * @throws CustomException
     */
    @Override
    public DOPerson update(DOPerson person) throws CustomException {
        
        daoPerson = daoFactory.getPersonDAO();
        try {

            if (person == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String personId = InputValidatorUtil.validateStringProperty("Person Id", person.getPersonId());
            person.setPersonId(personId);

            if (!daoPerson.isExistsById(person.getPersonId())) {
                throw new DoesNotExistException("Person does not exist. Person Id : " + person.getPersonId());
            }

            String phoneNumber = InputValidatorUtil.validateStringProperty("PhoneNumber", person.getPhoneNumber());
            person.setPhoneNumber(phoneNumber);

            String fullName = InputValidatorUtil.validateStringProperty("Full Name", person.getFullName());
            person.setFullName(fullName);

            if (fullName.length() > 24) {
                throw new InvalidInputException("Invalid Full Name. maximum character limit : " + 24);
            }

            String email = InputValidatorUtil.fillDefaultPropertyValues(person.getEmail());
            person.setEmail(email);

            DOPerson personResult = daoPerson.get(person.getPersonId());

            if (!personResult.getPhoneNumber().equals(phoneNumber)) {
                if (daoPerson.isPersonExistsByPhoneNumber(phoneNumber)) {
                    throw new AlreadyExistException("PhoneNumber already exist. PhoneNumber : " + phoneNumber);
                }
            }

            if (!email.isEmpty()) {
                if (!InputValidatorUtil.isValidEmail(email)) {
                    throw new InvalidInputException("Invalid Email. Email : " + email);
                }

                if (!personResult.getEmail().equals(email)) {
                    if (daoPerson.isPersonExistsByEmail(email)) {
                        throw new AlreadyExistException("Email already exist. Email : " + email);
                    }
                }

            }

            daoPerson.update(person);
            DOPerson personData = daoPerson.get(personId);

            return personData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        } 
    }

    /**
     * get Person details
     *
     * @param personId
     * @return person details
     * @throws CustomException
     */
    @Override
    public DOPerson get(String personId) throws CustomException {

        daoPerson = daoFactory.getPersonDAO();
        try {

            personId = InputValidatorUtil.validateStringProperty("Person Id", personId);

            if (!daoPerson.isExistsById(personId)) {
                throw new DoesNotExistException("Person Id does not exist. Person Id : " + personId);
            }
            return daoPerson.get(personId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * delete person
     *
     * @param personId
     * @return true/false deleted or not
     * @throws CustomException
     */
    @Override
    public boolean delete(String personId) throws CustomException {
        
        daoPerson = daoFactory.getPersonDAO();
        try {

            personId = InputValidatorUtil.validateStringProperty("Person Id", personId);

            if (!daoPerson.isExistsById(personId)) {
                throw new DoesNotExistException("Person Id does not exist. Person Id : " + personId);
            }
            boolean result = daoPerson.delete(personId);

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
     * remove person
     *
     * @param personId
     * @return true/false removed or not
     * @throws CustomException
     */
    @Override
    public boolean remove(String personId) throws CustomException {
        
        daoPerson = daoFactory.getPersonDAO();

        try {

            personId = InputValidatorUtil.validateStringProperty("Person Id", personId);

            DOPerson personResult = daoPerson.getDeletedPerson(personId);
            if (personResult == null) {
                throw new DoesNotExistException("Person Id does not exist. Person Id : " + personId);
            }

            boolean result = daoPerson.remove(personId);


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
     * get person list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @param deleted
     * @return person list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOPerson> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending, boolean deleted) throws CustomException {
        
        daoPerson = daoFactory.getPersonDAO();
        try {

            if (skip <= 0) {
                skip = 0;
            }
            if (limit <= 0) {
                limit = 20;
            }

            return daoPerson.list(skip, limit, filterData, orderFields, isDescending, deleted);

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
     * get person count
     *
     * @param filterData
     * @param deleted
     * @return person count
     * @throws CustomException
     */
    @Override
    public DOListCountResult count(List<DOPropertyFilter> filterData, boolean deleted) throws CustomException {
        
        daoPerson = daoFactory.getPersonDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {

            countResult.setCount(daoPerson.count(filterData, deleted));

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
