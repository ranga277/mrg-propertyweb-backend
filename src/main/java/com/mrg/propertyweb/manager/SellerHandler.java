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
public class SellerHandler {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    Vertx vertx;
    Router router;
    Router subRouter;
    String mountPoint = "/sellers";
    final String EB_ADDRESS = "mrg.propertyweb.seller";
    DeliveryOptions deliveryOptions;

    public SellerHandler(Vertx vertx, Router router) {
        this.vertx = vertx;
        this.router = router;

        deliveryOptions = new DeliveryOptions();
        deliveryOptions.setSendTimeout(1000 * 120);

        subRouter = Router.router(vertx);
        subRouter.route().handler(BodyHandler.create());

        subRouter.route(mountPoint + "/*").handler(JWTAuthHandler.create(new JwtTokenUtil().getAuthProvider()));
        subRouter.route(mountPoint + "/*").handler(this::extractUserDetails);

        subRouter.post(mountPoint + "/").handler(ctx -> authorize(ctx, "create")).handler(this::handleCreateSeller);
        subRouter.put(mountPoint + "/").handler(ctx -> authorize(ctx, "update")).handler(this::handleUpdateSeller);
        subRouter.get(mountPoint + "/:sellerId").handler(ctx -> authorize(ctx, "get")).handler(this::handleGetSeller);
        subRouter.delete(mountPoint + "/:sellerId").handler(ctx -> authorize(ctx, "delete")).handler(this::handleDeleteSeller);
        subRouter.post(mountPoint + "/list").handler(ctx -> authorize(ctx, "list")).handler(this::handleSellerList);
        subRouter.post(mountPoint + "/count").handler(ctx -> authorize(ctx, "count")).handler(this::handleSellerCount);
        subRouter.put(mountPoint + "/:sellerId/set_status").handler(ctx -> authorize(ctx, "set_status")).handler(this::handleSellerSetStatus);
        subRouter.get(mountPoint + "/:sellerId/get_status").handler(ctx -> authorize(ctx, "get_status")).handler(ctx -> authorize(ctx, "create")).handler(this::handleSellerGetStatus);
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
            case "set_status":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;
            case "get_status":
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

    private void handleCreateSeller(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String userId = ctx.queryParams().get("userId");
        JsonObject reqObj = ctx.body().asJsonObject();
        reqObj.put("userId", userId);
        JsonObject msg = EventBusMessageUtil.buildMessage("seller.create", reqObj);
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

    private void handleUpdateSeller(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("seller.update", reqObj);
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

    private void handleGetSeller(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String sellerId = ctx.request().getParam("sellerId");
        JsonObject reqObj = new JsonObject();
        reqObj.put("sellerId", sellerId);
        JsonObject msg = EventBusMessageUtil.buildMessage("seller.get", reqObj);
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

    private void handleDeleteSeller(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String sellerId = ctx.request().getParam("sellerId");
        JsonObject reqObj = new JsonObject();
        reqObj.put("sellerId", sellerId);
        JsonObject msg = EventBusMessageUtil.buildMessage("seller.delete", reqObj);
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

    private void handleSellerList(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String userId = ctx.queryParams().get("userId");
        JsonObject reqObj = ctx.body().asJsonObject();
        reqObj.put("userId", userId);
        JsonObject msg = EventBusMessageUtil.buildMessage("seller.list", reqObj);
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

    private void handleSellerCount(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String userId = ctx.queryParams().get("userId");
        JsonObject reqObj = ctx.body().asJsonObject();
        reqObj.put("userId", userId);
        JsonObject msg = EventBusMessageUtil.buildMessage("seller.count", reqObj);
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

    private void handleSellerSetStatus(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String sellerId = ctx.request().getParam("sellerId");
        JsonObject reqObj = ctx.body().asJsonObject();
        reqObj.put("sellerId", sellerId);
        JsonObject msg = EventBusMessageUtil.buildMessage("seller.set_status", reqObj);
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

    private void handleSellerGetStatus(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String sellerId = ctx.request().getParam("sellerId");
        JsonObject reqObj = new JsonObject();
        reqObj.put("sellerId", sellerId);
        JsonObject msg = EventBusMessageUtil.buildMessage("seller.get_status", reqObj);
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
}
