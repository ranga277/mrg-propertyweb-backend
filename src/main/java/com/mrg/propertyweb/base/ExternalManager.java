/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this position file, choose Tools | Positions
 * and open the position in the editor.
 */
package com.mrg.propertyweb.base;


import com.mrg.propertyweb.dataaccess.IDAOExternal;
import com.mrg.propertyweb.dataaccess.IDAOFactory;
import com.mrg.propertyweb.dataaccess.Neo4jDbDAOFactory;
import com.mrg.propertyweb.dataobject.DOExternalDoctor;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.UnknownException;
import com.mrg.propertyweb.service.IExternalManager;
import com.mrg.propertyweb.util.InputValidatorUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;

/**
 * @author yohan
 */
public class ExternalManager implements IExternalManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    IDbFactory dbFactory;
    IDAOFactory daoFactory;

    /**
     * Constructor
     *
     * @param db db factory object
     * @since 1.0
     */
    public ExternalManager(IDbFactory db) {
        this.dbFactory = db;
        daoFactory = new Neo4jDbDAOFactory(db);
    }

    @Override
    public ArrayList<DOExternalDoctor> getDoctors(String speciality, String location, String name) throws CustomException {
        IDAOExternal daoExternal = daoFactory.getExternalDAO();
        try {

            location = InputValidatorUtil.fillDefaultPropertyValues(location);
            name = InputValidatorUtil.fillDefaultPropertyValues(name);
            speciality = InputValidatorUtil.fillDefaultPropertyValues(speciality);


            return daoExternal.getDoctors(speciality, location, name);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }


}
