/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.manager;

import com.mrg.propertyweb.vertx.util.ErrorResponse;
import io.vertx.core.Vertx;
import io.vertx.core.http.HttpServerResponse;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;
import io.vertx.ext.web.handler.BodyHandler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * @author Yohan
 */
public class ExternalHandler {

    final String EB_ADDRESS = "mrg.propertyweb.external";
    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    Vertx vertx;
    Router subRouter;
    String mountPoint = "/external";

    public ExternalHandler(Vertx vertx, Router router) {
        this.vertx = vertx;

        subRouter = Router.router(vertx);
        subRouter.route().handler(BodyHandler.create());
        subRouter.post(mountPoint + "/get_doctors").handler(this::handleGetDoctors);
        subRouter.post(mountPoint + "/get_sessions").handler(this::handleGetSessions);
        subRouter.post(mountPoint + "/appointment").handler(this::handleAppointment);
        subRouter.get(mountPoint + "/get_current_date").handler(this::getCurrentDate);

    }

    public Router getSubRouter() {
        return subRouter;
    }


    private void handleGetDoctors(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject requestObj = new JsonObject();
        String specialty = ctx.request().getParam("specialty");
        String location = ctx.request().getParam("location");
        String name = ctx.request().getParam("name");
        requestObj.put("specialty", specialty);
        requestObj.put("location", location);
        requestObj.put("name", name);
        JsonObject msg = new JsonObject().put("method", "external.get_doctors").put("data", requestObj);
        vertx.eventBus().request(EB_ADDRESS, msg, res -> {
            if (res.succeeded()) {
                JsonObject msgResult = (JsonObject) res.result().body();
                if (msgResult.getBoolean("success")) {
                    response.putHeader("content-type", "application/json")
                            .end(msgResult.getJsonArray("data").encodePrettily());
                } else {
                    ErrorResponse.errorResponse(ctx, msgResult.getJsonObject("fault"), 400);
                }
            } else {
                ErrorResponse.internalError(ctx, res.cause());
            }
        });

    }

    private void handleGetSessions(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject requestObj = new JsonObject();
        String doctorId = ctx.request().getParam("doctorId");
        String date = ctx.request().getParam("date");
        requestObj.put("doctorId", doctorId);
        requestObj.put("date", date);
        JsonObject msg = new JsonObject().put("method", "external.get_sessions").put("data", requestObj);
        vertx.eventBus().request(EB_ADDRESS, msg, res -> {
            if (res.succeeded()) {
                JsonObject msgResult = (JsonObject) res.result().body();
                if (msgResult.getBoolean("success")) {
                    response.putHeader("content-type", "application/json")
                            .end(msgResult.getJsonArray("data").encodePrettily());
                } else {
                    ErrorResponse.errorResponse(ctx, msgResult.getJsonObject("fault"), 400);
                }
            } else {
                ErrorResponse.internalError(ctx, res.cause());
            }
        });

    }

    private void handleAppointment(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject requestObj = ctx.body().asJsonObject();
        JsonObject msg = new JsonObject().put("method", "external.appointment").put("data", requestObj);
        vertx.eventBus().request(EB_ADDRESS, msg, res -> {
            if (res.succeeded()) {
                JsonObject msgResult = (JsonObject) res.result().body();
                if (msgResult.getBoolean("success")) {
                    response.putHeader("content-type", "application/json")
                            .end(msgResult.getJsonObject("data").encodePrettily());
                } else {
                    ErrorResponse.errorResponse(ctx, msgResult.getJsonObject("fault"), 400);
                }
            } else {
                ErrorResponse.internalError(ctx, res.cause());
            }
        });

    }

    private void getCurrentDate(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        LocalDate today = LocalDate.now(); // Get current date
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        JsonObject res = new JsonObject();
        res.put("currentDate", today.format(formatter));
        response.putHeader("content-type", "application/json")
                .end(res.encodePrettily());

    }

}
