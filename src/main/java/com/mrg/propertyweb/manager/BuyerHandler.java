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
public class BuyerHandler {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    Vertx vertx;
    Router router;
    Router subRouter;
    //String mountPoint = "/buyers";
    final String EB_ADDRESS = "mrg.propertyweb.buyer";
    DeliveryOptions deliveryOptions;

    public BuyerHandler(Vertx vertx, Router router) {
        this.vertx = vertx;
        this.router = router;

        deliveryOptions = new DeliveryOptions();
        deliveryOptions.setSendTimeout(1000 * 120);

        subRouter = Router.router(vertx);
        subRouter.route().handler(BodyHandler.create());

        subRouter.route("/buyers/*").handler(JWTAuthHandler.create(new JwtTokenUtil().getAuthProvider()));
        subRouter.post("/buyers/").handler(this::handleCreateBuyer);
        subRouter.put("/buyers/").handler(this::handleUpdateBuyer);
        subRouter.get("/buyers/:buyerId").handler(this::handleGetBuyer);
        subRouter.put("/buyers/:buyerId/set_status").handler(this::handleSetBuyerStatus);
        subRouter.delete("/buyers/:buyerId").handler(this::handleDeleteBuyer);
        subRouter.post("/buyers/list").handler(this::handleBuyerList);
        subRouter.post("/buyers/count").handler(this::handleBuyerCount);
        subRouter.get("/buyers/:buyerId/get_status").handler(this::handleBuyerGetStatus);

        subRouter.route("/buyer_requirement/*").handler(JWTAuthHandler.create(new JwtTokenUtil().getAuthProvider()));

        subRouter.post("/buyer_requirement/").handler(this::handleCreateBuyerRequirement);
        subRouter.put("/buyer_requirement/").handler(this::handleUpdateBuyerRequirement);
        subRouter.get("/buyer_requirement/:buyerRequirementId/:propertyClass").handler(this::handleBuyerRequirementGet);
        subRouter.post("/buyer_requirement/list").handler(this::handleBuyerRequirementList);
        subRouter.delete("/buyer_requirement/:buyerRequirementId/:propertyClass").handler(this::handleBuyerRequirementDelete);
        subRouter.post("/buyer_requirement/search").handler(this::handleBuyerRequirementMatchList);
        subRouter.post("/buyer_requirement/:buyerRequirementId/search").handler(this::handleBuyerRequirementMatchListById);
        subRouter.put("/buyer_requirement/:buyerRequirementId/share").handler(this::handleBuyerRequirementShare);
        subRouter.put("/buyer_requirement/:buyerRequirementId/share/:pid").handler(this::handleBuyerRequirementShareInterest);
        subRouter.post("/buyer_requirement/:buyerRequirementId/share/list").handler(this::handleBuyerRequirementShareList);

    }

    public Router getSubRouter() {
        return subRouter;
    }

