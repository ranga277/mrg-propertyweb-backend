/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dbmanager;

import com.mrg.propertyweb.exceptions.CustomException;

/**
 *
 * @author suranga
 */
public interface IDbSession {

    /**
     *
     * @throws CustomException
     */
    public void startTrananaction() throws CustomException;

    /**
     *
     * @throws CustomException
     */
    public void commit() throws CustomException;

    /**
     *
     * @throws CustomException
     */
    public void rollbck() throws CustomException;

    /**
     *
     * @throws CustomException
     */
    public void close() throws CustomException;

    /**
     *
     * @return
     */
    public Object get();

    /**
     *
     * @param dbSession
     */
    public void set(Object dbSession);

    /**
     *
     * @param query
     * @return
     * @throws CustomException
     */
    public Object run(String query) throws CustomException;

}
