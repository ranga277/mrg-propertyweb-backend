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
 * @author Yohan
 */
public class CommunicationTrailHandler {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    Vertx vertx;
    Router router;
    Router subRouter;
    String mountPoint = "/communication_trails";
    final String EB_ADDRESS = "mrg.propertyweb.communication_trail";
    DeliveryOptions deliveryOptions;

    public CommunicationTrailHandler(Vertx vertx, Router router) {
        this.vertx = vertx;
        this.router = router;

        deliveryOptions = new DeliveryOptions();
        deliveryOptions.setSendTimeout(1000 * 120);

        subRouter = Router.router(vertx);
        subRouter.route().handler(BodyHandler.create());

        subRouter.route(mountPoint + "/*").handler(JWTAuthHandler.create(new JwtTokenUtil().getAuthProvider()));
        subRouter.route(mountPoint + "/*").handler(this::extractUserDetails);

        subRouter.post(mountPoint + "/").handler(ctx -> authorize(ctx, "create")).handler(this::handleCreateCommunicationTrail);
        subRouter.put(mountPoint + "/").handler(ctx -> authorize(ctx, "update")).handler(this::handleUpdateCommunicationTrail);
        subRouter.get(mountPoint + "/:communicationTrailId").handler(ctx -> authorize(ctx, "get")).handler(this::handleGetCommunicationTrail);
        subRouter.delete(mountPoint + "/:communicationTrailId").handler(ctx -> authorize(ctx, "delete")).handler(this::handleDeleteCommunicationTrail);
        subRouter.post(mountPoint + "/list").handler(ctx -> authorize(ctx, "list")).handler(this::handleCommunicationTrailList);
        subRouter.post(mountPoint + "/count").handler(ctx -> authorize(ctx, "count")).handler(this::handleCommunicationTrailCount);
        subRouter.post(mountPoint + "/property/:propertyId/list").handler(ctx -> authorize(ctx, "property_list")).handler(this::handleCommunicationTrailPropertyList);
        subRouter.post(mountPoint + "/property/:propertyId/count").handler(ctx -> authorize(ctx, "property_count")).handler(this::handleCommunicationTrailPropertyCount);

        subRouter.post(mountPoint + "/recording/:agentId/").handler(ctx -> authorize(ctx, "recording_upload")).handler(this::handleCommunicationTrailRecordingUpload);
        subRouter.post(mountPoint + "/recording/:agentId/list").handler(ctx -> authorize(ctx, "recording_list")).handler(this::handleCommunicationTrailRecordingList);
        subRouter.post(mountPoint + "/recording/:agentId/count").handler(ctx -> authorize(ctx, "recording_count")).handler(this::handleCommunicationTrailRecordingCount);

        subRouter.put(mountPoint + "/recording/:recordingId/attach").handler(ctx -> authorize(ctx, "recording_attach")).handler(this::handleCommunicationTrailRecordingAttach);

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
            case "property_list":
            case "property_count":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;
            case "recording_upload":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;
            case "recording_list":
            case "recording_count":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;
            case "recording_attach":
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

    private void handleCreateCommunicationTrail(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("communication_trail.create", reqObj);
        vertx.eventBus().request(EB_ADDRESS, msg, res -> {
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

    private void handleUpdateCommunicationTrail(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("communication_trail.update", reqObj);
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

    private void handleGetCommunicationTrail(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String communicationTrailId = ctx.request().getParam("communicationTrailId");
        JsonObject reqObj = new JsonObject();
        reqObj.put("communicationTrailId", communicationTrailId);
        JsonObject msg = EventBusMessageUtil.buildMessage("communication_trail.get", reqObj);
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

    private void handleDeleteCommunicationTrail(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String communicationTrailId = ctx.request().getParam("communicationTrailId");
        JsonObject reqObj = new JsonObject();
        reqObj.put("communicationTrailId", communicationTrailId);
        JsonObject msg = EventBusMessageUtil.buildMessage("communication_trail.delete", reqObj);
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

    private void handleCommunicationTrailList(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("communication_trail.list", reqObj);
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

    private void handleCommunicationTrailCount(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("communication_trail.count", reqObj);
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

    private void handleCommunicationTrailPropertyList(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        String propertyId = ctx.request().getParam("propertyId");
        reqObj.put("propertyId", propertyId);
        JsonObject msg = EventBusMessageUtil.buildMessage("communication_trail.property_list", reqObj);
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

    private void handleCommunicationTrailPropertyCount(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        String propertyId = ctx.request().getParam("propertyId");
        reqObj.put("propertyId", propertyId);
        JsonObject msg = EventBusMessageUtil.buildMessage("communication_trail.property_count", reqObj);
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

    private void handleCommunicationTrailRecordingUpload(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String uploadedFileName = null;
        String fileName = null;
        String contentType = null;
        JsonObject reqObj = new JsonObject();
        String agentId = ctx.request().getParam("agentId");
        reqObj.put("agentId", agentId);
        String mobileNumber = ctx.request().getParam("mobileNumber");
        reqObj.put("mobileNumber", mobileNumber);
        String contactName = ctx.request().getParam("contactName");
        reqObj.put("contactName", contactName);
        String note = ctx.request().getParam("note");
        reqObj.put("note", note);

        String ignored = ctx.request().getParam("ignored");
        if (ignored == null || ignored.isEmpty()) {
            ignored = "false";
        }
        reqObj.put("ignored", Boolean.valueOf(ignored));
        String callDuration = ctx.request().getParam("callDuration");
        if (callDuration == null || callDuration.isEmpty()) {
            callDuration = "0";
        }
        reqObj.put("callDuration", Integer.valueOf(callDuration));
        String callEndedAt = ctx.request().getParam("callEndedAt");
        if (callEndedAt == null || callEndedAt.isEmpty()) {
            callEndedAt = "0";
        }
        reqObj.put("callEndedAt", Long.valueOf(callEndedAt));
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
                    fileName = f.fileName();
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
                reqObj.put("fileName", fileName);
                reqObj.put("contentType", contentType);

            }
            JsonObject msg = EventBusMessageUtil.buildMessage("communication_trail.recording_upload", reqObj);
            final String ufileName = uploadedFileName;
            vertx.eventBus().request(EB_ADDRESS, msg, deliveryOptions, res -> {
                if (res.succeeded()) {
                    JsonObject msgResult = (JsonObject) res.result().body();
                    if (msgResult.getBoolean("success")) {
                        if (ufileName != null) {
                            cleanFile(ctx, ufileName);
                        }
                        response.putHeader("content-type", "application/json").end(msgResult.getJsonObject("data").encodePrettily());
                    } else {
                        if (ufileName != null) {
                            cleanFile(ctx, ufileName);
                        }
                        ErrorResponse.errorResponse(ctx, msgResult.getJsonObject("fault"), 400);
                    }
                } else {
                    if (ufileName != null) {
                        cleanFile(ctx, ufileName);
                    }
                    logger.error(res.cause().getMessage());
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

    private void handleCommunicationTrailRecordingList(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        String agentId = ctx.request().getParam("agentId");
        reqObj.put("agentId", agentId);
        JsonObject msg = EventBusMessageUtil.buildMessage("communication_trail.recording_list", reqObj);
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

    private void handleCommunicationTrailRecordingCount(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        String agentId = ctx.request().getParam("agentId");
        reqObj.put("agentId", agentId);
        JsonObject msg = EventBusMessageUtil.buildMessage("communication_trail.recording_count", reqObj);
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

    private void handleCommunicationTrailRecordingAttach(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        String recordingId = ctx.request().getParam("recordingId");
        reqObj.put("recordingId", recordingId);
        JsonObject msg = EventBusMessageUtil.buildMessage("communication_trail.recording_attach", reqObj);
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

}
