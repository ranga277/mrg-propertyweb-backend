/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.mrg.propertyweb.dataaccess.util.DAODataFillUtil;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.DatabaseException;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.neo4j.driver.Value;

/**
 *
 * @author Suranga
 */
public class DAOCommon implements IDAOCommon {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    IDbFactory dbFactory;
    Gson gson = new Gson();

    DAOCommon(IDbFactory db) {
        dbFactory = db;
    }

    @Override
    public void create(String type, String name) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("name", name);
            params.put("createdAt", currentTime);

            String queryString = "CREATE (n:" + type + "{"
                    + "name:$name,"
                    + "createdAt : $createdAt"
                    + "} )";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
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
    public ArrayList<String> list(String type) throws CustomException {

        try {

            String queryString = "MATCH (n:" + type + ") RETURN n ORDER BY toLower(n.name)";

            try (Session session = dbFactory.getSession()) {

                ArrayList<String> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        list.add(vData.get("name").asString());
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

    @Override
    public void delete(String type, String name) throws CustomException {
        try {

            Map<String, Object> params = new HashMap<>();
            params.put("name", name);

            String queryString = "MATCH (n:" + type + ") WHERE n.name = $name DELETE n";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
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
    public boolean isExists(String type, String name) throws CustomException {
        try {

            Map<String, Object> params = new HashMap<>();
            params.put("name", name);
            String queryString = "MATCH (n:" + type + ") WHERE n.name = $name RETURN n";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    Result result = (Result) tx.run(queryString, params);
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

    @Override
    public void objectCreate(String type, String name, JsonObject data) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("name", name);
            params.put("data", data.toString());
            params.put("createdAt", currentTime);

            String queryString = "CREATE (n:" + type + "{"
                    + "name:$name,"
                    + "data:$data,"
                    + "createdAt : $createdAt"
                    + "} )";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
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
    public void objectUpdate(String type, String name, JsonObject data) throws CustomException {
        try {

            Map<String, Object> params = new HashMap<>();
            params.put("name", name);
            params.put("data", data.toString());

            String queryString = "MATCH (a:" + type + " {name:$name}) SET "
                    + "a.data = $data";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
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
    public ArrayList<JsonObject> objectList(String type) throws CustomException {
        try {

            String queryString = "MATCH (n:" + type + ") RETURN n ORDER BY toLower(n.name)";

            try (Session session = dbFactory.getSession()) {

                ArrayList<JsonObject> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {
                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        list.add(DAODataFillUtil.getAsJsonObject(vData.get("data")));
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

    @Override
    public JsonObject objectDetail(String type, String name) throws CustomException {
        try {

            String queryString = "MATCH (n:" + type + ") WHERE n.name = $name  RETURN n";

            Map<String, Object> params = new HashMap<>();
            params.put("name", name);

            try (Session session = dbFactory.getSession()) {

                final String sql = queryString;
                return session.executeRead(tx -> {
                    JsonObject jsonObject = null;
                    Result result = (Result) tx.run(sql, params);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        jsonObject = DAODataFillUtil.getAsJsonObject(vData.get("data"));
                        break;
                    }
                    return jsonObject;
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
