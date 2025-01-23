/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess.util;

import com.mrg.propertyweb.dbmanager.DBManager;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.DatabaseException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;

/**
 *
 * @author yohan
 */
public class DAOIDGenerator {

    public static IDbFactory dbFactory;
    private static final Logger logger = LogManager.getLogger(DAOIDGenerator.class);

    public static String getId(String labelName, String prefix, String format) throws CustomException {
        try {
            if (dbFactory == null) {
                dbFactory = DBManager.getInstance().getFactory();
            }
            try (Session session = dbFactory.getSession()) {
                final String queryString = "MERGE (seq:Sequence {name: '" + labelName + "', prefix:'" + prefix.toUpperCase() + "'}) ON CREATE SET seq.value = 0";
                session.executeWrite(tx -> {
                    tx.run(queryString);
                    return null;
                });

                final String queryString1 = "MATCH (seq:Sequence {name: '" + labelName + "', prefix:'" + prefix.toUpperCase() + "'}) SET seq.value = seq.value + 1 "
                        + "  WITH seq, TOSTRING(seq.value) AS valueString RETURN seq.prefix + SUBSTRING('" + format + "', size(valueString)) + valueString AS nextId";

                return session.executeWrite(tx -> {
                    String id = null;
                    Result result = (Result) tx.run(queryString1);
                    while (result.hasNext()) {
                        id = result.single().get("nextId").asString();
                        break;
                    }
                    if (id == null) {
                        logger.error("DAOIDGenerator error");
                    }
                    return id;
                });

            }

        } catch (CustomException ex) {
            logger.error("DAOIDGenerator:getId -------------> Custom Ex : " + ex);
            throw ex;
        }

    }

    public static String getId(String labelName) throws CustomException {
        try {
            if (dbFactory == null) {
                dbFactory = DBManager.getInstance().getFactory();
            }
            try (Session session = dbFactory.getSession()) {
                final String queryString = "MERGE (seq:Sequence {name: '" + labelName + "', prefix:'" + getPrefix(labelName).toUpperCase() + "'}) ON CREATE SET seq.value = 0";
                session.executeWrite(tx -> {
                    tx.run(queryString);
                    return null;
                });

                final String queryString1 = "MATCH (seq:Sequence {name: '" + labelName + "'}) SET seq.value = seq.value + 1 "
                        + "  WITH seq, TOSTRING(seq.value) AS valueString RETURN seq.prefix + '_' + SUBSTRING('0000000000', size(valueString)) + valueString AS nextId";

                return session.executeWrite(tx -> {
                    String id = null;
                    Result result = (Result) tx.run(queryString1);
                    while (result.hasNext()) {
                        id = result.single().get("nextId").asString();
                        break;
                    }
                    if (id == null) {
                        logger.error("DAOIDGenerator error");
                    }
                    return id;
                });

            }

        } catch (CustomException ex) {
            logger.error("DAOIDGenerator:getId -------------> Custom Ex : " + ex);
            throw ex;
        }

    }

    public static String getNumberId(String labelName) throws CustomException {
        try {
            if (dbFactory == null) {
                dbFactory = DBManager.getInstance().getFactory();
            }
            try (Session session = dbFactory.getSession()) {
                final String queryString = "MERGE (seq:Sequence {name: '" + labelName + "', prefix:'" + getPrefix(labelName).toUpperCase() + "'}) ON CREATE SET seq.value = 0";
                session.executeWrite(tx -> {
                    tx.run(queryString);
                    return null;
                });

                final String queryString1 = "MATCH (seq:Sequence {name: '" + labelName + "'}) SET seq.value = seq.value + 1 "
                        + "  WITH seq, TOSTRING(seq.value) AS valueString RETURN SUBSTRING('0000', size(valueString)) + valueString AS nextId";

                return session.executeWrite(tx -> {
                    String id = null;
                    Result result = (Result) tx.run(queryString1);
                    while (result.hasNext()) {
                        id = result.single().get("nextId").asString();
                        break;
                    }
                    if (id == null) {
                        logger.error("DAOIDGenerator error");
                    }
                    return id;
                });

            }

        } catch (CustomException ex) {
            logger.error("DAOIDGenerator:getId -------------> Custom Ex : " + ex);
            throw ex;
        }

    }

    public static boolean isValidId(String labelName, String prefix, int number) throws CustomException {
        try {
            if (dbFactory == null) {
                dbFactory = DBManager.getInstance().getFactory();
            }

            String queryString = "MATCH (s:Sequence ) WHERE s.name ='" + labelName + "' and s.prefix = '" + prefix + "' and s.value > " + number + " RETURN s";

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

    public static String getPrefix(String label) {

        Pattern pattern = Pattern.compile("[A-Z]");
        Matcher matcher = pattern.matcher(label);

        StringBuilder firstLetters = new StringBuilder();

        firstLetters.append(label.charAt(0));

        while (matcher.find()) {
            firstLetters.append(matcher.group());
        }

        return firstLetters.toString();
    }

}