    private void handleCreateBuyer(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("buyer.create", reqObj);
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

    private void handleUpdateBuyer(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("buyer.update", reqObj);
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

    private void handleGetBuyer(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String buyerId = ctx.request().getParam("buyerId");
        JsonObject reqObj = new JsonObject();
        reqObj.put("buyerId", buyerId);
        JsonObject msg = EventBusMessageUtil.buildMessage("buyer.get", reqObj);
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

    private void handleSetBuyerStatus(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String buyerId = ctx.request().getParam("buyerId");
        JsonObject reqObj = ctx.body().asJsonObject();
        reqObj.put("buyerId", buyerId);
        JsonObject msg = EventBusMessageUtil.buildMessage("buyer.set_status", reqObj);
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

    private void handleDeleteBuyer(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String buyerId = ctx.request().getParam("buyerId");
        JsonObject reqObj = new JsonObject();
        reqObj.put("buyerId", buyerId);
        JsonObject msg = EventBusMessageUtil.buildMessage("buyer.delete", reqObj);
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

    private void handleBuyerList(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("buyer.list", reqObj);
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

    private void handleBuyerCount(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("buyer.count", reqObj);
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

    private void handleBuyerGetStatus(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String buyerId = ctx.request().getParam("buyerId");
        JsonObject reqObj = new JsonObject();
        reqObj.put("buyerId", buyerId);
        JsonObject msg = EventBusMessageUtil.buildMessage("buyer.get_status", reqObj);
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

    private void handleCreateBuyerRequirement(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("buyer_requirement.create", reqObj);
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

    private void handleUpdateBuyerRequirement(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("buyer_requirement.update", reqObj);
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

    private void handleBuyerRequirementGet(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String propertyClass = ctx.request().getParam("propertyClass");
        String buyerRequirementId = ctx.request().getParam("buyerRequirementId");
        JsonObject reqObj = new JsonObject();
        reqObj.put("buyerRequirementId", buyerRequirementId);
        reqObj.put("propertyClass", propertyClass);
        JsonObject msg = EventBusMessageUtil.buildMessage("buyer_requirement.get", reqObj);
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

    private void handleBuyerRequirementDelete(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String buyerId = ctx.request().getParam("buyerId");
        String buyerRequirementId = ctx.request().getParam("buyerRequirementId");
        String propertyClass = ctx.request().getParam("propertyClass");
        JsonObject reqObj = new JsonObject();
        reqObj.put("buyerId", buyerId);
        reqObj.put("buyerRequirementId", buyerRequirementId);
        reqObj.put("propertyClass", propertyClass);
        JsonObject msg = EventBusMessageUtil.buildMessage("buyer_requirement.delete", reqObj);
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

    private void handleBuyerRequirementList(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("buyer_requirement.list", reqObj);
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

    private void handleBuyerRequirementMatchListById(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String buyerRequirementId = ctx.request().getParam("buyerRequirementId");
        JsonObject reqObj = new JsonObject();
        reqObj.put("buyerRequirementId", buyerRequirementId);
        JsonObject msg = EventBusMessageUtil.buildMessage("buyer_requirement.match_list_by_id", reqObj);
        vertx.eventBus().request(EB_ADDRESS, msg, deliveryOptions, res -> {
            if (res.succeeded()) {
                JsonObject msgResult = (JsonObject) res.result().body();
                if (msgResult.getBoolean("success")) {
                    response.putHeader("content-type", "application/json").end(msgResult.getJsonArray("data").encodePrettily());
                } else {
                    ErrorResponse.errorResponse(ctx, msgResult.getJsonObject("fault"), 400);
                }
            } else {
                ErrorResponse.internalError(ctx, res.cause());
            }
        });

    }

    private void handleBuyerRequirementMatchList(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("buyer_requirement.match_list", reqObj);
        vertx.eventBus().request(EB_ADDRESS, msg, deliveryOptions, res -> {
            if (res.succeeded()) {
                JsonObject msgResult = (JsonObject) res.result().body();
                if (msgResult.getBoolean("success")) {
                    response.putHeader("content-type", "application/json").end(msgResult.getJsonArray("data").encodePrettily());
                } else {
                    ErrorResponse.errorResponse(ctx, msgResult.getJsonObject("fault"), 400);
                }
            } else {
                ErrorResponse.internalError(ctx, res.cause());
            }
        });

    }

    private void handleBuyerRequirementShare(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String buyerRequirementId = ctx.request().getParam("buyerRequirementId");
        JsonObject reqObj = ctx.body().asJsonObject();
        reqObj.put("buyerRequirementId", buyerRequirementId);
        JsonObject msg = EventBusMessageUtil.buildMessage("buyer_requirement.share", reqObj);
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

    private void handleBuyerRequirementShareInterest(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String buyerRequirementId = ctx.request().getParam("buyerRequirementId");
        String pid = ctx.request().getParam("pid");
        JsonObject reqObj = ctx.body().asJsonObject();
        reqObj.put("buyerRequirementId", buyerRequirementId);
        reqObj.put("pid", pid);
        JsonObject msg = EventBusMessageUtil.buildMessage("buyer_requirement.share_interest", reqObj);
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

    private void handleBuyerRequirementShareList(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String buyerRequirementId = ctx.request().getParam("buyerRequirementId");
        JsonObject reqObj = new JsonObject();
        reqObj.put("buyerRequirementId", buyerRequirementId);
        JsonObject msg = EventBusMessageUtil.buildMessage("buyer_requirement.share_list", reqObj);
        vertx.eventBus().request(EB_ADDRESS, msg, deliveryOptions, res -> {
            if (res.succeeded()) {
                JsonObject msgResult = (JsonObject) res.result().body();
                if (msgResult.getBoolean("success")) {
                    response.putHeader("content-type", "application/json").end(msgResult.getJsonArray("data").encodePrettily());
                } else {
                    ErrorResponse.errorResponse(ctx, msgResult.getJsonObject("fault"), 400);
                }
            } else {
                ErrorResponse.internalError(ctx, res.cause());
            }
        });

    }

}
