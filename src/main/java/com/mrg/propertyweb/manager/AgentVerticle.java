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
import com.mrg.propertyweb.base.AgentManager;
import com.mrg.propertyweb.dataobject.DOAgent;
import com.mrg.propertyweb.dataobject.DOAgentListItem;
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
public class AgentVerticle extends AbstractVerticle {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    final String EB_ADDRESS = "mrg.propertyweb.agent";
    AgentManager agentManager;
    Gson gson = new Gson();

    @Override
    public void start(Promise<Void> startPromise) throws Exception {

        agentManager = new AgentManager(DBManager.getInstance().getFactory());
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

                case "agent.create":
                    result = agentCreate(req.getJsonObject("data"));
                    break;
                case "agent.update":
                    result = agentUpdate(req.getJsonObject("data"));
                    break;
                case "agent.get":
                    result = agentGet(req.getJsonObject("data"));
                    break;
                case "agent.activate":
                    result = agentActivate(req.getJsonObject("data"));
                    break;
                case "agent.deactivate":
                    result = agentDeactivate(req.getJsonObject("data"));
                    break;
                case "agent.delete":
                    result = agentDelete(req.getJsonObject("data"));
                    break;
                case "agent.count":
                    result = agentCount(req.getJsonObject("data"));
                    break;
                case "agent.list":
                    result = agentList(req.getJsonObject("data"));
                    break;
                case "agent.set_status":
                    result = agentSetStatus(req.getJsonObject("data"));
                    break;
                case "agent.get_status":
                    result = agentGetStatus(req.getJsonObject("data"));
                    break;
                default:
                    throw new InvalidInputException("Invalid result");
            }
        } catch (CustomException ex) {

            throw ex;

        }
        return result;
    }

    private JsonObject agentCreate(JsonObject request) throws CustomException {
        DOAgent agent = gson.fromJson(request.encode(), DOAgent.class);
        DOAgent result = agentManager.create(agent);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject agentUpdate(JsonObject request) throws CustomException {
        DOAgent updateRequest = gson.fromJson(request.encode(), DOAgent.class);
        DOAgent agent = agentManager.update(updateRequest);
        JsonObject result = new JsonObject(gson.toJson(agent));
        return result;
    }

    private JsonObject agentGet(JsonObject request) throws CustomException {
        DOAgent agent = agentManager.get(request.getString("agentId"));
        JsonObject result = new JsonObject(gson.toJson(agent));
        return result;
    }

    private JsonObject agentActivate(JsonObject request) throws CustomException {
        DOAgent agent = agentManager.activate(request.getString("agentId"));
        JsonObject result = new JsonObject(gson.toJson(agent));
        return result;
    }

    private JsonObject agentDeactivate(JsonObject request) throws CustomException {
        DOAgent agent = agentManager.deactivate(request.getString("agentId"));
        JsonObject result = new JsonObject(gson.toJson(agent));
        return result;
    }

    private JsonObject agentDelete(JsonObject request) throws CustomException {
        agentManager.delete(request.getString("agentId"));
        return new JsonObject();
    }

    private JsonObject agentCount(JsonObject request) throws CustomException {
        DOCountRequest countRequest = gson.fromJson(request.encode(), DOCountRequest.class);
        DOListCountResult result = agentManager.count(countRequest.getFilterData());
        return new JsonObject(gson.toJson(result));
    }

    private JsonArray agentList(JsonObject request) throws CustomException {
        DOListRequest listRequest = gson.fromJson(request.encode(), DOListRequest.class);
        ArrayList<DOAgentListItem> result = agentManager.list(listRequest.getSkip(), listRequest.getLimit(), listRequest.getFilterData(), listRequest.getOrderFields(), listRequest.isDescending());
        return new JsonArray(gson.toJson(result));
    }

    private JsonObject agentSetStatus(JsonObject request) throws CustomException {
        DOAgent agent = agentManager.setStatus(request.getString("agentId"), request.getString("status", ""));
        JsonObject result = new JsonObject(gson.toJson(agent));
        return result;
    }

    private JsonObject agentGetStatus(JsonObject request) throws CustomException {
        DOStatusDetail status = agentManager.getStatus(request.getString("agentId"));
        JsonObject result = new JsonObject(gson.toJson(status));
        return result;
    }
}
