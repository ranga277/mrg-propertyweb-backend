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
import com.mrg.propertyweb.base.DocumentManager;
import com.mrg.propertyweb.dataobject.DODocument;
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
public class DocumentVerticle extends AbstractVerticle {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    final String EB_ADDRESS = "mrg.propertyweb.document";
    DocumentManager documentManager;
    Gson gson = new Gson();

    @Override
    public void start(Promise<Void> startPromise) throws Exception {

        documentManager = new DocumentManager(DBManager.getInstance().getFactory());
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

                case "document.create":
                    result = documentCreate(req.getJsonObject("data"));
                    break;
                case "document.update":
                    result = documentUpdate(req.getJsonObject("data"));
                    break;
                case "document.accept":
                    result = documentAccept(req.getJsonObject("data"));
                    break;
                case "document.reject":
                    result = documentReject(req.getJsonObject("data"));
                    break;
                case "document.delete":
                    result = documentDelete(req.getJsonObject("data"));
                    break;
                case "document.get":
                    result = documentGet(req.getJsonObject("data"));
                    break;
                case "document.count":
                    result = documentCount(req.getJsonObject("data"));
                    break;
                case "document.list":
                    result = documentList(req.getJsonObject("data"));
                    break;
                case "document.upload":
                    result = documentUpload(req.getJsonObject("data"));
                    break;
                case "document.set_status":
                    result = documentSetStatus(req.getJsonObject("data"));
                    break;
                case "document.clear":
                    result = documentClear(req.getJsonObject("data"));
                    break;
                default:
                    throw new InvalidInputException("Invalid result");
            }
        } catch (CustomException ex) {

            throw ex;

        }
        return result;
    }

    private JsonObject documentCreate(JsonObject request) throws CustomException {
        DODocument document = gson.fromJson(request.encode(), DODocument.class);
        DODocument result = documentManager.create(document, request.getString("uploadedFileName"), request.getString("contentType"));
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject documentUpdate(JsonObject request) throws CustomException {
        DODocument document = gson.fromJson(request.encode(), DODocument.class);
        DODocument result = documentManager.update(document);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject documentAccept(JsonObject request) throws CustomException {
        DODocument document = documentManager.accept(request.getString("documentId"));
        JsonObject result = new JsonObject(gson.toJson(document));
        return result;
    }

    private JsonObject documentReject(JsonObject request) throws CustomException {
        DODocument document = documentManager.reject(request.getString("documentId"), request.getString("remark"));
        JsonObject result = new JsonObject(gson.toJson(document));
        return result;
    }

    private JsonObject documentDelete(JsonObject request) throws CustomException {
        documentManager.delete(request.getString("documentId"));
        return new JsonObject();
    }

    private JsonObject documentGet(JsonObject request) throws CustomException {
        DODocument document = documentManager.get(request.getString("documentId"));
        JsonObject result = new JsonObject(gson.toJson(document));
        return result;
    }

    private JsonObject documentCount(JsonObject request) throws CustomException {
        DOCountRequest countRequest = gson.fromJson(request.encode(), DOCountRequest.class);
        DOListCountResult result = documentManager.count(countRequest.getFilterData());
        return new JsonObject(gson.toJson(result));
    }

    private JsonArray documentList(JsonObject request) throws CustomException {
        DOListRequest listRequest = gson.fromJson(request.encode(), DOListRequest.class);
        ArrayList<DODocument> result = documentManager.list(listRequest.getSkip(), listRequest.getLimit(), listRequest.getFilterData(), listRequest.getOrderFields(), listRequest.isDescending());
        return new JsonArray(gson.toJson(result));
    }

    private JsonObject documentUpload(JsonObject request) throws CustomException {
        DODocument result = documentManager.upload(request.getString("documentId"), request.getString("uploadedFileName"), request.getString("contentType"), request.getString("mediaType", ""));
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject documentSetStatus(JsonObject request) throws CustomException {
        documentManager.setStatus(request.getString("documentId"), request.getString("status", ""));
        return new JsonObject();
    }

    private JsonObject documentClear(JsonObject request) throws CustomException {
        documentManager.clear(request.getString("documentId"));
        return new JsonObject();
    }

}
