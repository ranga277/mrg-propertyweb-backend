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
import com.mrg.propertyweb.base.SellerManager;
import com.mrg.propertyweb.dataobject.DOSeller;
import com.mrg.propertyweb.dataobject.DOCountRequest;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.dataobject.DOSellerListItem;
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
public class SellerVerticle extends AbstractVerticle {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    final String EB_ADDRESS = "mrg.propertyweb.seller";
    SellerManager sellerManager;
    Gson gson = new Gson();

    @Override
    public void start(Promise<Void> startPromise) throws Exception {

        sellerManager = new SellerManager(DBManager.getInstance().getFactory());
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

                case "seller.create":
                    result = sellerCreate(req.getJsonObject("data"));
                    break;
                case "seller.update":
                    result = sellerUpdate(req.getJsonObject("data"));
                    break;
                case "seller.get":
                    result = sellerGet(req.getJsonObject("data"));
                    break;
                case "seller.delete":
                    result = sellerDelete(req.getJsonObject("data"));
                    break;
                case "seller.count":
                    result = sellerCount(req.getJsonObject("data"));
                    break;
                case "seller.list":
                    result = sellerList(req.getJsonObject("data"));
                    break;
                case "seller.set_status":
                    result = sellerSetStatus(req.getJsonObject("data"));
                    break;
                case "seller.get_status":
                    result = sellerGetStatus(req.getJsonObject("data"));
                    break;

                default:
                    throw new InvalidInputException("Invalid result");
            }
        } catch (CustomException ex) {

            throw ex;

        }
        return result;
    }

    private JsonObject sellerCreate(JsonObject request) throws CustomException {
        DOSeller seller = gson.fromJson(request.encode(), DOSeller.class);
        DOSeller result = sellerManager.create(request.getString("userId"), seller);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject sellerUpdate(JsonObject request) throws CustomException {
        DOSeller updateRequest = gson.fromJson(request.encode(), DOSeller.class);
        DOSeller seller = sellerManager.update(updateRequest);
        JsonObject result = new JsonObject(gson.toJson(seller));
        return result;
    }

    private JsonObject sellerGet(JsonObject request) throws CustomException {
        DOSeller seller = sellerManager.get(request.getString("sellerId"));
        JsonObject result = new JsonObject(gson.toJson(seller));
        return result;
    }

    private JsonObject sellerDelete(JsonObject request) throws CustomException {
        sellerManager.delete(request.getString("sellerId"));
        return new JsonObject();
    }

    private JsonObject sellerCount(JsonObject request) throws CustomException {
        DOCountRequest countRequest = gson.fromJson(request.encode(), DOCountRequest.class);
        DOListCountResult result = sellerManager.count(request.getString("userId"), countRequest.getFilterData());
        return new JsonObject(gson.toJson(result));
    }

    private JsonArray sellerList(JsonObject request) throws CustomException {
        DOListRequest listRequest = gson.fromJson(request.encode(), DOListRequest.class);
        ArrayList<DOSellerListItem> result = sellerManager.list(request.getString("userId"), listRequest.getSkip(), listRequest.getLimit(), listRequest.getFilterData(), listRequest.getOrderFields(), listRequest.isDescending());
        return new JsonArray(gson.toJson(result));
    }

    private JsonObject sellerSetStatus(JsonObject request) throws CustomException {
        sellerManager.setStatus(request.getString("sellerId"), request.getString("status", ""));
        return new JsonObject();
    }

    private JsonObject sellerGetStatus(JsonObject request) throws CustomException {
        DOStatusDetail seller = sellerManager.getStatus(request.getString("sellerId"));
        JsonObject result = new JsonObject(gson.toJson(seller));
        return result;
    }

}
