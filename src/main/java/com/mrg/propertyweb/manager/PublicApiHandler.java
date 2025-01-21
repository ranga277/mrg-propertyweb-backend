/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.manager;

import com.mrg.propertyweb.exceptions.AuthorizationFailedException;
import com.mrg.propertyweb.util.DataUtil;
import com.mrg.propertyweb.util.EventBusMessageUtil;
import com.mrg.propertyweb.vertx.util.ErrorResponse;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.DeliveryOptions;
import io.vertx.core.http.HttpServerResponse;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;
import io.vertx.ext.web.handler.BodyHandler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 *
 * @author Yohan
 */
public class PublicApiHandler {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    Vertx vertx;
    Router router;
    Router subRouter;
    String mountPoint = "/public";
    final String BUYER_EB_ADDRESS = "mrg.propertyweb.buyer";
    final String PROPERTY_EB_ADDRESS = "mrg.propertyweb.property";
    final String APARTMENT_PROJECT_EB_ADDRESS = "mrg.propertyweb.apartment_project";
    DeliveryOptions deliveryOptions;

    public PublicApiHandler(Vertx vertx, Router router) {
        this.vertx = vertx;
        this.router = router;

        deliveryOptions = new DeliveryOptions();
        deliveryOptions.setSendTimeout(1000 * 120);

        subRouter = Router.router(vertx);
        subRouter.route().handler(BodyHandler.create());

        subRouter.route(mountPoint + "/*").handler(ctx -> authorize(ctx));
        subRouter.post(mountPoint + "/buyer_requirement/:buyerRequirementId/share/list").handler(this::handleBuyerRequirementShareList);
        subRouter.get(mountPoint + "/properties/:pid").handler(this::handlePropertyGet);
        subRouter.get(mountPoint + "/apartment_projects/:pid").handler(this::handleGetProject);
        subRouter.get(mountPoint + "/buyer_requirement/:buyerRequirementId").handler(this::handleBuyerRequirementGet);
    }

    public Router getSubRouter() {
        return subRouter;
    }

    private void authorize(RoutingContext ctx) {
        String token = ctx.request().getHeader("Authorization");

        System.out.println("-------------------------------------------------------");
        System.out.println("Header key :" + token);
        System.out.println("backend key :" + DataUtil.BACKEND_TOKEN);
        System.out.println("-------------------------------------------------------");
        if (token != null) {
            if (token.equals(DataUtil.BACKEND_TOKEN)) {
                ctx.next();
            } else {
                ErrorResponse.errorResponse(ctx, new AuthorizationFailedException("Invalid authorization token."));
            }
        } else {
            ErrorResponse.errorResponse(ctx, new AuthorizationFailedException("Invalid authorization token."));
        }
    }

    private void handleBuyerRequirementShareList(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String buyerRequirementId = ctx.request().getParam("buyerRequirementId");
        JsonObject reqObj = new JsonObject();
        reqObj.put("buyerRequirementId", buyerRequirementId);
        JsonObject msg = EventBusMessageUtil.buildMessage("buyer_requirement.share_list", reqObj);
        vertx.eventBus().request(BUYER_EB_ADDRESS, msg, deliveryOptions, res -> {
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

    private void handlePropertyGet(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String pid = ctx.request().getParam("pid");
        JsonObject reqObj = new JsonObject();
        reqObj.put("pid", pid);
        JsonObject msg = EventBusMessageUtil.buildMessage("property.get", reqObj);
        vertx.eventBus().request(PROPERTY_EB_ADDRESS, msg, deliveryOptions, res -> {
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
        vertx.eventBus().request(APARTMENT_PROJECT_EB_ADDRESS, msg, deliveryOptions, res -> {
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
        String buyerRequirementId = ctx.request().getParam("buyerRequirementId");
        JsonObject reqObj = new JsonObject();
        reqObj.put("buyerRequirementId", buyerRequirementId);
        JsonObject msg = EventBusMessageUtil.buildMessage("buyer_requirement.get", reqObj);
        vertx.eventBus().request(BUYER_EB_ADDRESS, msg, deliveryOptions, res -> {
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
