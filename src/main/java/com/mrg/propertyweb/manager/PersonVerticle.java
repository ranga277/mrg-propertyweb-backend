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
import com.mrg.propertyweb.base.PersonManager;
import com.mrg.propertyweb.dataobject.DOPerson;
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
public class PersonVerticle extends AbstractVerticle {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    final String EB_ADDRESS = "mrg.propertyweb.person";
    PersonManager personManager;
    Gson gson = new Gson();

    @Override
    public void start(Promise<Void> startPromise) throws Exception {

        personManager = new PersonManager(DBManager.getInstance().getFactory());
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

                case "person.create":
                    result = personCreate(req.getJsonObject("data"));
                    break;
                case "person.update":
                    result = personUpdate(req.getJsonObject("data"));
                    break;
                case "person.delete":
                    result = personDelete(req.getJsonObject("data"));
                    break;
                case "person.remove":
                    result
                            = (req.getJsonObject("data"));
                    break;
                case "person.get":
                    result = personGet(req.getJsonObject("data"));
                    break;
                case "person.count":
                    result = personCount(req.getJsonObject("data"));
                    break;
                case "person.list":
                    result = personList(req.getJsonObject("data"));
                    break;

                default:
                    throw new InvalidInputException("Invalid result");
            }
        } catch (CustomException ex) {

            throw ex;

        }
        return result;
    }

    private JsonObject personCreate(JsonObject request) throws CustomException {
        DOPerson person = gson.fromJson(request.encode(), DOPerson.class);
        DOPerson result = personManager.create(person);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject personUpdate(JsonObject request) throws CustomException {
        DOPerson updateRequest = gson.fromJson(request.encode(), DOPerson.class);
        DOPerson person = personManager.update(updateRequest);
        JsonObject result = new JsonObject(gson.toJson(person));
        if (result.containsKey("cognitoPersonname")) {
            result.remove("cognitoPersonname");
        }
        return result;
    }

    private JsonObject personDelete(JsonObject request) throws CustomException {
        boolean result = personManager.delete(request.getString("personId"));
        return new JsonObject();
    }

    private JsonObject personRemove(JsonObject request) throws CustomException {
        boolean result = personManager.remove(request.getString("personId"));
        return new JsonObject();
    }

    private JsonObject personGet(JsonObject request) throws CustomException {
        DOPerson person = personManager.get(request.getString("personId"));
        JsonObject result = new JsonObject(gson.toJson(person));
        if (result.containsKey("cognitoPersonname")) {
            result.remove("cognitoPersonname");
        }
        return result;
    }

    private JsonObject personCount(JsonObject request) throws CustomException {
        DOCountRequest countRequest = gson.fromJson(request.encode(), DOCountRequest.class);
        DOListCountResult result = personManager.count(countRequest.getFilterData(), countRequest.isDeleted());
        return new JsonObject(gson.toJson(result));
    }

    private JsonArray personList(JsonObject request) throws CustomException {
        DOListRequest listRequest = gson.fromJson(request.encode(), DOListRequest.class);
        ArrayList<DOPerson> result = personManager.list(listRequest.getSkip(), listRequest.getLimit(), listRequest.getFilterData(), listRequest.getOrderFields(), listRequest.isDescending(), listRequest.isDeleted());
        return new JsonArray(gson.toJson(result));
    }

}
