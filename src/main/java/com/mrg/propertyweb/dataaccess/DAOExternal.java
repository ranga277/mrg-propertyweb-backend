/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;


import com.mrg.propertyweb.dataaccess.util.DAODataFillUtil;
import com.mrg.propertyweb.dataobject.DOExternalDoctor;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.DatabaseException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.neo4j.driver.Value;
import org.neo4j.driver.Values;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Yohan
 */
public class DAOExternal implements IDAOExternal {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    IDbFactory dbFactory;

    DAOExternal(IDbFactory db) {
        dbFactory = db;
    }


    @Override
    public ArrayList<DOExternalDoctor> getDoctors(String speciality, String location, String name) throws CustomException {
        ArrayList<DOExternalDoctor> doctors = new ArrayList<>();
        try (Session session = dbFactory.getSession()) {
            StringBuilder whereClause = new StringBuilder();
            List<Object> parameters = new ArrayList<>();

            if (!speciality.isEmpty()) {
                whereClause.append(" toLower(n.speciality) CONTAINS toLower($speciality) ");
                parameters.add(speciality);
            }
            if (!location.isEmpty()) {
                if (!whereClause.isEmpty()) whereClause.append(" AND ");
                whereClause.append(" toLower(n.location) CONTAINS toLower($location) ");
                parameters.add(location);
            }
            if (!name.isEmpty()) {
                if (!whereClause.isEmpty()) whereClause.append(" AND ");
                whereClause.append(" toLower(n.name) CONTAINS toLower($name) ");
                parameters.add(name);
            }

            String cypherQuery = "MATCH (n:ExternalDoctor) " +
                    (!whereClause.isEmpty() ? "WHERE " + whereClause : "") +
                    " RETURN n";

            Result result = session.run(cypherQuery,
                    Values.parameters("speciality", speciality, "location", location, "name", name));

            while (result.hasNext()) {
                Value vData = result.next().fields().get(0).value();
                doctors.add(DAODataFillUtil.getExternalDoctor(vData));
            }
            return doctors;
        } catch (com.mrg.propertyweb.exceptions.CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

}
