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
import com.mrg.propertyweb.base.AppointmentManager;
import com.mrg.propertyweb.dataobject.DOAppointment;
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
public class AppointmentVerticle extends AbstractVerticle {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    final String EB_ADDRESS = "mrg.propertyweb.appointment";
    AppointmentManager appointmentManager;
    Gson gson = new Gson();

    @Override
    public void start(Promise<Void> startPromise) throws Exception {

        appointmentManager = new AppointmentManager(DBManager.getInstance().getFactory());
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

                case "appointment.create":
                    result = appointmentCreate(req.getJsonObject("data"));
                    break;
                case "appointment.update":
                    result = appointmentUpdate(req.getJsonObject("data"));
                    break;
                case "appointment.get":
                    result = appointmentGet(req.getJsonObject("data"));
                    break;
                case "appointment.delete":
                    result = appointmentDelete(req.getJsonObject("data"));
                    break;
                case "appointment.count":
                    result = appointmentCount(req.getJsonObject("data"));
                    break;
                case "appointment.list":
                    result = appointmentList(req.getJsonObject("data"));
                    break;

                default:
                    throw new InvalidInputException("Invalid result");
            }
        } catch (CustomException ex) {

            throw ex;

        }
        return result;
    }

    private JsonObject appointmentCreate(JsonObject request) throws CustomException {
        DOAppointment appointment = gson.fromJson(request.encode(), DOAppointment.class);
        DOAppointment result = appointmentManager.create(appointment);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject appointmentUpdate(JsonObject request) throws CustomException {
        DOAppointment updateRequest = gson.fromJson(request.encode(), DOAppointment.class);
        DOAppointment appointment = appointmentManager.update(updateRequest);
        JsonObject result = new JsonObject(gson.toJson(appointment));
        return result;
    }

    private JsonObject appointmentGet(JsonObject request) throws CustomException {
        DOAppointment appointment = appointmentManager.get(request.getString("appointmentId"));
        JsonObject result = new JsonObject(gson.toJson(appointment));
        return result;
    }

    private JsonObject appointmentDelete(JsonObject request) throws CustomException {
        appointmentManager.delete(request.getString("appointmentId"));
        return new JsonObject();
    }

    private JsonObject appointmentCount(JsonObject request) throws CustomException {
        DOCountRequest countRequest = gson.fromJson(request.encode(), DOCountRequest.class);
        DOListCountResult result = appointmentManager.count(countRequest.getFilterData());
        return new JsonObject(gson.toJson(result));
    }

    private JsonArray appointmentList(JsonObject request) throws CustomException {
        DOListRequest listRequest = gson.fromJson(request.encode(), DOListRequest.class);
        ArrayList<DOAppointment> result = appointmentManager.list(listRequest.getSkip(), listRequest.getLimit(), listRequest.getFilterData(), listRequest.getOrderFields(), listRequest.isDescending());
        return new JsonArray(gson.toJson(result));
    }

}
