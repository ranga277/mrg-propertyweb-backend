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
import com.mrg.propertyweb.base.LandManager;
import com.mrg.propertyweb.dataobject.DOLand;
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
public class LandVerticle extends AbstractVerticle {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    final String EB_ADDRESS = "mrg.propertyweb.land";
    LandManager landManager;
    Gson gson = new Gson();

    @Override
    public void start(Promise<Void> startPromise) throws Exception {

        landManager = new LandManager(DBManager.getInstance().getFactory());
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

                case "land.create":
                    result = landCreate(req.getJsonObject("data"));
                    break;
                case "land.update":
                    result = landUpdate(req.getJsonObject("data"));
                    break;
                case "land.delete":
                    result = landDelete(req.getJsonObject("data"));
                    break;
                case "land.get":
                    result = landGet(req.getJsonObject("data"));
                    break;
                case "land.count":
                    result = landCount(req.getJsonObject("data"));
                    break;
                case "land.list":
                    result = landList(req.getJsonObject("data"));
                    break;

                default:
                    throw new InvalidInputException("Invalid result");
            }
        } catch (CustomException ex) {

            throw ex;

        }
        return result;
    }

    private JsonObject landCreate(JsonObject request) throws CustomException {
        DOLand land = gson.fromJson(request.encode(), DOLand.class);
        DOLand result = landManager.create(request.getString("userId"),land);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject landUpdate(JsonObject request) throws CustomException {
        DOLand updateRequest = gson.fromJson(request.encode(), DOLand.class);
        DOLand land = landManager.update(request.getString("userId"),updateRequest);
        JsonObject result = new JsonObject(gson.toJson(land));
        return result;
    }

    private JsonObject landDelete(JsonObject request) throws CustomException {
        landManager.delete(request.getString("pid"));
        return new JsonObject();
    }

    private JsonObject landGet(JsonObject request) throws CustomException {
        DOLand land = landManager.get(request.getString("pid"));
        JsonObject result = new JsonObject(gson.toJson(land));
        return result;
    }

    private JsonObject landCount(JsonObject request) throws CustomException {
        DOCountRequest countRequest = gson.fromJson(request.encode(), DOCountRequest.class);
        DOListCountResult result = landManager.count(countRequest.getFilterData());
        return new JsonObject(gson.toJson(result));
    }

    private JsonArray landList(JsonObject request) throws CustomException {
        DOListRequest listRequest = gson.fromJson(request.encode(), DOListRequest.class);
        ArrayList<DOLand> result = landManager.list(listRequest.getSkip(), listRequest.getLimit(), listRequest.getFilterData(), listRequest.getOrderFields(), listRequest.isDescending());
        return new JsonArray(gson.toJson(result));
    }

}
