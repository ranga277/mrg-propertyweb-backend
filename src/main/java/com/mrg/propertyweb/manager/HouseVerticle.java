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
import com.mrg.propertyweb.base.HouseManager;
import com.mrg.propertyweb.dataobject.DOHouse;
import com.mrg.propertyweb.dataobject.DOCountRequest;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.dataobject.DOStatusDetail;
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
public class HouseVerticle extends AbstractVerticle {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    final String EB_ADDRESS = "mrg.propertyweb.house";
    HouseManager houseManager;
    Gson gson = new Gson();

    @Override
    public void start(Promise<Void> startPromise) throws Exception {

        houseManager = new HouseManager(DBManager.getInstance().getFactory());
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

                case "house.create":
                    result = houseCreate(req.getJsonObject("data"));
                    break;
                case "house.update":
                    result = houseUpdate(req.getJsonObject("data"));
                    break;
                case "house.delete":
                    result = houseDelete(req.getJsonObject("data"));
                    break;
                case "house.get":
                    result = houseGet(req.getJsonObject("data"));
                    break;
                case "house.count":
                    result = houseCount(req.getJsonObject("data"));
                    break;
                case "house.list":
                    result = houseList(req.getJsonObject("data"));
                    break;
                case "house.set_status":
                    result = houseSetStatus(req.getJsonObject("data"));
                    break;
                case "house.get_status":
                    result = houseGetStatus(req.getJsonObject("data"));
                    break;
                default:
                    throw new InvalidInputException("Invalid result");
            }
        } catch (CustomException ex) {

            throw ex;

        }
        return result;
    }

    private JsonObject houseCreate(JsonObject request) throws CustomException {
        DOHouse house = gson.fromJson(request.encode(), DOHouse.class);
        DOHouse result = houseManager.create(house);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject houseUpdate(JsonObject request) throws CustomException {
        DOHouse updateRequest = gson.fromJson(request.encode(), DOHouse.class);
        DOHouse house = houseManager.update(updateRequest);
        JsonObject result = new JsonObject(gson.toJson(house));
        return result;
    }

    private JsonObject houseDelete(JsonObject request) throws CustomException {
        houseManager.delete(request.getString("pid"));
        return new JsonObject();
    }

    private JsonObject houseGet(JsonObject request) throws CustomException {
        DOHouse house = houseManager.get(request.getString("pid"));
        JsonObject result = new JsonObject(gson.toJson(house));
        return result;
    }

    private JsonObject houseCount(JsonObject request) throws CustomException {
        DOCountRequest countRequest = gson.fromJson(request.encode(), DOCountRequest.class);
        DOListCountResult result = houseManager.count(countRequest.getFilterData());
        return new JsonObject(gson.toJson(result));
    }

    private JsonArray houseList(JsonObject request) throws CustomException {
        DOListRequest listRequest = gson.fromJson(request.encode(), DOListRequest.class);
        ArrayList<DOHouse> result = houseManager.list(listRequest.getSkip(), listRequest.getLimit(), listRequest.getFilterData(), listRequest.getOrderFields(), listRequest.isDescending());
        return new JsonArray(gson.toJson(result));
    }

    private JsonObject houseSetStatus(JsonObject request) throws CustomException {
        DOHouse house = houseManager.setStatus(request.getString("pid"), request.getString("status", ""));
        JsonObject result = new JsonObject(gson.toJson(house));
        return result;
    }

    private JsonObject houseGetStatus(JsonObject request) throws CustomException {
        DOStatusDetail status = houseManager.getStatus(request.getString("pid"));
        JsonObject result = new JsonObject(gson.toJson(status));
        return result;
    }

}
