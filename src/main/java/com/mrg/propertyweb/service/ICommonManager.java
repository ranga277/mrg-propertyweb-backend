/*
 * To change this license header, choose License Headers in ApartmentProject Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.service;

import com.google.gson.JsonObject;
import com.mrg.propertyweb.exceptions.CustomException;
import java.util.ArrayList;

/**
 *
 * @author Suranga
 */
public interface ICommonManager {

    /**
     *
     * @param type
     * @param name
     * @return
     * @throws CustomException
     */
    public String create(String type, String name) throws CustomException;

    /**
     *
     * @param type
     * @param name
     * @throws CustomException
     */
    public void delete(String type, String name) throws CustomException;

    /**
     *
     * @param type
     * @return
     * @throws CustomException
     */
    public ArrayList<String> list(String type) throws CustomException;

    /**
     *
     * @param type
     * @param data
     * @return
     * @throws CustomException
     */
    public JsonObject objectCreate(String type, JsonObject data) throws CustomException;

    /**
     *
     * @param type
     * @param data
     * @return
     * @throws CustomException
     */
    public JsonObject objectUpdate(String type, JsonObject data) throws CustomException;

    /**
     *
     * @param type
     * @return
     * @throws CustomException
     */
    public ArrayList<JsonObject> objectList(String type) throws CustomException;

    /**
     *
     * @param type
     * @param name
     * @return
     * @throws CustomException
     */
    public JsonObject objectDetail(String type, String name) throws CustomException;

}
