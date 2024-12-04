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
import com.mrg.propertyweb.base.ApartmentUnitManager;
import com.mrg.propertyweb.dataobject.DOApartmentUnit;
import com.mrg.propertyweb.dataobject.DOBuyer;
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
public class ApartmentUnitVerticle extends AbstractVerticle {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    final String EB_ADDRESS = "mrg.propertyweb.apartment_unit";
    ApartmentUnitManager apartmentUnitManager;
    Gson gson = new Gson();

    @Override
    public void start(Promise<Void> startPromise) throws Exception {

        apartmentUnitManager = new ApartmentUnitManager(DBManager.getInstance().getFactory());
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

                case "apartment_unit.create":
                    result = apartmentUnitCreate(req.getJsonObject("data"));
                    break;
                case "apartment_unit.update":
                    result = apartmentUnitUpdate(req.getJsonObject("data"));
                    break;
                case "apartment_unit.delete":
                    result = apartmentUnitDelete(req.getJsonObject("data"));
                    break;
                case "apartment_unit.get":
                    result = apartmentUnitGet(req.getJsonObject("data"));
                    break;
                case "apartment_unit.count":
                    result = apartmentUnitCount(req.getJsonObject("data"));
                    break;
                case "apartment_unit.list":
                    result = apartmentUnitList(req.getJsonObject("data"));
                    break;
                case "apartment_unit.set_status":
                    result = apartmentUnitSetStatus(req.getJsonObject("data"));
                    break;
                case "apartment_unit.get_status":
                    result = apartmentUnitGetStatus(req.getJsonObject("data"));
                    break;
                default:
                    throw new InvalidInputException("Invalid result");
            }
        } catch (CustomException ex) {

            throw ex;

        }
        return result;
    }

    private JsonObject apartmentUnitCreate(JsonObject request) throws CustomException {
        DOApartmentUnit apartment = gson.fromJson(request.encode(), DOApartmentUnit.class);
        DOApartmentUnit result = apartmentUnitManager.create(apartment);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject apartmentUnitUpdate(JsonObject request) throws CustomException {
        DOApartmentUnit updateRequest = gson.fromJson(request.encode(), DOApartmentUnit.class);
        DOApartmentUnit apartment = apartmentUnitManager.update(updateRequest);
        JsonObject result = new JsonObject(gson.toJson(apartment));
        return result;
    }

    private JsonObject apartmentUnitDelete(JsonObject request) throws CustomException {
        apartmentUnitManager.delete(request.getString("pid"));
        return new JsonObject();
    }

    private JsonObject apartmentUnitGet(JsonObject request) throws CustomException {
        DOApartmentUnit apartment = apartmentUnitManager.get(request.getString("pid"));
        JsonObject result = new JsonObject(gson.toJson(apartment));
        return result;
    }

    private JsonObject apartmentUnitCount(JsonObject request) throws CustomException {
        DOCountRequest countRequest = gson.fromJson(request.encode(), DOCountRequest.class);
        DOListCountResult result = apartmentUnitManager.count(countRequest.getFilterData());
        return new JsonObject(gson.toJson(result));
    }

    private JsonArray apartmentUnitList(JsonObject request) throws CustomException {
        DOListRequest listRequest = gson.fromJson(request.encode(), DOListRequest.class);
        ArrayList<DOApartmentUnit> result = apartmentUnitManager.list(listRequest.getSkip(), listRequest.getLimit(), listRequest.getFilterData(), listRequest.getOrderFields(), listRequest.isDescending());
        return new JsonArray(gson.toJson(result));
    }

    private JsonObject apartmentUnitSetStatus(JsonObject request) throws CustomException {
        DOApartmentUnit apartment = apartmentUnitManager.setStatus(request.getString("pid"), request.getString("status", ""));
        JsonObject result = new JsonObject(gson.toJson(apartment));
        return result;
    }

    private JsonObject apartmentUnitGetStatus(JsonObject request) throws CustomException {
        DOStatusDetail status = apartmentUnitManager.getStatus(request.getString("pid"));
        JsonObject result = new JsonObject(gson.toJson(status));
        return result;
    }

}
