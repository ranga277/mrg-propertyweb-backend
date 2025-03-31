/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.manager;

import com.google.gson.Gson;
import com.mrg.propertyweb.base.ExternalManager;
import com.mrg.propertyweb.dataobject.external.DOExternalAppointment;
import com.mrg.propertyweb.dataobject.external.DOExternalDoctor;
import com.mrg.propertyweb.dataobject.external.DOExternalSession;
import com.mrg.propertyweb.dbmanager.DBManager;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.InvalidInputException;
import com.mrg.propertyweb.exceptions.UnknownException;
import com.mrg.propertyweb.vertx.util.ErrorResponse;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.Promise;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;

/**
 * @author Yohan
 */
public class ExternalVerticle extends AbstractVerticle {

    final String EB_ADDRESS = "mrg.propertyweb.external";
    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    ExternalManager externalManager;
    Gson gson = new Gson();

    @Override
    public void start(Promise<Void> startPromise) throws Exception {

        externalManager = new ExternalManager(DBManager.getInstance().getFactory());
        vertx.eventBus().consumer(EB_ADDRESS, (message) -> {
            Object result = null;
            try {
                JsonObject req = (JsonObject) message.body();
                String method = req.getString("method");

                logger.debug("method  ---> " + method);
                logger.debug("request ---> " + gson.toJson(req));

                switch (method) {
                    case "external.get_doctors":
                        result = getExternalDoctors(req.getJsonObject("data"));
                        break;
                    case "external.get_sessions":
                        result = getExternalSessions(req.getJsonObject("data"));
                        break;
                    case "external.appointment":
                        result = createAppointment(req.getJsonObject("data"));
                        break;
                    default:
                        throw new InvalidInputException("Invalid result");
                }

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

    private JsonArray getExternalDoctors(JsonObject data) throws CustomException {
        ArrayList<DOExternalDoctor> result = externalManager.getDoctors(data.getString("specialty", ""), data.getString("location", ""), data.getString("name", ""));
        return new JsonArray(gson.toJson(result));
    }

    private JsonArray getExternalSessions(JsonObject data) throws CustomException {
        ArrayList<DOExternalSession> result = externalManager.getSessions(data.getString("doctorId", ""), data.getString("date",""));
        return new JsonArray(gson.toJson(result));
    }

    private JsonObject createAppointment(JsonObject data) throws CustomException {
        DOExternalAppointment appointment = gson.fromJson(data.encode(), DOExternalAppointment.class);
        DOExternalAppointment result = externalManager.createAppointment(appointment);
        return new JsonObject(gson.toJson(result));
    }
}
