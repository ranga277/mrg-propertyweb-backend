/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.manager;

import com.mrg.propertyweb.util.EventBusMessageUtil;
import com.mrg.propertyweb.util.JwtTokenUtil;
import com.mrg.propertyweb.vertx.util.ErrorResponse;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.DeliveryOptions;
import io.vertx.core.http.HttpServerResponse;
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
public class AccountHandler {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    Vertx vertx;
    Router router;
    Router subRouter;
    String mountPoint = "/accounts";
    final String EB_ADDRESS = "mrg.propertyweb.account";
    DeliveryOptions deliveryOptions;

    public AccountHandler(Vertx vertx, Router router) {
        this.vertx = vertx;
        this.router = router;

        deliveryOptions = new DeliveryOptions();
        deliveryOptions.setSendTimeout(1000 * 120);

        subRouter = Router.router(vertx);
        subRouter.route().handler(BodyHandler.create());
        subRouter.post(mountPoint + "/").handler(this::handleCreateAccount);

        subRouter.post(mountPoint + "/login").handler(this::initiateLogin);
        subRouter.post(mountPoint + "/refresh_token").handler(this::handleRefreshToken);

        subRouter.route(mountPoint + "/*").handler(JWTAuthHandler.create(new JwtTokenUtil().getAuthProvider()));
        subRouter.put(mountPoint + "/update_roles").handler(this::handleUpdateRolesAccount);
        subRouter.put(mountPoint + "/change_password").handler(this::handleChangePasswordAccount);
        subRouter.get(mountPoint + "/:accountId").handler(this::handleGetAccount);
        subRouter.delete(mountPoint + "/:accountId").handler(this::handleDeleteAccount);
        subRouter.post(mountPoint + "/:accountId/activate").handler(this::handleActivateAccount);
        subRouter.post(mountPoint + "/:accountId/deactivate").handler(this::handleDeactivateBuyer);
        subRouter.post(mountPoint + "/list").handler(this::handleAccountList);
        subRouter.post(mountPoint + "/count").handler(this::handleAccountCount);
        router.route().failureHandler(this::handleFailure);

    }

    public Router getSubRouter() {
        return subRouter;
    }

    private void handleFailure(RoutingContext ctx) {
        if (ctx.statusCode() == 401) {
            ctx.response()
                    .setStatusCode(401)
                    .putHeader("content-type", "application/json")
                    .end(new JsonObject().put("error", "Unauthorized Access").put("code", 401).encode());
        } else {
            ctx.response()
                    .setStatusCode(ctx.statusCode())
                    .putHeader("content-type", "application/json")
                    .end(new JsonObject().put("error", "Something went wrong").put("description", ctx.failure().getMessage()).put("code", ctx.statusCode()).encode());
        }
    }

    private void handleCreateAccount(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("account.create", reqObj);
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

    private void handleUpdateRolesAccount(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("account.update_roles", reqObj);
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

    private void handleChangePasswordAccount(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("account.change_password", reqObj);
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

    private void handleGetAccount(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String accountId = ctx.request().getParam("accountId");
        JsonObject reqObj = new JsonObject();
        reqObj.put("accountId", accountId);
        JsonObject msg = EventBusMessageUtil.buildMessage("account.get", reqObj);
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

    private void handleDeleteAccount(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String accountId = ctx.request().getParam("accountId");
        JsonObject reqObj = new JsonObject();
        reqObj.put("accountId", accountId);
        JsonObject msg = EventBusMessageUtil.buildMessage("account.delete", reqObj);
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

    private void handleActivateAccount(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String accountId = ctx.request().getParam("accountId");
        JsonObject reqObj = new JsonObject();
        reqObj.put("accountId", accountId);
        JsonObject msg = EventBusMessageUtil.buildMessage("account.activate", reqObj);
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

    private void handleDeactivateBuyer(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String accountId = ctx.request().getParam("accountId");
        JsonObject reqObj = new JsonObject();
        reqObj.put("accountId", accountId);
        JsonObject msg = EventBusMessageUtil.buildMessage("account.deactivate", reqObj);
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

    private void handleAccountList(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("account.list", reqObj);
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

    private void handleAccountCount(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("account.count", reqObj);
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

    private void initiateLogin(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("account.login", reqObj);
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

    private void handleRefreshToken(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("account.refresh_token", reqObj);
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

}
