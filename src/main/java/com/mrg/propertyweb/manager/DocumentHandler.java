/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.manager;

import com.mrg.propertyweb.exceptions.AuthorizationFailedException;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.InvalidInputException;
import com.mrg.propertyweb.util.DataUtil;
import com.mrg.propertyweb.util.EventBusMessageUtil;
import com.mrg.propertyweb.util.JwtTokenUtil;
import com.mrg.propertyweb.vertx.util.ErrorResponse;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.DeliveryOptions;
import io.vertx.core.http.HttpServerResponse;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.FileUpload;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;
import io.vertx.ext.web.handler.BodyHandler;
import io.vertx.ext.web.handler.JWTAuthHandler;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 *
 * @author Suranga
 */
public class DocumentHandler {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    Vertx vertx;
    Router router;
    Router subRouter;
    String mountPoint = "/documents";
    final String EB_ADDRESS = "mrg.propertyweb.document";
    DeliveryOptions deliveryOptions;

    public DocumentHandler(Vertx vertx, Router router) {
        this.vertx = vertx;
        this.router = router;

        deliveryOptions = new DeliveryOptions();
        deliveryOptions.setSendTimeout(1000 * 1200);

        subRouter = Router.router(vertx);
        subRouter.route().handler(BodyHandler.create());

        subRouter.route(mountPoint + "/*").handler(JWTAuthHandler.create(new JwtTokenUtil().getAuthProvider()));
        subRouter.route(mountPoint + "/*").handler(this::extractUserDetails);

        subRouter.post(mountPoint + "/").handler(ctx -> authorize(ctx, "create")).handler(this::handleCreateDocument);
        subRouter.put(mountPoint + "/").handler(ctx -> authorize(ctx, "update")).handler(this::handleUpdateDocument);
        subRouter.put(mountPoint + "/:documentId/accept").handler(ctx -> authorize(ctx, "accept")).handler(this::handleAcceptDocument);
        subRouter.put(mountPoint + "/:documentId/reject").handler(ctx -> authorize(ctx, "reject")).handler(this::handleRejectDocument);
        subRouter.get(mountPoint + "/:documentId").handler(ctx -> authorize(ctx, "get")).handler(this::handleGetDocument);
        subRouter.delete(mountPoint + "/:documentId").handler(ctx -> authorize(ctx, "get")).handler(this::handleDeleteDocument);
        subRouter.post(mountPoint + "/list").handler(ctx -> authorize(ctx, "list")).handler(this::handleDocumentList);
        subRouter.post(mountPoint + "/count").handler(ctx -> authorize(ctx, "count")).handler(this::handleDocumentCount);
        subRouter.post(mountPoint + "/:documentId/upload").handler(ctx -> authorize(ctx, "upload")).handler(this::handleDocumentUpload);
        subRouter.put(mountPoint + "/:documentId/set_status").handler(ctx -> authorize(ctx, "set_status")).handler(this::handleSetDocumentStatus);
        subRouter.put(mountPoint + "/:documentId/clear").handler(ctx -> authorize(ctx, "clear")).handler(this::handleDocumentClear);
    }

    public Router getSubRouter() {
        return subRouter;
    }

    private void extractUserDetails(RoutingContext ctx) {
        if (ctx.user() != null) {
            String userId = ctx.user().principal().getString("sub");
            String roles = ctx.user().principal().getString("aud");
            logger.debug("userId : " + userId + " | roles : " + roles);
            ctx.queryParams().add("userId", userId);
            ctx.queryParams().add("roles", roles);
        } else {
            logger.debug("ctx.user() null .........................................");
        }
        ctx.next();

    }

