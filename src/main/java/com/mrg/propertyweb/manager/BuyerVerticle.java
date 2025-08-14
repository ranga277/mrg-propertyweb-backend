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
import com.mrg.propertyweb.base.BuyerManager;
import com.mrg.propertyweb.dataobject.DOBuyer;
import com.mrg.propertyweb.dataobject.DOBuyerListItem;
import com.mrg.propertyweb.dataobject.DOBuyerRequirement;
import com.mrg.propertyweb.dataobject.DOBuyerRequirementShare;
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
public class BuyerVerticle extends AbstractVerticle {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    final String EB_ADDRESS = "mrg.propertyweb.buyer";
    BuyerManager buyerManager;
    Gson gson = new Gson();

    @Override
    public void start(Promise<Void> startPromise) throws Exception {

        buyerManager = new BuyerManager(DBManager.getInstance().getFactory());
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

                case "buyer.create":
                    result = buyerCreate(req.getJsonObject("data"));
                    break;
                case "buyer.update":
                    result = buyerUpdate(req.getJsonObject("data"));
                    break;
                case "buyer.get":
                    result = buyerGet(req.getJsonObject("data"));
                    break;
                case "buyer.set_status":
                    result = setBuyerStatus(req.getJsonObject("data"));
                    break;
                case "buyer.delete":
                    result = buyerDelete(req.getJsonObject("data"));
                    break;
                case "buyer.count":
                    result = buyerCount(req.getJsonObject("data"));
                    break;
                case "buyer.list":
                    result = buyerList(req.getJsonObject("data"));
                    break;
                case "buyer.get_status":
                    result = buyerGetStatus(req.getJsonObject("data"));
                    break;
                case "buyer_requirement.create":
                    result = buyerRequirementCreate(req.getJsonObject("data"));
                    break;
                case "buyer_requirement.update":
                    result = buyerRequirementUpdate(req.getJsonObject("data"));
                    break;
                case "buyer_requirement.get":
                    result = buyerRequirementGet(req.getJsonObject("data"));
                    break;
                case "buyer_requirement.delete":
                    result = buyerRequirementDelete(req.getJsonObject("data"));
                    break;
                case "buyer_requirement.list":
                    result = buyerRequirementList(req.getJsonObject("data"));
                    break;
                case "buyer_requirement.count":
                    result = buyerRequirementCount(req.getJsonObject("data"));
                    break;
                case "buyer_requirement.match_list_by_id":
                    result = buyerRequirementMatchListById(req.getJsonObject("data"));
                    break;
                case "buyer_requirement.match_list":
                    result = buyerRequirementMatchList(req.getJsonObject("data"));
                    break;
                case "buyer_requirement.match_count":
                    result = buyerRequirementMatchCount(req.getJsonObject("data"));
                    break;
                case "buyer_requirement.share":
                    result = buyerRequirementShare(req.getJsonObject("data"));
                    break;
                case "buyer_requirement.share_interest":
                    result = buyerRequirementShareInterest(req.getJsonObject("data"));
                    break;
                case "buyer_requirement.share_list":
                    result = buyerRequirementShareList(req.getJsonObject("data"));
                    break;

                default:
                    throw new InvalidInputException("Invalid result");
            }
        } catch (CustomException ex) {

            throw ex;

        }
        return result;
    }

    private JsonObject buyerCreate(JsonObject request) throws CustomException {
        DOBuyer buyer = gson.fromJson(request.encode(), DOBuyer.class);
        DOBuyer result = buyerManager.create(buyer);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject buyerUpdate(JsonObject request) throws CustomException {
        DOBuyer updateRequest = gson.fromJson(request.encode(), DOBuyer.class);
        DOBuyer buyer = buyerManager.update(updateRequest);
        JsonObject result = new JsonObject(gson.toJson(buyer));
        return result;
    }

    private JsonObject buyerGet(JsonObject request) throws CustomException {
        DOBuyer buyer = buyerManager.get(request.getString("buyerId"));
        JsonObject result = new JsonObject(gson.toJson(buyer));
        return result;
    }

    private JsonObject setBuyerStatus(JsonObject request) throws CustomException {
        buyerManager.setStatus(request.getString("buyerId"), request.getString("status", ""));
        return new JsonObject();
    }

    private JsonObject buyerDelete(JsonObject request) throws CustomException {
        buyerManager.delete(request.getString("buyerId"));
        return new JsonObject();
    }

    private JsonObject buyerCount(JsonObject request) throws CustomException {
        DOCountRequest countRequest = gson.fromJson(request.encode(), DOCountRequest.class);
        DOListCountResult result = buyerManager.count(countRequest.getFilterData());
        return new JsonObject(gson.toJson(result));
    }

    private JsonArray buyerList(JsonObject request) throws CustomException {
        DOListRequest listRequest = gson.fromJson(request.encode(), DOListRequest.class);
        ArrayList<DOBuyerListItem> result = buyerManager.list(listRequest.getSkip(), listRequest.getLimit(), listRequest.getFilterData(), listRequest.getOrderFields(), listRequest.isDescending());
        return new JsonArray(gson.toJson(result));
    }

    private JsonObject buyerGetStatus(JsonObject request) throws CustomException {
        DOStatusDetail buyer = buyerManager.getStatus(request.getString("buyerId"));
        JsonObject result = new JsonObject(gson.toJson(buyer));
        return result;
    }

    private JsonObject buyerRequirementCreate(JsonObject request) throws CustomException {
        JsonObject result = buyerManager.createBuyerRequirement(request);
        return result;
    }

    private JsonObject buyerRequirementUpdate(JsonObject request) throws CustomException {
        JsonObject result = buyerManager.updateBuyerRequirement(request);
        return result;
    }

    private JsonObject buyerRequirementGet(JsonObject request) throws CustomException {
        JsonObject buyerRequirement = buyerManager.getBuyerRequirement(request.getString("buyerRequirementId"));
        return buyerRequirement;
    }

    private JsonObject buyerRequirementDelete(JsonObject request) throws CustomException {
        buyerManager.deleteBuyerRequirement(request.getString("buyerRequirementId"));
        return new JsonObject();
    }

    private JsonArray buyerRequirementList(JsonObject request) throws CustomException {
        DOListRequest listRequest = gson.fromJson(request.encode(), DOListRequest.class);
        ArrayList<DOBuyerRequirement> result = buyerManager.buyerRequirementList(request.getString("buyerId"), listRequest.getSkip(), listRequest.getLimit(), listRequest.getFilterData(), listRequest.getOrderFields(), listRequest.isDescending());
        return new JsonArray(gson.toJson(result));
    }

    private JsonObject buyerRequirementCount(JsonObject request) throws CustomException {
        DOCountRequest countRequest = gson.fromJson(request.encode(), DOCountRequest.class);
        DOListCountResult result = buyerManager.buyerRequirementcount(request.getString("buyerId"), countRequest.getFilterData());
        return new JsonObject(gson.toJson(result));
    }

    private JsonArray buyerRequirementMatchListById(JsonObject request) throws CustomException {
        DOListRequest listRequest = gson.fromJson(request.encode(), DOListRequest.class);
        return buyerManager.buyerRequirementMatchList(request.getString("buyerRequirementId"), listRequest.getSkip(), listRequest.getLimit(), listRequest.getFilterData(), listRequest.getOrderFields(), listRequest.isDescending());
    }

    private JsonObject buyerRequirementMatchCount(JsonObject request) throws CustomException {
        DOListRequest listRequest = gson.fromJson(request.encode(), DOListRequest.class);
        System.out.println(listRequest.getFilterData());
        DOListCountResult result = buyerManager.buyerRequirementMatchCount(request.getString("buyerRequirementId"), listRequest.getFilterData());
        return new JsonObject(gson.toJson(result));
    }

    private JsonArray buyerRequirementMatchList(JsonObject request) throws CustomException {
        DOListRequest listRequest = gson.fromJson(request.encode(), DOListRequest.class);
        return buyerManager.buyerRequirementMatchList(request, listRequest.getSkip(), listRequest.getLimit(), listRequest.getFilterData(), listRequest.getOrderFields(), listRequest.isDescending());
    }

    private JsonObject buyerRequirementShare(JsonObject request) throws CustomException {

        DOBuyerRequirementShare buyerRequirementShare = gson.fromJson(request.encode(), DOBuyerRequirementShare.class);
        buyerManager.buyerRequirementShare(request.getString("buyerRequirementId"), buyerRequirementShare);
        return new JsonObject();
    }

    private JsonObject buyerRequirementShareInterest(JsonObject request) throws CustomException {
        if (request.getString("interest") == null) {
            throw new InvalidInputException("Invalid input data");
        }
        buyerManager.buyerRequirementShareInterest(request.getString("buyerRequirementId"), request.getString("pid"), request.getBoolean("interest"));
        return new JsonObject();
    }

    private JsonArray buyerRequirementShareList(JsonObject request) throws CustomException {
        return buyerManager.buyerRequirementShareList(request.getString("buyerRequirementId"));
    }

}
