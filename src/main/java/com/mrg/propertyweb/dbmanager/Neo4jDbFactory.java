/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dbmanager;

import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.DatabaseException;
import com.mrg.propertyweb.exceptions.InvalidInputException;
import java.util.concurrent.TimeUnit;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.neo4j.driver.AuthTokens;
import org.neo4j.driver.Config;
import org.neo4j.driver.Driver;
import org.neo4j.driver.GraphDatabase;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.neo4j.driver.SessionConfig;
import org.neo4j.driver.exceptions.SessionExpiredException;

/**
 *
 * @author suranga
 */
public class Neo4jDbFactory implements IDbFactory {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    Driver mDriver;
    String url = "";
    String account = "";
    String pass = "";
    String db = "";

    public Neo4jDbFactory() {
    }

    DatabaseConfig dbConfig;
    Config config;

    @Override
    public void setDbConfig(DatabaseConfig dbConfig) {
        this.dbConfig = dbConfig;
    }

    /**
     *
     * @throws CustomException
     */
    @Override
    public void init() throws CustomException {
        try {
            if (dbConfig == null) {
                throw new InvalidInputException("Invalid database config");
            }
            url = dbConfig.getUrl();
            account = dbConfig.getAccount();
            pass = dbConfig.getPass();
            db = dbConfig.getDb();

            config = Config.builder()
                    .withMaxConnectionLifetime(30, TimeUnit.MINUTES)
                    .withMaxConnectionPoolSize(150)
                    .withConnectionAcquisitionTimeout(10, TimeUnit.MINUTES)
                    .build();
            mDriver = GraphDatabase.driver(url, AuthTokens.basic(account, pass), config);
            mDriver.verifyConnectivity();

        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());

        }
    }


    /**
     * Close
     */
    @Override
    public void close() {
        try {
            if (mDriver != null) {
                mDriver.close();
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage());

        }
    }

    private Session getSession(SessionConfig sessionConfig) throws SessionExpiredException {
        Session session = null;
        session = mDriver.session(sessionConfig);
        try {

            session.run("RETURN 1 AS n");
        } catch (SessionExpiredException ex) {
            sessionClose(session);
            session = null;
            logger.debug("catch session expired. we try to get new session");
        }

        return session;

    }

    private void sessionClose(Session session) {

        try {
            if (session != null) {
                session.close();
            }
        } catch (Exception ex) {
            logger.debug("session close error");
            logger.error(ex.getMessage());

        }
    }

    public Result executeRead(String queryString) throws CustomException {

        try (Session session = mDriver.session(SessionConfig.forDatabase(db))) {
            return session.executeRead(tx -> {
                Result result = (Result) tx.run(queryString);
                return result;
            });
        }
    }

    public Result executeWrite(String queryString) throws CustomException {

        try (Session session = mDriver.session(SessionConfig.forDatabase(db))) {
            return session.executeWrite(tx -> {
                Result result = (Result) tx.run(queryString);
                return result;
            });
        }
    }

    @Override
    public Session getSession() throws CustomException {
        try {
            return mDriver.session(SessionConfig.forDatabase(db));
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }

    }

}
