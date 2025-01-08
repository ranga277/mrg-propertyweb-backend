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
import com.mrg.propertyweb.base.ApartmentProjectManager;
import com.mrg.propertyweb.dataobject.DOApartmentProject;
import com.mrg.propertyweb.dataobject.DOApartmentProjectListItem;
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
public class ApartmentProjectVerticle extends AbstractVerticle {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    final String EB_ADDRESS = "mrg.propertyweb.apartment_project";
    ApartmentProjectManager projectManager;
    Gson gson = new Gson();

    @Override
    public void start(Promise<Void> startPromise) throws Exception {

        projectManager = new ApartmentProjectManager(DBManager.getInstance().getFactory());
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

                case "project.create":
                    result = projectCreate(req.getJsonObject("data"));
                    break;
                case "project.update":
                    result = projectUpdate(req.getJsonObject("data"));
                    break;
                case "project.delete":
                    result = projectDelete(req.getJsonObject("data"));
                    break;
                case "project.get":
                    result = projectGet(req.getJsonObject("data"));
                    break;
                case "project.count":
                    result = projectCount(req.getJsonObject("data"));
                    break;
                case "project.list":
                    result = projectList(req.getJsonObject("data"));
                    break;
                case "project.common_facility_create":
                    result = commonFacilityCreate(req.getJsonObject("data"));
                    break;
                case "project.common_facility_list":
                    result = commonFacilityList(req.getJsonObject("data"));
                    break;
                default:
                    throw new InvalidInputException("Invalid result");
            }
        } catch (CustomException ex) {

            throw ex;

        }
        return result;
    }

    private JsonObject projectCreate(JsonObject request) throws CustomException {
        DOApartmentProject project = gson.fromJson(request.encode(), DOApartmentProject.class);
        DOApartmentProject result = projectManager.create(project);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject projectUpdate(JsonObject request) throws CustomException {
        DOApartmentProject updateRequest = gson.fromJson(request.encode(), DOApartmentProject.class);
        DOApartmentProject project = projectManager.update(updateRequest);
        JsonObject result = new JsonObject(gson.toJson(project));
        return result;
    }

    private JsonObject projectDelete(JsonObject request) throws CustomException {
        projectManager.delete(request.getString("pid"));
        return new JsonObject();
    }

    private JsonObject projectGet(JsonObject request) throws CustomException {
        DOApartmentProject project = projectManager.get(request.getString("pid"));
        JsonObject result = new JsonObject(gson.toJson(project));
        return result;
    }

    private JsonObject projectCount(JsonObject request) throws CustomException {
        DOCountRequest countRequest = gson.fromJson(request.encode(), DOCountRequest.class);
        DOListCountResult result = projectManager.count(countRequest.getFilterData());
        return new JsonObject(gson.toJson(result));
    }

    private JsonArray projectList(JsonObject request) throws CustomException {
        DOListRequest listRequest = gson.fromJson(request.encode(), DOListRequest.class);
        ArrayList<DOApartmentProjectListItem> result = projectManager.list(listRequest.getSkip(), listRequest.getLimit(), listRequest.getFilterData(), listRequest.getOrderFields(), listRequest.isDescending());
        return new JsonArray(gson.toJson(result));
    }

    private JsonObject commonFacilityCreate(JsonObject request) throws CustomException {
        projectManager.commonFacilityCreate(request.getString("name"));
        return new JsonObject().put("name", request.getString("name"));
    }

    private JsonArray commonFacilityList(JsonObject request) throws CustomException {
        ArrayList<String> result = projectManager.commonFacilityList();
        return new JsonArray(gson.toJson(result));
    }
}
