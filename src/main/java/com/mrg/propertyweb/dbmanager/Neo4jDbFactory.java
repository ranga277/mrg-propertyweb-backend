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
import org.neo4j.driver.Session;
import org.neo4j.driver.SessionConfig;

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

        } catch (CustomException ex) {
            throw ex;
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

    /**
     * get Session
     *
     * @return
     * @throws CustomException
     */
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
