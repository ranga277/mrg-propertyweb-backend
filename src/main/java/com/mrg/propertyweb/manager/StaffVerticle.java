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
import com.mrg.propertyweb.base.StaffManager;
import com.mrg.propertyweb.dataobject.DOStaff;
import com.mrg.propertyweb.dataobject.DOCountRequest;
import com.mrg.propertyweb.dataobject.DOFieldOfficer;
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
public class StaffVerticle extends AbstractVerticle {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    final String EB_ADDRESS = "mrg.propertyweb.staff";
    StaffManager staffManager;
    Gson gson = new Gson();

    @Override
    public void start(Promise<Void> startPromise) throws Exception {

        staffManager = new StaffManager(DBManager.getInstance().getFactory());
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

                case "staff.create":
                    result = staffCreate(req.getJsonObject("data"));
                    break;
                case "staff.update":
                    result = staffUpdate(req.getJsonObject("data"));
                    break;
                case "staff.get":
                    result = staffGet(req.getJsonObject("data"));
                    break;
                case "staff.activate":
                    result = staffActivate(req.getJsonObject("data"));
                    break;
                case "staff.deactivate":
                    result = staffDeactivate(req.getJsonObject("data"));
                    break;
                case "staff.delete":
                    result = staffDelete(req.getJsonObject("data"));
                    break;
                case "staff.count":
                    result = staffCount(req.getJsonObject("data"));
                    break;
                case "staff.list":
                    result = staffList(req.getJsonObject("data"));
                    break;
                case "staff.set_status":
                    result = staffSetStatus(req.getJsonObject("data"));
                    break;
                case "staff.get_status":
                    result = staffGetStatus(req.getJsonObject("data"));
                    break;
                case "staff.field_officer_list":
                    result = fieldOfficerList(req.getJsonObject("data"));
                    break;
                default:
                    throw new InvalidInputException("Invalid result");
            }
        } catch (CustomException ex) {

            throw ex;

        }
        return result;
    }

    private JsonObject staffCreate(JsonObject request) throws CustomException {
        DOStaff staff = gson.fromJson(request.encode(), DOStaff.class);
        DOStaff result = staffManager.create(staff);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject staffUpdate(JsonObject request) throws CustomException {
        DOStaff updateRequest = gson.fromJson(request.encode(), DOStaff.class);
        DOStaff staff = staffManager.update(updateRequest);
        JsonObject result = new JsonObject(gson.toJson(staff));
        return result;
    }

    private JsonObject staffGet(JsonObject request) throws CustomException {
        DOStaff staff = staffManager.get(request.getString("staffId"));
        JsonObject result = new JsonObject(gson.toJson(staff));
        return result;
    }

    private JsonObject staffActivate(JsonObject request) throws CustomException {
        DOStaff staff = staffManager.activate(request.getString("staffId"));
        JsonObject result = new JsonObject(gson.toJson(staff));
        return result;
    }

    private JsonObject staffDeactivate(JsonObject request) throws CustomException {
        DOStaff staff = staffManager.deactivate(request.getString("staffId"));
        JsonObject result = new JsonObject(gson.toJson(staff));
        return result;
    }

    private JsonObject staffDelete(JsonObject request) throws CustomException {
        staffManager.delete(request.getString("staffId"));
        return new JsonObject();
    }

    private JsonObject staffCount(JsonObject request) throws CustomException {
        DOCountRequest countRequest = gson.fromJson(request.encode(), DOCountRequest.class);
        DOListCountResult result = staffManager.count(countRequest.getFilterData());
        return new JsonObject(gson.toJson(result));
    }

    private JsonArray staffList(JsonObject request) throws CustomException {
        DOListRequest listRequest = gson.fromJson(request.encode(), DOListRequest.class);
        ArrayList<DOStaff> result = staffManager.list(listRequest.getSkip(), listRequest.getLimit(), listRequest.getFilterData(), listRequest.getOrderFields(), listRequest.isDescending());
        return new JsonArray(gson.toJson(result));
    }

    private JsonObject staffSetStatus(JsonObject request) throws CustomException {
        staffManager.setStatus(request.getString("staffId"), request.getString("status", ""));
        return new JsonObject();
    }

    private JsonObject staffGetStatus(JsonObject request) throws CustomException {
        DOStatusDetail status = staffManager.getStatus(request.getString("staffId"));
        JsonObject result = new JsonObject(gson.toJson(status));
        return result;
    }

    private JsonArray fieldOfficerList(JsonObject request) throws CustomException {
        ArrayList<DOFieldOfficer> result = staffManager.fieldOfficerList();
        return new JsonArray(gson.toJson(result));
    }
}
