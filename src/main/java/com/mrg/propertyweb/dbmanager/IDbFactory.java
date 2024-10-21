/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dbmanager;

import com.mrg.propertyweb.exceptions.CustomException;
import org.neo4j.driver.Session;

/**
 *
 * @author suranga
 */
public interface IDbFactory {

    public void setDbConfig(DatabaseConfig dbConfig);

    public void init() throws CustomException;

    public Session getSession() throws CustomException;

    public void close();

}
