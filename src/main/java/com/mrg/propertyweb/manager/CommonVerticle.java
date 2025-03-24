/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.manager;

import com.google.gson.Gson;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.InvalidInputException;
import com.mrg.propertyweb.exceptions.UnknownException;
import com.mrg.propertyweb.base.CommonManager;
import com.mrg.propertyweb.dbmanager.DBManager;
import com.mrg.propertyweb.vertx.util.ErrorResponse;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.Promise;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import java.util.ArrayList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 *
 * @author Suranga
 */
public class CommonVerticle extends AbstractVerticle {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    final String EB_ADDRESS = "mrg.propertyweb.common";
    CommonManager commonManager;
    Gson gson = new Gson();

    @Override
    public void start(Promise<Void> startPromise) throws Exception {

        commonManager = new CommonManager(DBManager.getInstance().getFactory());
        vertx.eventBus().consumer(EB_ADDRESS, (message) -> {
            Object result = null;
            try {
                JsonObject req = (JsonObject) message.body();
                result = startMethod(req);
                logger.debug("result ---> " + gson.toJson(result));
                JsonObject rest = new JsonObject()
                        .put("success", true)
                        .put("data", result);
                message.reply(rest);
            } catch (CustomException ex) {
                logger.error(ex.getMessage());
                result = ErrorResponse.getFaultResponseContent(ex)
                        .put("success", false);
                message.reply(result);
            } catch (Exception ex) {
                logger.error(ex.getMessage());
                result = ErrorResponse.getFaultResponseContent(new UnknownException())
                        .put("success", false);
                message.reply(result);
            }
        });

    }

    private Object startMethod(JsonObject req) throws CustomException {
        Object result = null;
        String method = req.getString("method");
        logger.debug("method  ---> " + method);
        logger.debug("request ---> " + gson.toJson(req));
        try {
            switch (method) {
                case "common.create":
                    result = commonCreate(req.getJsonObject("data"));
                    break;
                case "common.delete":
                    result = commonDelete(req.getJsonObject("data"));
                    break;
                case "common.list":
                    result = commonList(req.getJsonObject("data"));
                    break;
                case "common.object_create":
                    result = objectCreate(req.getJsonObject("data"));
                    break;
                case "common.object_update":
                    result = objectUpdate(req.getJsonObject("data"));
                    break;
                case "common.object_list":
                    result = objectList(req.getJsonObject("data"));
                    break;
                case "common.object_detail":
                    result = objectDetail(req.getJsonObject("data"));
                    break;
                default:
                    throw new InvalidInputException("Invalid result");
            }
        } catch (CustomException ex) {

            throw ex;

        }
        return result;
    }

    private JsonObject commonCreate(JsonObject request) throws CustomException {
        String result = commonManager.create(request.getString("type"), request.getString("name"));
        return new JsonObject().put("name", result);
    }

    private JsonObject commonDelete(JsonObject request) throws CustomException {
        commonManager.delete(request.getString("type"), request.getString("name"));
        return new JsonObject();
    }

    private JsonArray commonList(JsonObject request) throws CustomException {
        ArrayList<String> result = commonManager.list(request.getString("type"));
        return new JsonArray(gson.toJson(result));
    }

    private JsonObject objectCreate(JsonObject request) throws CustomException {

        String type = null;
        if (request.containsKey("type")) {
            type = request.getString("type");
            request.remove("type");
        }
        com.google.gson.JsonObject data = gson.fromJson(request.encode(), com.google.gson.JsonObject.class);
        com.google.gson.JsonObject result = commonManager.objectCreate(type, data);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject objectUpdate(JsonObject request) throws CustomException {

        String type = null;
        if (request.containsKey("type")) {
            type = request.getString("type");
            request.remove("type");
        }
        com.google.gson.JsonObject data = gson.fromJson(request.encode(), com.google.gson.JsonObject.class);
        com.google.gson.JsonObject result = commonManager.objectUpdate(type, data);
        return new JsonObject(gson.toJson(result));
    }

    private JsonArray objectList(JsonObject request) throws CustomException {
        ArrayList<com.google.gson.JsonObject> result = commonManager.objectList(request.getString("type"));
        return new JsonArray(gson.toJson(result));
    }

    private JsonObject objectDetail(JsonObject request) throws CustomException {

        String type = null;
        if (request.containsKey("type")) {
            type = request.getString("type");
            request.remove("type");
        }
        com.google.gson.JsonObject result = commonManager.objectDetail(type, request.getString("name"));
        return new JsonObject(gson.toJson(result));
    }
}
