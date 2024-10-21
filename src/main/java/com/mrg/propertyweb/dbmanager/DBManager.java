/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dbmanager;

import com.mrg.propertyweb.exceptions.CustomException;

/**
 *
 * @author Suranga
 */
public class DBManager {

    static DBManager instance = new DBManager();
    IDbFactory factory;

    /**
     *
     * @param config
     * @throws CustomException
     */
    public void configure(DatabaseConfig config) throws CustomException {
        factory = new Neo4jDbFactory();
        factory.setDbConfig(config);
        factory.init();
    }

    /**
     *
     * @return DBManager
     */
    public static DBManager getInstance() {

        return instance;
    }

    /**
     *
     * @return IDbFactory
     */
    public IDbFactory getFactory() {
        return factory;
    }
}
