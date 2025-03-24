/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.google.gson.JsonObject;
import com.mrg.propertyweb.exceptions.CustomException;
import java.util.ArrayList;

/**
 *
 * @author Suranga
 */
public interface IDAOCommon {

    public void create(String type, String name) throws CustomException;

    public void delete(String type, String name) throws CustomException;

    public ArrayList<String> list(String type) throws CustomException;

    public boolean isExists(String type, String name) throws CustomException;

    public void objectCreate(String type, String name, JsonObject data) throws CustomException;

    public void objectUpdate(String type, String name, JsonObject data) throws CustomException;

    public ArrayList<JsonObject> objectList(String type) throws CustomException;

    public JsonObject objectDetail(String type, String name) throws CustomException;

}