    private boolean roleCheck(String method, JsonArray roles) {
        boolean result = false;

        switch (method) {
            case "create":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE));
                break;
            case "update":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE));
                break;
            case "get":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;
            case "delete":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;
            case "count":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;
            case "list":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;
            case "accept":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;
            case "reject":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;
            case "upload":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;
            case "set_status":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;
            case "clear":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;

            default:
                System.out.println("not implemented");
        }
        //return result;
        return true;

    }

    private void authorize(RoutingContext ctx, String method) {
        String rolesStr = ctx.queryParams().get("roles");
        JsonArray roles = new JsonArray(rolesStr);
        boolean authorized = roleCheck(method, roles);
        if (authorized) {
            ctx.next();
        } else {
            ErrorResponse.errorResponse(ctx, new AuthorizationFailedException("You don't have permission to access this resource."), 403);
        }

    }

    private void handleCreateDocument(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String uploadedFileName = null;
        String contentType = null;
        JsonObject reqObj = new JsonObject();
        String referenceId = ctx.request().getParam("referenceId");
        String name = ctx.request().getParam("name");
        String description = ctx.request().getParam("description");
        String type = ctx.request().getParam("type");
        String mediaType = ctx.request().getParam("mediaType");
        String sortIndexStr = ctx.request().getParam("sortIndex");
        int sortIndex = 0;
        if (sortIndexStr != null && !sortIndexStr.isEmpty()) {
            sortIndex = Integer.parseInt(sortIndexStr);
        }
        reqObj.put("referenceId", referenceId);
        reqObj.put("name", name);
        reqObj.put("description", description);
        reqObj.put("type", type);
        reqObj.put("mediaType", mediaType);
        reqObj.put("sortIndex", sortIndex);
        try {
            if (!ctx.fileUploads().isEmpty()) {
                //file uploaded
                List<String> allowedTypes = new ArrayList<>();
                String allowedTypesStr = DataUtil.ALLOWED_TYPES_STR;
                logger.debug("Allowed Media Types: " + allowedTypesStr);
                if (allowedTypesStr != null) {
                    allowedTypesStr = allowedTypesStr.trim();
                    if (!allowedTypesStr.isEmpty()) {
                        try {
                            allowedTypes = Arrays.asList(allowedTypesStr.split(","));
                        } catch (Exception e) {
                            logger.error("Invalid allwed type configuration");
                            throw new InvalidInputException("Invalid allwed type configuration");
                        }
                    }
                }
                for (FileUpload f : ctx.fileUploads()) {
                    logger.debug("File uploaded to tmp directory");
                    uploadedFileName = f.uploadedFileName();
                    contentType = f.contentType();
                    String[] contentTypeData = contentType.split("/");
                    logger.debug("Filename:" + f.fileName() + "  Size:" + f.size() + "  type:" + f.contentType());
                    //check allowed file type                 
                    if (!allowedTypes.contains(contentTypeData[1])) {
                        logger.error("Invalid File type");
                        throw new InvalidInputException("Invalid File type");
                    }
                }

                if (uploadedFileName == null) {
                    throw new InvalidInputException("Invalid Not Found");
                }

                reqObj.put("uploadedFileName", uploadedFileName);
                reqObj.put("contentType", contentType);

            }
            JsonObject msg = EventBusMessageUtil.buildMessage("document.create", reqObj);
            final String fileName = uploadedFileName;
            vertx.eventBus().request(EB_ADDRESS, msg, deliveryOptions, res -> {
                if (res.succeeded()) {
                    JsonObject msgResult = (JsonObject) res.result().body();
                    if (msgResult.getBoolean("success")) {
                        if (fileName != null) {
                            cleanFile(ctx, fileName);
                        }
                        response.putHeader("content-type", "application/json").end(msgResult.getJsonObject("data").encodePrettily());
                    } else {
                        if (fileName != null) {
                            cleanFile(ctx, fileName);
                        }
                        ErrorResponse.errorResponse(ctx, msgResult.getJsonObject("fault"), 400);
                    }
                } else {
                    if (fileName != null) {
                        cleanFile(ctx, fileName);
                    }
                    ErrorResponse.internalError(ctx, res.cause());
                }
            });

        } catch (CustomException ex) {
            if (uploadedFileName != null) {
                cleanFile(ctx, uploadedFileName);
            }
            logger.error("Exception. Create->" + ex.getMessage());
            ErrorResponse.errorResponse(ctx, ex);
        } catch (Exception ex) {
            logger.error("Exception. Create->" + ex.getMessage());
            ErrorResponse.errorResponse(ctx, new InvalidInputException(ex.getMessage()));
        }

    }

    private void handleUpdateDocument(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("document.update", reqObj);
        vertx.eventBus().request(EB_ADDRESS, msg, deliveryOptions, res -> {
            if (res.succeeded()) {
                JsonObject msgResult = (JsonObject) res.result().body();
                if (msgResult.getBoolean("success")) {
                    response.putHeader("content-type", "application/json").end(msgResult.getJsonObject("data").encodePrettily());
                } else {
                    ErrorResponse.errorResponse(ctx, msgResult.getJsonObject("fault"), 400);
                }
            } else {
                ErrorResponse.internalError(ctx, res.cause());
            }
        });

    }

    private void handleAcceptDocument(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String documentId = ctx.request().getParam("documentId");
        JsonObject reqObj = new JsonObject();
        reqObj.put("documentId", documentId);
        JsonObject msg = EventBusMessageUtil.buildMessage("document.accept", reqObj);
        vertx.eventBus().request(EB_ADDRESS, msg, deliveryOptions, res -> {
            if (res.succeeded()) {
                JsonObject msgResult = (JsonObject) res.result().body();
                if (msgResult.getBoolean("success")) {
                    response.putHeader("content-type", "application/json").end(msgResult.getJsonObject("data").encodePrettily());
                } else {
                    ErrorResponse.errorResponse(ctx, msgResult.getJsonObject("fault"), 400);
                }
            } else {
                ErrorResponse.internalError(ctx, res.cause());
            }
        });

    }

    private void handleRejectDocument(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String documentId = ctx.request().getParam("documentId");
        JsonObject reqObj = ctx.body().asJsonObject();
        reqObj.put("documentId", documentId);
        JsonObject msg = EventBusMessageUtil.buildMessage("document.reject", reqObj);
        vertx.eventBus().request(EB_ADDRESS, msg, deliveryOptions, res -> {
            if (res.succeeded()) {
                JsonObject msgResult = (JsonObject) res.result().body();
                if (msgResult.getBoolean("success")) {
                    response.putHeader("content-type", "application/json").end(msgResult.getJsonObject("data").encodePrettily());
                } else {
                    ErrorResponse.errorResponse(ctx, msgResult.getJsonObject("fault"), 400);
                }
            } else {
                ErrorResponse.internalError(ctx, res.cause());
            }
        });

    }

    private void handleGetDocument(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String documentId = ctx.request().getParam("documentId");
        JsonObject reqObj = new JsonObject();
        reqObj.put("documentId", documentId);
        JsonObject msg = EventBusMessageUtil.buildMessage("document.get", reqObj);
        vertx.eventBus().request(EB_ADDRESS, msg, deliveryOptions, res -> {
            if (res.succeeded()) {
                JsonObject msgResult = (JsonObject) res.result().body();
                if (msgResult.getBoolean("success")) {
                    response.putHeader("content-type", "application/json").end(msgResult.getJsonObject("data").encodePrettily());
                } else {
                    ErrorResponse.errorResponse(ctx, msgResult.getJsonObject("fault"), 400);
                }
            } else {
                ErrorResponse.internalError(ctx, res.cause());
            }
        });

    }

    private void handleDeleteDocument(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String documentId = ctx.request().getParam("documentId");
        JsonObject reqObj = new JsonObject();
        reqObj.put("documentId", documentId);
        JsonObject msg = EventBusMessageUtil.buildMessage("document.delete", reqObj);
        vertx.eventBus().request(EB_ADDRESS, msg, deliveryOptions, res -> {
            if (res.succeeded()) {
                JsonObject msgResult = (JsonObject) res.result().body();
                if (msgResult.getBoolean("success")) {
                    response.setStatusCode(204).end();
                } else {
                    ErrorResponse.errorResponse(ctx, msgResult.getJsonObject("fault"), 400);
                }
            } else {
                ErrorResponse.internalError(ctx, res.cause());
            }
        });

    }

    private void handleDocumentList(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("document.list", reqObj);
        vertx.eventBus().request(EB_ADDRESS, msg, deliveryOptions, res -> {
            if (res.succeeded()) {
                JsonObject msgResult = (JsonObject) res.result().body();
                if (msgResult.getBoolean("success")) {
                    response.putHeader("content-type", "application/json").end(msgResult.getJsonArray("data").encodePrettily());
                } else {
                    ErrorResponse.errorResponse(ctx, msgResult.getJsonObject("fault"), 400);
                }
            } else {
                logger.error(res.cause().getMessage());
                ErrorResponse.internalError(ctx, res.cause());
            }
        });
    }

    private void handleDocumentCount(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("document.count", reqObj);
        vertx.eventBus().request(EB_ADDRESS, msg, deliveryOptions, res -> {
            if (res.succeeded()) {
                JsonObject msgResult = (JsonObject) res.result().body();
                if (msgResult.getBoolean("success")) {
                    response.putHeader("content-type", "application/json").end(msgResult.getJsonObject("data").encodePrettily());
                } else {
                    ErrorResponse.errorResponse(ctx, msgResult.getJsonObject("fault"), 400);
                }
            } else {
                logger.error(res.cause().getMessage());
                ErrorResponse.internalError(ctx, res.cause());
            }
        });
    }

    private void handleDocumentUpload(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String mediaType = ctx.request().getParam("mediaType");
        String uploadedFileName = null;
        String contentType = null;
        try {
            if (ctx.fileUploads().isEmpty()) {
                ErrorResponse.internalError(ctx, new InvalidInputException("Invalid file. No file uploaded. Check the attached file."));
            } else {
                //file uploaded
                List<String> allowedTypes = new ArrayList<>();
                String allowedTypesStr = DataUtil.ALLOWED_TYPES_STR;
                logger.debug("Allowed Media Types: " + allowedTypesStr);
                if (allowedTypesStr != null) {
                    allowedTypesStr = allowedTypesStr.trim();
                    if (!allowedTypesStr.isEmpty()) {
                        try {
                            allowedTypes = Arrays.asList(allowedTypesStr.split(","));
                        } catch (Exception e) {
                            logger.error("Invalid allwed type configuration");
                            throw new InvalidInputException("Invalid allwed type configuration");
                        }
                    }
                }
                for (FileUpload f : ctx.fileUploads()) {
                    logger.debug("File uploaded to tmp directory");
                    uploadedFileName = f.uploadedFileName();
                    contentType = f.contentType();
                    String[] contentTypeData = contentType.split("/");
                    logger.debug("Filename:" + f.fileName() + "  Size:" + f.size() + "  type:" + f.contentType());
                    //check allowed file type                 
                    if (!allowedTypes.contains(contentTypeData[1])) {
                        logger.error("Invalid File type");
                        throw new InvalidInputException("Invalid File type");
                    }
                }

                if (uploadedFileName == null) {
                    throw new InvalidInputException("Invalid Not Found");
                }

                final String fileName = uploadedFileName;
                String documentId = ctx.request().getParam("documentId");
                JsonObject reqObj = new JsonObject();
                reqObj.put("documentId", documentId);
                reqObj.put("uploadedFileName", uploadedFileName);
                reqObj.put("contentType", contentType);
                reqObj.put("mediaType", mediaType);
                JsonObject msg = EventBusMessageUtil.buildMessage("document.upload", reqObj);
                vertx.eventBus().request(EB_ADDRESS, msg, deliveryOptions, res -> {
                    if (res.succeeded()) {
                        JsonObject msgResult = (JsonObject) res.result().body();
                        if (msgResult.getBoolean("success")) {
                            cleanFile(ctx, fileName);
                            response.putHeader("content-type", "application/json").end(msgResult.getJsonObject("data").encodePrettily());
                        } else {
                            cleanFile(ctx, fileName);
                            ErrorResponse.errorResponse(ctx, msgResult.getJsonObject("fault"), 400);
                        }
                    } else {
                        cleanFile(ctx, fileName);
                        ErrorResponse.internalError(ctx, res.cause());
                    }
                });

            }
        } catch (CustomException ex) {
            cleanFile(ctx, uploadedFileName);
            logger.error("Exception. Upload->" + ex.getMessage());
            ErrorResponse.errorResponse(ctx, ex);
        } catch (Exception ex) {
            logger.error("Exception. Upload->" + ex.getMessage());
            ErrorResponse.errorResponse(ctx, new InvalidInputException(ex.getMessage()));
        }

    }

    private void cleanFile(RoutingContext ctx, String uploadedFileNameValue) {
        if (uploadedFileNameValue != null) {
            ctx.vertx().fileSystem().delete(uploadedFileNameValue, handleResult -> {
                if (handleResult.succeeded()) {
                    System.out.println("clean file......");
                } else {
                    System.out.println(handleResult.cause().getMessage());
                    System.out.println("clean error......");
                }
            });
        }
    }

    private void handleSetDocumentStatus(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String documentId = ctx.request().getParam("documentId");
        JsonObject reqObj = ctx.body().asJsonObject();
        reqObj.put("documentId", documentId);
        JsonObject msg = EventBusMessageUtil.buildMessage("document.set_status", reqObj);
        vertx.eventBus().request(EB_ADDRESS, msg, deliveryOptions, res -> {
            if (res.succeeded()) {
                JsonObject msgResult = (JsonObject) res.result().body();
                if (msgResult.getBoolean("success")) {
                    response.setStatusCode(204).end();
                } else {
                    ErrorResponse.errorResponse(ctx, msgResult.getJsonObject("fault"), 400);
                }
            } else {
                ErrorResponse.internalError(ctx, res.cause());
            }
        });
    }

    private void handleDocumentClear(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String documentId = ctx.request().getParam("documentId");
        JsonObject reqObj = new JsonObject();
        reqObj.put("documentId", documentId);
        JsonObject msg = EventBusMessageUtil.buildMessage("document.clear", reqObj);
        vertx.eventBus().request(EB_ADDRESS, msg, deliveryOptions, res -> {
            if (res.succeeded()) {
                JsonObject msgResult = (JsonObject) res.result().body();
                if (msgResult.getBoolean("success")) {
                    response.setStatusCode(204).end();
                } else {
                    ErrorResponse.errorResponse(ctx, msgResult.getJsonObject("fault"), 400);
                }
            } else {
                ErrorResponse.internalError(ctx, res.cause());
            }
        });
    }
}
