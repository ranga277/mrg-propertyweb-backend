/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.manager;

import com.mrg.propertyweb.exceptions.AuthorizationFailedException;
import com.mrg.propertyweb.util.DataUtil;
import com.mrg.propertyweb.util.EventBusMessageUtil;
import com.mrg.propertyweb.util.JwtTokenUtil;
import com.mrg.propertyweb.vertx.util.ErrorResponse;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.DeliveryOptions;
import io.vertx.core.http.HttpServerResponse;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;
import io.vertx.ext.web.handler.BodyHandler;
import io.vertx.ext.web.handler.JWTAuthHandler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 *
 * @author Suranga
 */
public class ApartmentProjectHandler {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    Vertx vertx;
    Router router;
    Router subRouter;
    String mountPoint = "/apartment_projects";
    final String EB_ADDRESS = "mrg.propertyweb.apartment_project";
    DeliveryOptions deliveryOptions;

    public ApartmentProjectHandler(Vertx vertx, Router router) {
        this.vertx = vertx;
        this.router = router;

        deliveryOptions = new DeliveryOptions();
        deliveryOptions.setSendTimeout(1000 * 120);

        subRouter = Router.router(vertx);
        subRouter.route().handler(BodyHandler.create());

        subRouter.route(mountPoint + "/*").handler(JWTAuthHandler.create(new JwtTokenUtil().getAuthProvider()));
        subRouter.route(mountPoint + "/*").handler(this::extractUserDetails);

        subRouter.post(mountPoint + "/").handler(ctx -> authorize(ctx, "apartment_project_create")).handler(this::handleCreateProject);
        subRouter.put(mountPoint + "/").handler(ctx -> authorize(ctx, "apartment_project_update")).handler(this::handleUpdateProject);
        subRouter.get(mountPoint + "/:pid").handler(ctx -> authorize(ctx, "apartment_project_get")).handler(this::handleGetProject);
        subRouter.delete(mountPoint + "/:pid").handler(ctx -> authorize(ctx, "apartment_project_delete")).handler(this::handleDeleteProject);
        subRouter.post(mountPoint + "/list").handler(ctx -> authorize(ctx, "apartment_project_list")).handler(this::handleProjectList);
        subRouter.post(mountPoint + "/count").handler(ctx -> authorize(ctx, "apartment_project_count")).handler(this::handleProjectCount);

        subRouter.post(mountPoint + "/common_facilities/").handler(ctx -> authorize(ctx, "common_facility_create")).handler(this::handleCreateCommonFacility);
        subRouter.post(mountPoint + "/common_facilities/list").handler(ctx -> authorize(ctx, "common_facility_list")).handler(this::handleCommonFacilityList);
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
            case "apartment_project_create":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE));
                break;
            case "apartment_project_update":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE));
                break;
            case "apartment_project_list":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;
            case "apartment_project_count":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;
            case "apartment_project_get":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;
            case "apartment_project_delete":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;
            case "common_facility_create":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE));
                break;
            case "common_facility_list":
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

    private void handleCreateProject(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("project.create", reqObj);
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

    private void handleUpdateProject(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("project.update", reqObj);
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

    private void handleGetProject(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String pid = ctx.request().getParam("pid");
        JsonObject reqObj = new JsonObject();
        reqObj.put("pid", pid);
        JsonObject msg = EventBusMessageUtil.buildMessage("project.get", reqObj);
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

    private void handleDeleteProject(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String pid = ctx.request().getParam("pid");
        JsonObject reqObj = new JsonObject();
        reqObj.put("pid", pid);
        JsonObject msg = EventBusMessageUtil.buildMessage("project.delete", reqObj);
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

    private void handleProjectList(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("project.list", reqObj);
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

    private void handleProjectCount(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("project.count", reqObj);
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

    private void handleCreateCommonFacility(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("project.common_facility_create", reqObj);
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

    private void handleCommonFacilityList(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("project.common_facility_list", reqObj);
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
}
