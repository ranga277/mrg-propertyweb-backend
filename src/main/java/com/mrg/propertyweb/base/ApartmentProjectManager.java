/*
 * To change this license header, choose License Headers in ApartmentProject Properties.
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
import com.mrg.propertyweb.service.IApartmentProjectManager;
import com.mrg.propertyweb.dataobject.DOApartmentProject;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import java.util.ArrayList;
import java.util.List;
import com.mrg.propertyweb.dataaccess.IDAOApartmentProject;
import com.mrg.propertyweb.dataobject.DOApartmentProjectListItem;

/**
 *
 * @author Suranga
 */
public class ApartmentProjectManager implements IApartmentProjectManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    IDAOFactory daoFactory;
    IDAOApartmentProject daoApartmentProject;

    /**
     * Constructor
     *
     * @param db
     * @since 1.0
     */
    public ApartmentProjectManager(IDbFactory db) {
        daoFactory = new Neo4jDbDAOFactory(db);
    }

    /**
     * Create ApartmentProject
     *
     * @param project
     * @return property details
     * @throws CustomException
     */
    @Override
    public DOApartmentProject create(DOApartmentProject project) throws CustomException {
        daoApartmentProject = daoFactory.getApartmentProjectDAO();
        try {
            if (project == null) {
                throw new InvalidInputException("Invalid input data");
            }
            project.setType("APARTMENT_PROJECT");

            String name = InputValidatorUtil.validateStringProperty("Name", project.getName());
            project.setName(name);

            String addressTown = InputValidatorUtil.fillDefaultPropertyValues(project.getAddressTown());
            project.setAddressTown(addressTown);

            String additionalNotes = InputValidatorUtil.fillDefaultPropertyValues(project.getAdditionalNotes());
            project.setAdditionalNotes(additionalNotes);

            String pid = daoApartmentProject.create(project);

            DOApartmentProject propertyData = daoApartmentProject.get(pid);

            return propertyData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * Update ApartmentProject
     *
     * @param project
     * @return property details
     * @throws CustomException
     */
    @Override
    public DOApartmentProject update(DOApartmentProject project) throws CustomException {

        daoApartmentProject = daoFactory.getApartmentProjectDAO();
        try {

            if (project == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String propertyId = InputValidatorUtil.validateStringProperty("propertyId", project.getProjectId());
            project.setProjectId(propertyId);

            if (!daoApartmentProject.isExistsById(propertyId)) {
                throw new DoesNotExistException("Property Id does not exist. propertyId : " + propertyId);
            }

            String name = InputValidatorUtil.validateStringProperty("Name", project.getName());
            project.setName(name);

            String addressTown = InputValidatorUtil.fillDefaultPropertyValues(project.getAddressTown());
            project.setAddressTown(addressTown);

            String additionalNotes = InputValidatorUtil.fillDefaultPropertyValues(project.getAdditionalNotes());
            project.setAdditionalNotes(additionalNotes);

            daoApartmentProject.update(project);
            DOApartmentProject propertyData = daoApartmentProject.get(propertyId);

            return propertyData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get project details
     *
     * @param propertyId
     * @return property details
     * @throws CustomException
     */
    @Override
    public DOApartmentProject get(String propertyId) throws CustomException {

        daoApartmentProject = daoFactory.getApartmentProjectDAO();
        try {

            propertyId = InputValidatorUtil.validateStringProperty("propertyId", propertyId);

            if (!daoApartmentProject.isExistsById(propertyId)) {
                throw new DoesNotExistException("Property Id does not exist. propertyId : " + propertyId);
            }
            return daoApartmentProject.get(propertyId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * delete project
     *
     * @param propertyId
     * @return true/false deleted or not
     * @throws CustomException
     */
    @Override
    public boolean delete(String propertyId) throws CustomException {

        daoApartmentProject = daoFactory.getApartmentProjectDAO();
        try {

            propertyId = InputValidatorUtil.validateStringProperty("propertyId", propertyId);

            if (!daoApartmentProject.isExistsById(propertyId)) {
                throw new DoesNotExistException("Pid does not exist. propertyId : " + propertyId);
            }
            boolean result = daoApartmentProject.delete(propertyId);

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
     * get project list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return property list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOApartmentProjectListItem> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        daoApartmentProject = daoFactory.getApartmentProjectDAO();
        try {

            if (skip <= 0) {
                skip = 0;
            }
            if (limit <= 0) {
                limit = 20;
            }

            return daoApartmentProject.list(skip, limit, filterData, orderFields, isDescending);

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
     * get project count
     *
     * @param filterData
     * @return property count
     * @throws CustomException
     */
    @Override
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException {

        daoApartmentProject = daoFactory.getApartmentProjectDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {

            countResult.setCount(daoApartmentProject.count(filterData));

            return countResult;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    @Override
    public void commonFacilityCreate(String name) throws CustomException {
        daoApartmentProject = daoFactory.getApartmentProjectDAO();
        try {
            name = InputValidatorUtil.validateStringProperty("Common Facilitie Name", name);

            if (daoApartmentProject.isExistsByCommonFacility(name)) {
                throw new AlreadyExistException("Already Exist. Common Facilitie Name : " + name);
            }
            daoApartmentProject.commonFacilityCreate(name);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }

    }

    @Override
    public ArrayList<String> commonFacilityList() throws CustomException {
        daoApartmentProject = daoFactory.getApartmentProjectDAO();
        try {

            return daoApartmentProject.commonFacilityList();

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

}
