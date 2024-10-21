/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.manager;

import com.google.gson.Gson;
import com.mrg.propertyweb.dataobject.DOListRequest;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.InvalidInputException;
import com.mrg.propertyweb.exceptions.UnknownException;
import com.mrg.propertyweb.base.PropertyManager;
import com.mrg.propertyweb.dataobject.DOProperty;
import com.mrg.propertyweb.dataobject.DOCountRequest;
import com.mrg.propertyweb.dataobject.DOListCountResult;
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
public class PropertyVerticle extends AbstractVerticle {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    final String EB_ADDRESS = "mrg.propertyweb.property";
    PropertyManager propertyManager;
    Gson gson = new Gson();

    @Override
    public void start(Promise<Void> startPromise) throws Exception {

        propertyManager = new PropertyManager(DBManager.getInstance().getFactory());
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

                case "property.create":
                    result = propertyCreate(req.getJsonObject("data"));
                    break;
                case "property.update":
                    result = propertyUpdate(req.getJsonObject("data"));
                    break;
                case "property.delete":
                    result = propertyDelete(req.getJsonObject("data"));
                    break;
                case "property.remove":
                    result
                            = (req.getJsonObject("data"));
                    break;
                case "property.get":
                    result = propertyGet(req.getJsonObject("data"));
                    break;
                case "property.count":
                    result = propertyCount(req.getJsonObject("data"));
                    break;
                case "property.list":
                    result = propertyList(req.getJsonObject("data"));
                    break;

                default:
                    throw new InvalidInputException("Invalid result");
            }
        } catch (CustomException ex) {

            throw ex;

        }
        return result;
    }

    private JsonObject propertyCreate(JsonObject request) throws CustomException {
        DOProperty property = gson.fromJson(request.encode(), DOProperty.class);
        DOProperty result = propertyManager.create(property);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject propertyUpdate(JsonObject request) throws CustomException {
        DOProperty updateRequest = gson.fromJson(request.encode(), DOProperty.class);
        DOProperty property = propertyManager.update(updateRequest);
        JsonObject result = new JsonObject(gson.toJson(property));
        if (result.containsKey("cognitoPropertyname")) {
            result.remove("cognitoPropertyname");
        }
        return result;
    }

    private JsonObject propertyDelete(JsonObject request) throws CustomException {
        boolean result = propertyManager.delete(request.getString("propertyId"));
        return new JsonObject();
    }

    private JsonObject propertyRemove(JsonObject request) throws CustomException {
        boolean result = propertyManager.remove(request.getString("propertyId"));
        return new JsonObject();
    }

    private JsonObject propertyGet(JsonObject request) throws CustomException {
        DOProperty property = propertyManager.get(request.getString("propertyId"));
        JsonObject result = new JsonObject(gson.toJson(property));
        if (result.containsKey("cognitoPropertyname")) {
            result.remove("cognitoPropertyname");
        }
        return result;
    }

    private JsonObject propertyCount(JsonObject request) throws CustomException {
        DOCountRequest countRequest = gson.fromJson(request.encode(), DOCountRequest.class);
        DOListCountResult result = propertyManager.count(countRequest.getFilterData(), countRequest.isDeleted());
        return new JsonObject(gson.toJson(result));
    }

    private JsonArray propertyList(JsonObject request) throws CustomException {
        DOListRequest listRequest = gson.fromJson(request.encode(), DOListRequest.class);
        ArrayList<DOProperty> result = propertyManager.list(listRequest.getSkip(), listRequest.getLimit(), listRequest.getFilterData(), listRequest.getOrderFields(), listRequest.isDescending(), listRequest.isDeleted());
        return new JsonArray(gson.toJson(result));
    }

}
