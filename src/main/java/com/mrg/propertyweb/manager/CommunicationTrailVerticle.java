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
import com.mrg.propertyweb.base.CommunicationTrailManager;
import com.mrg.propertyweb.dataobject.DOAgentCallRecording;
import com.mrg.propertyweb.dataobject.DOCommunicationTrail;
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
 * @author Yohan
 */
public class CommunicationTrailVerticle extends AbstractVerticle {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    final String EB_ADDRESS = "mrg.propertyweb.communication_trail";
    CommunicationTrailManager communicationTrailManager;
    Gson gson = new Gson();

    @Override
    public void start(Promise<Void> startPromise) throws Exception {

        communicationTrailManager = new CommunicationTrailManager(DBManager.getInstance().getFactory());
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

                case "communication_trail.create":
                    result = communicationTrailCreate(req.getJsonObject("data"));
                    break;
                case "communication_trail.update":
                    result = communicationTrailUpdate(req.getJsonObject("data"));
                    break;
                case "communication_trail.get":
                    result = communicationTrailGet(req.getJsonObject("data"));
                    break;
                case "communication_trail.delete":
                    result = communicationTrailDelete(req.getJsonObject("data"));
                    break;
                case "communication_trail.count":
                    result = communicationTrailCount(req.getJsonObject("data"));
                    break;
                case "communication_trail.list":
                    result = communicationTrailList(req.getJsonObject("data"));
                    break;
                case "communication_trail.property_list":
                    result = communicationTrailPropertyList(req.getJsonObject("data"));
                    break;
                case "communication_trail.property_count":
                    result = communicationTrailPropertyCount(req.getJsonObject("data"));
                    break;
                case "communication_trail.recording_upload":
                    result = communicationTrailRecordingUpload(req.getJsonObject("data"));
                    break;
                case "communication_trail.recording_list":
                    result = communicationTrailRecordingList(req.getJsonObject("data"));
                    break;
                case "communication_trail.recording_count":
                    result = communicationTrailRecordingCount(req.getJsonObject("data"));
                    break;
                case "communication_trail.recording_attach":
                    result = communicationTrailRecordingAttach(req.getJsonObject("data"));
                    break;
                default:
                    throw new InvalidInputException("Invalid result");
            }
        } catch (CustomException ex) {

            throw ex;

        }
        return result;
    }

    private JsonObject communicationTrailCreate(JsonObject request) throws CustomException {
        DOCommunicationTrail communicationTrail = gson.fromJson(request.encode(), DOCommunicationTrail.class);
        DOCommunicationTrail result = communicationTrailManager.create(communicationTrail);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject communicationTrailUpdate(JsonObject request) throws CustomException {
        DOCommunicationTrail updateRequest = gson.fromJson(request.encode(), DOCommunicationTrail.class);
        DOCommunicationTrail communicationTrail = communicationTrailManager.update(updateRequest);
        JsonObject result = new JsonObject(gson.toJson(communicationTrail));
        return result;
    }

    private JsonObject communicationTrailGet(JsonObject request) throws CustomException {
        DOCommunicationTrail communicationTrail = communicationTrailManager.get(request.getString("communicationTrailId"));
        JsonObject result = new JsonObject(gson.toJson(communicationTrail));
        return result;
    }

    private JsonObject communicationTrailDelete(JsonObject request) throws CustomException {
        communicationTrailManager.delete(request.getString("communicationTrailId"));
        return new JsonObject();
    }

    private JsonObject communicationTrailCount(JsonObject request) throws CustomException {
        DOCountRequest countRequest = gson.fromJson(request.encode(), DOCountRequest.class);
        DOListCountResult result = communicationTrailManager.count(countRequest.getFilterData());
        return new JsonObject(gson.toJson(result));
    }

    private JsonArray communicationTrailList(JsonObject request) throws CustomException {
        DOListRequest listRequest = gson.fromJson(request.encode(), DOListRequest.class);
        ArrayList<DOCommunicationTrail> result = communicationTrailManager.list(listRequest.getSkip(), listRequest.getLimit(), listRequest.getFilterData(), listRequest.getOrderFields(), listRequest.isDescending());
        return new JsonArray(gson.toJson(result));
    }

    private JsonArray communicationTrailPropertyList(JsonObject request) throws CustomException {
        DOListRequest listRequest = gson.fromJson(request.encode(), DOListRequest.class);
        ArrayList<DOCommunicationTrail> result = communicationTrailManager.listByProperty(request.getString("propertyId", ""), listRequest.getFilterData(), listRequest.getOrderFields(), listRequest.isDescending());
        return new JsonArray(gson.toJson(result));
    }

    private JsonObject communicationTrailPropertyCount(JsonObject request) throws CustomException {
        DOCountRequest countRequest = gson.fromJson(request.encode(), DOCountRequest.class);
        DOListCountResult result = communicationTrailManager.countByProperty(request.getString("propertyId", ""), countRequest.getFilterData());
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject communicationTrailRecordingUpload(JsonObject request) throws CustomException {
        DOAgentCallRecording agentCallRecording = gson.fromJson(request.encode(), DOAgentCallRecording.class);
        DOAgentCallRecording result = communicationTrailManager.agentRecordingUpload(agentCallRecording, request.getString("uploadedFileName"), request.getString("contentType"), request.getString("fileName"));
        return new JsonObject(gson.toJson(result));
    }

    private JsonArray communicationTrailRecordingList(JsonObject request) throws CustomException {
        DOListRequest listRequest = gson.fromJson(request.encode(), DOListRequest.class);
        ArrayList<DOAgentCallRecording> result = communicationTrailManager.agentRecordingList(request.getString("agentId", ""), listRequest.getSkip(), listRequest.getLimit(), listRequest.getFilterData(), listRequest.getOrderFields(), listRequest.isDescending());
        return new JsonArray(gson.toJson(result));
    }

    private JsonObject communicationTrailRecordingCount(JsonObject request) throws CustomException {
        DOCountRequest countRequest = gson.fromJson(request.encode(), DOCountRequest.class);
        DOListCountResult result = communicationTrailManager.agentRecordingCount(request.getString("agentId", ""), countRequest.getFilterData());
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject communicationTrailRecordingAttach(JsonObject request) throws CustomException {
        DOAgentCallRecording result = communicationTrailManager.agentRecordingAttach(request.getString("recordingId"), request.getBoolean("attach", false), request.getString("type", ""));
        return new JsonObject(gson.toJson(result));
    }

}
