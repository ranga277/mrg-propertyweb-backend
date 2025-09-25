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
import java.io.File;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 *
 * @author Suranga
 */
public class PropertyHandler {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    Vertx vertx;
    Router subRouter;
    String mountPoint = "/properties";
    final String EB_ADDRESS = "mrg.propertyweb.property";
    DeliveryOptions deliveryOptions;

    public PropertyHandler(Vertx vertx, Router router) {
        this.vertx = vertx;

        deliveryOptions = new DeliveryOptions();
        deliveryOptions.setSendTimeout(1000 * 120);

        subRouter = Router.router(vertx);
        subRouter.route().handler(BodyHandler.create());

        subRouter.route(mountPoint + "/*").handler(JWTAuthHandler.create(new JwtTokenUtil().getAuthProvider()));
        subRouter.route(mountPoint + "/*").handler(this::extractUserDetails);

        subRouter.post(mountPoint + "/list").handler(ctx -> authorize(ctx, "list")).handler(this::handlePropertyList);
        subRouter.post(mountPoint + "/count").handler(ctx -> authorize(ctx, "count")).handler(this::handlePropertyCount);

        subRouter.post(mountPoint + "/report/").handler(ctx -> authorize(ctx, "report")).handler(this::handlePropertyReport);

        subRouter.put(mountPoint + "/workflow/").handler(ctx -> authorize(ctx, "workflow")).handler(this::handlePropertySetWorkflow);
        subRouter.post(mountPoint + "/workflow/list").handler(ctx -> authorize(ctx, "workflow")).handler(this::handlePropertyListWorkflow);
        subRouter.get(mountPoint + "/workflow/:id").handler(ctx -> authorize(ctx, "workflow")).handler(this::handlePropertyGetWorkflow);
        subRouter.delete(mountPoint + "/workflow/:id").handler(ctx -> authorize(ctx, "workflow")).handler(this::handlePropertyDeleteWorkflow);
        subRouter.get(mountPoint + "/:pid").handler(ctx -> authorize(ctx, "get")).handler(this::handlePropertyGet);
        subRouter.post(mountPoint + "/:pid/clone").handler(ctx -> authorize(ctx, "clone")).handler(this::handlePropertyClone);
        subRouter.put(mountPoint + "/:pid/set_status").handler(ctx -> authorize(ctx, "set_status")).handler(this::handlePropertySetStatus);
        subRouter.get(mountPoint + "/:pid/get_status").handler(ctx -> authorize(ctx, "get_status")).handler(this::handlePropertyGetStatus);

        subRouter.post(mountPoint + "/predefined_document/").handler(ctx -> authorize(ctx, "predefined_document")).handler(this::handleCreatePredefinedDocument);

        subRouter.post(mountPoint + "/:pid/promotion_plan/").handler(ctx -> authorize(ctx, "promotion_plan_create")).handler(this::handlePromotionPlanCreate);
        subRouter.get(mountPoint + "/:pid/promotion_plan/:promotionPlanId").handler(ctx -> authorize(ctx, "promotion_plan_get")).handler(this::handlePromotionPlanGet);
        subRouter.put(mountPoint + "/:pid/promotion_plan/").handler(ctx -> authorize(ctx, "promotion_plan_update")).handler(this::handlePromotionPlanUpdate);
        subRouter.put(mountPoint + "/:pid/promotion_plan/:promotionPlanId/done").handler(ctx -> authorize(ctx, "promotion_plan_done")).handler(this::handlePromotionPlanDone);

        subRouter.post(mountPoint + "/:pid/promotion_plan/list").handler(ctx -> authorize(ctx, "promotion_list")).handler(this::handlePromotionPlanList);
        subRouter.delete(mountPoint + "/:pid/promotion_plan/:promotionPlanId").handler(ctx -> authorize(ctx, "promotion_list")).handler(this::handlePromotionPlanDelete);

        subRouter.post(mountPoint + "/:pid/promotion/").handler(ctx -> authorize(ctx, "promotion_create")).handler(this::handleCreatePromotion);
        subRouter.put(mountPoint + "/:pid/promotion/").handler(ctx -> authorize(ctx, "promotion_update")).handler(this::handleUpdatePromotion);
        subRouter.get(mountPoint + "/:pid/promotion/:promotionId").handler(ctx -> authorize(ctx, "promotion_get")).handler(this::handleGetPromotion);
        subRouter.delete(mountPoint + "/:pid/promotion/:promotionId").handler(ctx -> authorize(ctx, "promotion_delete")).handler(this::handleDeletePromotion);
        subRouter.post(mountPoint + "/:pid/promotion/list").handler(ctx -> authorize(ctx, "promotion_list")).handler(this::handlePromotiontList);
        subRouter.post(mountPoint + "/:pid/promotion/count").handler(ctx -> authorize(ctx, "promotion_count")).handler(this::handlePromotiontCount);
        subRouter.post(mountPoint + "/:pid/promotion/:promotionId/checklist").handler(ctx -> authorize(ctx, "promotion_checklist")).handler(this::handlePromotionChecklist);

        subRouter.post(mountPoint + "/get_closest_agent").handler(ctx -> authorize(ctx, "get_closest_agent")).handler(this::handleGetClosestAgent);
        subRouter.post(mountPoint + "/:pid/buyer_list").handler(ctx -> authorize(ctx, "buyer_list")).handler(this::handlePropertyBuyerList);

        subRouter.post(mountPoint + "/task/").handler(ctx -> authorize(ctx, "task")).handler(this::handlePropertySetTask);
        subRouter.put(mountPoint + "/task/").handler(ctx -> authorize(ctx, "task")).handler(this::handlePropertyUpDateTask);
        subRouter.post(mountPoint + "/task/list").handler(ctx -> authorize(ctx, "task")).handler(this::handlePropertyListTask);
        subRouter.post(mountPoint + "/task/count").handler(ctx -> authorize(ctx, "task")).handler(this::handlePropertyCountTask);
        subRouter.get(mountPoint + "/task/:id").handler(ctx -> authorize(ctx, "task")).handler(this::handlePropertyGetTask);
        subRouter.delete(mountPoint + "/task/:id").handler(ctx -> authorize(ctx, "task")).handler(this::handlePropertyDeleteTask);

        subRouter.post(mountPoint + "/task_label/").handler(ctx -> authorize(ctx, "task")).handler(this::handlePropertySetTaskLabel);
        subRouter.put(mountPoint + "/task_label/").handler(ctx -> authorize(ctx, "task")).handler(this::handlePropertyUpDateTaskLabel);
        subRouter.post(mountPoint + "/task_label/list").handler(ctx -> authorize(ctx, "task")).handler(this::handlePropertyListTaskLabel);
        subRouter.post(mountPoint + "/task_label/count").handler(ctx -> authorize(ctx, "task")).handler(this::handlePropertyCountTaskLabel);
        subRouter.get(mountPoint + "/task_label/:id").handler(ctx -> authorize(ctx, "task")).handler(this::handlePropertyGetTaskLabel);
        subRouter.delete(mountPoint + "/task_label/:id").handler(ctx -> authorize(ctx, "task")).handler(this::handlePropertyDeleteTaskLabel);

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

            case "list":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;
            case "count":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;
            case "get":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;
            case "set_status":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;
            case "get_status":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;
            case "predefined_document":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE));
                break;
            case "get_closest_agent":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE));
                break;
            case "buyer_list":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;

            case "promotion_create":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE));
                break;
            case "promotion_update":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE));
                break;
            case "promotion_get":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;
            case "promotion_delete":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;
            case "promotion_count":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;
            case "promotion_list":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;
            case "promotion_checklist":
                result = (roles.contains(DataUtil.USER_ROLE_ADMIN) || roles.contains(DataUtil.USER_ROLE_FRANCHISEE) || roles.contains(DataUtil.USER_ROLE_STAFF));
                break;
            case "promotion_republish":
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

    private void handlePropertyList(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();

        String userId = ctx.queryParams().get("userId");
        JsonObject reqObj = ctx.body().asJsonObject();
        reqObj.put("userId", userId);

        JsonObject msg = EventBusMessageUtil.buildMessage("property.list", reqObj);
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

    private void handlePropertyCount(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String userId = ctx.queryParams().get("userId");
        JsonObject reqObj = ctx.body().asJsonObject();
        reqObj.put("userId", userId);
        JsonObject msg = EventBusMessageUtil.buildMessage("property.count", reqObj);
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

    private void handlePropertyClone(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String pid = ctx.request().getParam("pid");
        String userId = ctx.queryParams().get("userId");
        JsonObject reqObj = ctx.body().asJsonObject();
        reqObj.put("userId", userId);
        reqObj.put("pid", pid);
        JsonObject msg = EventBusMessageUtil.buildMessage("property.clone", reqObj);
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

    private void handlePropertyReport(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();

        String userId = ctx.queryParams().get("userId");
        JsonObject reqObj = ctx.body().asJsonObject();
        reqObj.put("userId", userId);

        JsonObject msg = EventBusMessageUtil.buildMessage("property.report", reqObj);
        vertx.eventBus().request(EB_ADDRESS, msg, deliveryOptions, res -> {
            if (res.succeeded()) {
                JsonObject msgResult = (JsonObject) res.result().body();
                if (msgResult.getBoolean("success")) {
                    String outpuPath = msgResult.getJsonObject("data").getString("outpuPath");
                    File filePath = new File(outpuPath);
                    response.sendFile(filePath.getAbsolutePath());
                } else {
                    ErrorResponse.errorResponse(ctx, msgResult.getJsonObject("fault"), 400);
                }
            } else {
                logger.error(res.cause().getMessage());
                ErrorResponse.internalError(ctx, res.cause());
            }
        });
    }

    private void handlePropertySetWorkflow(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String userId = ctx.queryParams().get("userId");
        JsonObject reqObj = ctx.body().asJsonObject();
        reqObj.put("userId", userId);
        JsonObject msg = EventBusMessageUtil.buildMessage("property.set_workflow", reqObj);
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

    private void handlePropertyListWorkflow(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();

        String userId = ctx.queryParams().get("userId");
        JsonObject reqObj = ctx.body().asJsonObject();
        reqObj.put("userId", userId);

        JsonObject msg = EventBusMessageUtil.buildMessage("property.list_workflow", reqObj);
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

    private void handlePropertyGetWorkflow(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String id = ctx.request().getParam("id");
        JsonObject reqObj = new JsonObject();
        reqObj.put("id", id);
        JsonObject msg = EventBusMessageUtil.buildMessage("property.get_workflow", reqObj);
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

    private void handlePropertyDeleteWorkflow(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String id = ctx.request().getParam("id");
        JsonObject reqObj = new JsonObject();
        reqObj.put("id", id);
        JsonObject msg = EventBusMessageUtil.buildMessage("property.delete_workflow", reqObj);
        vertx.eventBus().request(EB_ADDRESS, msg, deliveryOptions, res -> {
            if (res.succeeded()) {
                JsonObject msgResult = (JsonObject) res.result().body();
                if (msgResult.getBoolean("success")) {
                    response.setStatusCode(204).end();
                } else {
                    ErrorResponse.errorResponse(ctx, msgResult.getJsonObject("fault"), 400);
                }
            } else {
                logger.error(res.cause().getMessage());
                ErrorResponse.internalError(ctx, res.cause());
            }
        });
    }

    private void handlePropertyGetStatus(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String pid = ctx.request().getParam("pid");
        JsonObject reqObj = new JsonObject();
        reqObj.put("pid", pid);
        JsonObject msg = EventBusMessageUtil.buildMessage("property.get_status", reqObj);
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

    private void handlePropertySetStatus(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String pid = ctx.request().getParam("pid");
        JsonObject reqObj = ctx.body().asJsonObject();
        reqObj.put("pid", pid);
        JsonObject msg = EventBusMessageUtil.buildMessage("property.set_status", reqObj);
        vertx.eventBus().request(EB_ADDRESS, msg, deliveryOptions, res -> {
            if (res.succeeded()) {
                JsonObject msgResult = (JsonObject) res.result().body();
                if (msgResult.getBoolean("success")) {
                    response.setStatusCode(204).end();
                } else {
                    ErrorResponse.errorResponse(ctx, msgResult.getJsonObject("fault"), 400);
                }
            } else {
                logger.error(res.cause().getMessage());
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

    private void handleCreatePromotion(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        String pid = ctx.request().getParam("pid");
        reqObj.put("pid", pid);
        JsonObject msg = EventBusMessageUtil.buildMessage("property.create_promotion", reqObj);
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

    private void handleCreatePredefinedDocument(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("property.create_predefined_document", reqObj);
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

    private void handleUpdatePromotion(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        String pid = ctx.request().getParam("pid");
        reqObj.put("pid", pid);
        JsonObject msg = EventBusMessageUtil.buildMessage("property.update_promotion", reqObj);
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

    private void handleGetPromotion(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String pid = ctx.request().getParam("pid");
        String promotionId = ctx.request().getParam("promotionId");
        JsonObject reqObj = new JsonObject();
        reqObj.put("pid", pid);
        reqObj.put("promotionId", promotionId);
        JsonObject msg = EventBusMessageUtil.buildMessage("property.get_promotion", reqObj);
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

    private void handleDeletePromotion(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String pid = ctx.request().getParam("pid");
        String promotionId = ctx.request().getParam("promotionId");
        JsonObject reqObj = new JsonObject();
        reqObj.put("pid", pid);
        reqObj.put("promotionId", promotionId);
        JsonObject msg = EventBusMessageUtil.buildMessage("property.delete_promotion", reqObj);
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

    private void handlePromotiontList(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String userId = ctx.queryParams().get("userId");
        JsonObject reqObj = ctx.body().asJsonObject();
        String pid = ctx.request().getParam("pid");
        reqObj.put("pid", pid);
        reqObj.put("userId", userId);
        JsonObject msg = EventBusMessageUtil.buildMessage("property.promotion_list", reqObj);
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

    private void handlePromotiontCount(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String userId = ctx.queryParams().get("userId");
        JsonObject reqObj = ctx.body().asJsonObject();
        String pid = ctx.request().getParam("pid");
        reqObj.put("pid", pid);
        reqObj.put("userId", userId);
        JsonObject msg = EventBusMessageUtil.buildMessage("property.promotion_count", reqObj);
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

    private void handleGetClosestAgent(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("property.get_closest_agent", reqObj);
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

    private void handlePromotionChecklist(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String pid = ctx.request().getParam("pid");
        String promotionId = ctx.request().getParam("promotionId");
        JsonArray reqArray = ctx.body().asJsonArray();
        JsonObject reqObj = new JsonObject();
        reqObj.put("pid", pid);
        reqObj.put("promotionId", promotionId);
        reqObj.put("list", reqArray);
        JsonObject msg = EventBusMessageUtil.buildMessage("property.promotion_checklist", reqObj);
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

    private void handlePromotionPlanCreate(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String pid = ctx.request().getParam("pid");
        JsonObject reqObj = ctx.body().asJsonObject();
        reqObj.put("pid", pid);
        JsonObject msg = EventBusMessageUtil.buildMessage("property.promotion_plan_create", reqObj);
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

    private void handlePromotionPlanGet(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String pid = ctx.request().getParam("pid");
        String promotionPlanId = ctx.request().getParam("promotionPlanId");
        JsonObject reqObj = new JsonObject();
        reqObj.put("pid", pid);
        reqObj.put("promotionPlanId", promotionPlanId);
        JsonObject msg = EventBusMessageUtil.buildMessage("property.promotion_plan_get", reqObj);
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

    private void handlePromotionPlanUpdate(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String pid = ctx.request().getParam("pid");
        JsonObject reqObj = ctx.body().asJsonObject();
        reqObj.put("pid", pid);
        JsonObject msg = EventBusMessageUtil.buildMessage("property.promotion_plan_update", reqObj);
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

    private void handlePromotionPlanDone(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();

        String pid = ctx.request().getParam("pid");
        String promotionPlanId = ctx.request().getParam("promotionPlanId");
        JsonObject reqObj = ctx.body().asJsonObject();
        reqObj.put("pid", pid);
        reqObj.put("promotionPlanId", promotionPlanId);
        JsonObject msg = EventBusMessageUtil.buildMessage("property.promotion_plan_done", reqObj);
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

    private void handlePromotionPlanDelete(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String pid = ctx.request().getParam("pid");
        String promotionPlanId = ctx.request().getParam("promotionPlanId");
        JsonObject reqObj = new JsonObject();
        reqObj.put("pid", pid);
        reqObj.put("promotionPlanId", promotionPlanId);
        JsonObject msg = EventBusMessageUtil.buildMessage("property.promotion_plan_delete", reqObj);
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

    private void handlePromotionPlanList(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        String pid = ctx.request().getParam("pid");
        reqObj.put("pid", pid);
        JsonObject msg = EventBusMessageUtil.buildMessage("property.promotion_plan_list", reqObj);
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

    private void handlePropertyBuyerList(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        String pid = ctx.request().getParam("pid");
        reqObj.put("pid", pid);
        JsonObject msg = EventBusMessageUtil.buildMessage("property.buyer_list", reqObj);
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

    private void handlePropertySetTask(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("property.create_task", reqObj);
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

    private void handlePropertyUpDateTask(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("property.update_task", reqObj);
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

    private void handlePropertyListTask(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();

        JsonObject msg = EventBusMessageUtil.buildMessage("property.task_list", reqObj);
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

    private void handlePropertyGetTask(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String taskId = ctx.request().getParam("id");
        JsonObject reqObj = new JsonObject();
        reqObj.put("taskId", taskId);

        JsonObject msg = EventBusMessageUtil.buildMessage("property.task_get", reqObj);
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

    private void handlePropertyDeleteTask(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String taskId = ctx.request().getParam("id");

        JsonObject reqObj = new JsonObject();
        reqObj.put("taskId", taskId);

        JsonObject msg = EventBusMessageUtil.buildMessage("property.task_delete", reqObj);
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

    private void handlePropertyCountTask(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("property.task_count", reqObj);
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

    private void handlePropertySetTaskLabel(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("property.create_task_label", reqObj);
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

    private void handlePropertyUpDateTaskLabel(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("property.update_task_label", reqObj);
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

    private void handlePropertyListTaskLabel(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();

        JsonObject msg = EventBusMessageUtil.buildMessage("property.task_label_list", reqObj);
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

    private void handlePropertyCountTaskLabel(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        JsonObject reqObj = ctx.body().asJsonObject();
        JsonObject msg = EventBusMessageUtil.buildMessage("property.task_label_count", reqObj);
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

    private void handlePropertyGetTaskLabel(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String staffId = ctx.request().getParam("id");

        JsonObject reqObj = new JsonObject();
        reqObj.put("staffId", staffId);

        JsonObject msg = EventBusMessageUtil.buildMessage("property.task_label_get", reqObj);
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

    private void handlePropertyDeleteTaskLabel(RoutingContext ctx) {
        HttpServerResponse response = ctx.response();
        String staffId = ctx.request().getParam("id");

        JsonObject reqObj = new JsonObject();
        reqObj.put("staffId", staffId);

        JsonObject msg = EventBusMessageUtil.buildMessage("property.task_label_delete", reqObj);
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
