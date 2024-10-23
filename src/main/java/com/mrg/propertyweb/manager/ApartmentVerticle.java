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
import com.mrg.propertyweb.base.ApartmentManager;
import com.mrg.propertyweb.dataobject.DOApartment;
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
public class ApartmentVerticle extends AbstractVerticle {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    final String EB_ADDRESS = "mrg.propertyweb.apartment";
    ApartmentManager apartmentManager;
    Gson gson = new Gson();

    @Override
    public void start(Promise<Void> startPromise) throws Exception {

        apartmentManager = new ApartmentManager(DBManager.getInstance().getFactory());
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

                case "apartment.create":
                    result = apartmentCreate(req.getJsonObject("data"));
                    break;
                case "apartment.update":
                    result = apartmentUpdate(req.getJsonObject("data"));
                    break;
                case "apartment.delete":
                    result = apartmentDelete(req.getJsonObject("data"));
                    break;
                case "apartment.get":
                    result = apartmentGet(req.getJsonObject("data"));
                    break;
                case "apartment.count":
                    result = apartmentCount(req.getJsonObject("data"));
                    break;
                case "apartment.list":
                    result = apartmentList(req.getJsonObject("data"));
                    break;

                default:
                    throw new InvalidInputException("Invalid result");
            }
        } catch (CustomException ex) {

            throw ex;

        }
        return result;
    }

    private JsonObject apartmentCreate(JsonObject request) throws CustomException {
        DOApartment apartment = gson.fromJson(request.encode(), DOApartment.class);
        DOApartment result = apartmentManager.create(apartment);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject apartmentUpdate(JsonObject request) throws CustomException {
        DOApartment updateRequest = gson.fromJson(request.encode(), DOApartment.class);
        DOApartment apartment = apartmentManager.update(updateRequest);
        JsonObject result = new JsonObject(gson.toJson(apartment));
        return result;
    }

    private JsonObject apartmentDelete(JsonObject request) throws CustomException {
        apartmentManager.delete(request.getString("pid"));
        return new JsonObject();
    }

    private JsonObject apartmentGet(JsonObject request) throws CustomException {
        DOApartment apartment = apartmentManager.get(request.getString("pid"));
        JsonObject result = new JsonObject(gson.toJson(apartment));
        return result;
    }

    private JsonObject apartmentCount(JsonObject request) throws CustomException {
        DOCountRequest countRequest = gson.fromJson(request.encode(), DOCountRequest.class);
        DOListCountResult result = apartmentManager.count(countRequest.getFilterData());
        return new JsonObject(gson.toJson(result));
    }

    private JsonArray apartmentList(JsonObject request) throws CustomException {
        DOListRequest listRequest = gson.fromJson(request.encode(), DOListRequest.class);
        ArrayList<DOApartment> result = apartmentManager.list(listRequest.getSkip(), listRequest.getLimit(), listRequest.getFilterData(), listRequest.getOrderFields(), listRequest.isDescending());
        return new JsonArray(gson.toJson(result));
    }

}
