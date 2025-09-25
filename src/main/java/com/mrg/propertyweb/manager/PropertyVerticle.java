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
import com.mrg.propertyweb.base.PropertyManager;
import com.mrg.propertyweb.dataobject.DOAgent;
import com.mrg.propertyweb.dataobject.DOBuyer;
import com.mrg.propertyweb.dataobject.DOProperty;
import com.mrg.propertyweb.dataobject.DOCountRequest;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.dataobject.DOPredefinedDocument;
import com.mrg.propertyweb.dataobject.DOPromotionPlan;
import com.mrg.propertyweb.dataobject.DOStaffTaskLabel;
import com.mrg.propertyweb.dataobject.DOStatusDetail;
import com.mrg.propertyweb.dataobject.DOTask;
import com.mrg.propertyweb.dataobject.DOWorkflow;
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
public class PropertyVerticle extends AbstractVerticle {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    final String EB_ADDRESS = "mrg.propertyweb.property";
    PropertyManager propertyManager;
    Gson gson = new Gson();

    @Override
    public void start(Promise<Void> startPromise) throws Exception {

        propertyManager = new PropertyManager(DBManager.getInstance().getFactory());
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
                case "property.count":
                    result = propertyCount(req.getJsonObject("data"));
                    break;
                case "property.list":
                    result = propertyList(req.getJsonObject("data"));
                    break;
                case "property.report":
                    result = propertyReport(req.getJsonObject("data"));
                    break;
                case "property.set_workflow":
                    result = setWorkflow(req.getJsonObject("data"));
                    break;
                case "property.get_workflow":
                    result = getWorkflow(req.getJsonObject("data"));
                    break;
                case "property.delete_workflow":
                    result = deleteWorkflow(req.getJsonObject("data"));
                    break;
                case "property.list_workflow":
                    result = getWorkflowList(req.getJsonObject("data"));
                    break;
                case "property.set_status":
                    result = propertySetStatus(req.getJsonObject("data"));
                    break;
                case "property.get_status":
                    result = propertyGetStatus(req.getJsonObject("data"));
                    break;
                case "property.clone":
                    result = propertyClone(req.getJsonObject("data"));
                    break;
                case "property.get":
                    result = propertyGet(req.getJsonObject("data"));
                    break;
                case "property.create_predefined_document":
                    result = createPredefinedDocument(req.getJsonObject("data"));
                    break;

                case "property.promotion_plan_create":
                    result = createPromotionPlan(req.getJsonObject("data"));
                    break;
                case "property.promotion_plan_update":
                    result = updatePromotionPlan(req.getJsonObject("data"));
                    break;
                case "property.promotion_plan_delete":
                    result = deletePromotionPlan(req.getJsonObject("data"));
                    break;
                case "property.promotion_plan_done":
                    result = donePromotionPlan(req.getJsonObject("data"));
                    break;

                case "property.promotion_plan_get":
                    result = getPromotionPlan(req.getJsonObject("data"));
                    break;
                case "property.promotion_plan_list":
                    result = promotionPlanList(req.getJsonObject("data"));
                    break;

                case "property.create_promotion":
                    result = createPromotion(req.getJsonObject("data"));
                    break;
                case "property.update_promotion":
                    result = updatePromotion(req.getJsonObject("data"));
                    break;
                case "property.delete_promotion":
                    result = deletePromotion(req.getJsonObject("data"));
                    break;
                case "property.get_promotion":
                    result = getPromotion(req.getJsonObject("data"));
                    break;
                case "property.promotion_count":
                    result = promotionCount(req.getJsonObject("data"));
                    break;
                case "property.promotion_list":
                    result = promotionList(req.getJsonObject("data"));
                    break;
                case "property.promotion_checklist":
                    result = promotionChecklist(req.getJsonObject("data"));
                    break;
                case "property.republish_data":
                    result = republishPromotionData(req.getJsonObject("data"));
                    break;
                case "property.republish":
                    result = republishPromotion(req.getJsonObject("data"));
                    break;
                case "property.get_closest_agent":
                    result = getClosestAgent(req.getJsonObject("data"));
                    break;
                case "property.buyer_list":
                    result = buyerList(req.getJsonObject("data"));
                    break;
                case "property.create_task":
                    result = createTask(req.getJsonObject("data"));
                    break;
                case "property.update_task":
                    result = updateTask(req.getJsonObject("data"));
                    break;
                case "property.task_list":
                    result = taskList(req.getJsonObject("data"));
                    break;
                case "property.task_count":
                    result = taskCount(req.getJsonObject("data"));
                    break;
                case "property.task_get":
                    result = getTask(req.getJsonObject("data"));
                    break;
                case "property.task_delete":
                    result = deleteTask(req.getJsonObject("data"));
                    break;
                case "property.create_task_label":
                    result = createTaskLabel(req.getJsonObject("data"));
                    break;
                case "property.update_task_label":
                    result = updateTaskLabel(req.getJsonObject("data"));
                    break;
                case "property.task_label_list":
                    result = taskLabelList(req.getJsonObject("data"));
                    break;
                case "property.task_label_count":
                    result = taskLabelCount(req.getJsonObject("data"));
                    break;
                case "property.task_label_get":
                    result = getTaskLabel(req.getJsonObject("data"));
                    break;
                case "property.task_label_delete":
                    result = deleteTaskLabel(req.getJsonObject("data"));
                    break;

                default:
                    throw new InvalidInputException("Invalid result");
            }
        } catch (CustomException ex) {

            throw ex;

        }
        return result;
    }

    private JsonObject propertyCount(JsonObject request) throws CustomException {
        DOCountRequest countRequest = gson.fromJson(request.encode(), DOCountRequest.class);
        DOListCountResult result = propertyManager.count(request.getString("userId"), countRequest.getFilterData());
        return new JsonObject(gson.toJson(result));
    }

    private JsonArray propertyList(JsonObject request) throws CustomException {
        DOListRequest listRequest = gson.fromJson(request.encode(), DOListRequest.class);
        ArrayList<DOProperty> result = propertyManager.list(request.getString("userId"), listRequest.getSkip(), listRequest.getLimit(), listRequest.getFilterData(), listRequest.getOrderFields(), listRequest.isDescending());
        return new JsonArray(gson.toJson(result));
    }

    private JsonObject propertyReport(JsonObject request) throws CustomException {
        String outpuPath = propertyManager.propertyReport(request.getString("userId"), request.getString("pid"), request.getString("buyerId"));
        return new JsonObject().put("outpuPath", outpuPath);
    }

    private JsonObject setWorkflow(JsonObject request) throws CustomException {
        DOWorkflow workflowRequest = gson.fromJson(request.encode(), DOWorkflow.class);
        DOWorkflow workflow = propertyManager.setWorkflow(request.getString("userId"), workflowRequest);
        return new JsonObject(gson.toJson(workflow));
    }

    private JsonObject getWorkflow(JsonObject request) throws CustomException {
        DOWorkflow workflow = propertyManager.getWorkflow(request.getString("id"));
        return new JsonObject(gson.toJson(workflow));
    }

    private JsonObject deleteWorkflow(JsonObject request) throws CustomException {
        propertyManager.deleteWorkflow(request.getString("id"));
        return new JsonObject();
    }

    private JsonArray getWorkflowList(JsonObject request) throws CustomException {
        DOWorkflow workflow = gson.fromJson(request.encode(), DOWorkflow.class);
        ArrayList<DOWorkflow> result = propertyManager.getWorkflowList(workflow);
        return new JsonArray(gson.toJson(result));
    }

    private JsonObject propertySetStatus(JsonObject request) throws CustomException {
        propertyManager.setStatus(request.getString("pid"), request.getString("status", ""));
        return new JsonObject();
    }

    private JsonObject propertyGetStatus(JsonObject request) throws CustomException {
        DOStatusDetail seller = propertyManager.getStatus(request.getString("pid"));
        JsonObject result = new JsonObject(gson.toJson(seller));
        return result;
    }

    private JsonObject propertyClone(JsonObject request) throws CustomException {
        JsonObject result = propertyManager.propertyClone(request.getString("userId"), request.getString("pid"), request.getLong("availableAt"));
        return result;
    }

    private JsonObject propertyGet(JsonObject request) throws CustomException {
        JsonObject result = propertyManager.getProperty(request.getString("pid"));
        return result;
    }

    private JsonObject createPredefinedDocument(JsonObject request) throws CustomException {
        DOPredefinedDocument predefinedDocument = gson.fromJson(request.encode(), DOPredefinedDocument.class);
        DOPredefinedDocument result = propertyManager.createPredefinedDocument(predefinedDocument);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject createPromotionPlan(JsonObject request) throws CustomException {
        DOPromotionPlan promotionPlan = gson.fromJson(request.encode(), DOPromotionPlan.class);
        DOPromotionPlan result = propertyManager.createPromotionPlan(promotionPlan);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject updatePromotionPlan(JsonObject request) throws CustomException {
        DOPromotionPlan promotionPlan = gson.fromJson(request.encode(), DOPromotionPlan.class);
        DOPromotionPlan result = propertyManager.updatePromotionPlan(promotionPlan);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject deletePromotionPlan(JsonObject request) throws CustomException {
        propertyManager.deletePromotionPlan(request.getString("promotionPlanId"));
        return new JsonObject();
    }

    private JsonObject donePromotionPlan(JsonObject request) throws CustomException {
        boolean done = false;
        if (request.containsKey("done")) {
            done = request.getBoolean("done");
        }
        propertyManager.donePromotionPlan(request.getString("promotionPlanId"), done);
        return new JsonObject();
    }

    private JsonObject getPromotionPlan(JsonObject request) throws CustomException {
        DOPromotionPlan result = propertyManager.getPromotionPlan(request.getString("promotionPlanId"));
        return new JsonObject(gson.toJson(result));
    }

    private JsonArray promotionPlanList(JsonObject request) throws CustomException {
        ArrayList<DOPromotionPlan> result = propertyManager.promotionPlanList(request.getString("pid"));
        return new JsonArray(gson.toJson(result));
    }

    private JsonObject createPromotion(JsonObject request) throws CustomException {
        com.google.gson.JsonObject result = propertyManager.createPromotion(request.getString("pid"), request);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject updatePromotion(JsonObject request) throws CustomException {
        com.google.gson.JsonObject result = propertyManager.updatePromotion(request.getString("pid"), request);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject deletePromotion(JsonObject request) throws CustomException {
        propertyManager.deletePromotion(request.getString("pid"), request.getString("promotionId"));
        return new JsonObject();
    }

    private JsonObject getPromotion(JsonObject request) throws CustomException {
        com.google.gson.JsonObject result = propertyManager.getPromotion(request.getString("pid"), request.getString("promotionId"));
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject promotionCount(JsonObject request) throws CustomException {
        DOListCountResult result = propertyManager.promotionCount(request.getString("pid"));
        return new JsonObject(gson.toJson(result));
    }

    private JsonArray promotionList(JsonObject request) throws CustomException {
        com.google.gson.JsonArray result = propertyManager.promotionList(request.getString("pid"));
        return new JsonArray(gson.toJson(result));
    }

    private JsonObject promotionChecklist(JsonObject request) throws CustomException {
        JsonArray jsonArray = request.getJsonArray("list");
        propertyManager.promotionChecklist(request.getString("pid"), request.getString("promotionId"), jsonArray);
        return new JsonObject();
    }

    private JsonObject republishPromotionData(JsonObject request) throws CustomException {
        propertyManager.republishPromotionData(request.getString("pid"), request);
        return new JsonObject();
    }

    private JsonObject republishPromotion(JsonObject request) throws CustomException {
        propertyManager.republishPromotion(request.getString("pid"), request.getString("promotionId"));
        return new JsonObject();
    }

    private JsonObject getClosestAgent(JsonObject request) throws CustomException {
        DOAgent result = propertyManager.getClosestLocation(request);
        return new JsonObject(gson.toJson(result));
    }

    private JsonArray buyerList(JsonObject request) throws CustomException {
        ArrayList<DOBuyer> result = propertyManager.buyerList(request.getString("pid"));
        return new JsonArray(gson.toJson(result));
    }

    private JsonObject createTask(JsonObject request) throws CustomException {
        DOTask task = gson.fromJson(request.encode(), DOTask.class);
        DOTask result = propertyManager.createTask(task);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject updateTask(JsonObject request) throws CustomException {
        DOTask task = gson.fromJson(request.encode(), DOTask.class);
        DOTask result = propertyManager.updateTask(task);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject deleteTask(JsonObject request) throws CustomException {
        propertyManager.deleteTask(request.getString("taskId"));
        return new JsonObject();
    }

    private JsonObject getTask(JsonObject request) throws CustomException {
        DOTask task = propertyManager.getTask(request.getString("taskId"));
        JsonObject result = new JsonObject(gson.toJson(task));
        return result;
    }

    private JsonArray taskList(JsonObject request) throws CustomException {
        DOListRequest listRequest = gson.fromJson(request.encode(), DOListRequest.class);
        ArrayList<DOTask> result = propertyManager.taskList(listRequest.getSkip(), listRequest.getLimit(), listRequest.getFilterData(), listRequest.getOrderFields(), listRequest.isDescending());
        return new JsonArray(gson.toJson(result));
    }

    private JsonObject taskCount(JsonObject request) throws CustomException {
        DOCountRequest countRequest = gson.fromJson(request.encode(), DOCountRequest.class);
        DOListCountResult result = propertyManager.taskCount(countRequest.getFilterData());

        return new JsonObject(gson.toJson(result));
    }
        private JsonObject createTaskLabel(JsonObject request) throws CustomException {
        DOStaffTaskLabel staffTaskLabel= gson.fromJson(request.encode(), DOStaffTaskLabel.class);
        DOStaffTaskLabel result = propertyManager.createTaskLabel(staffTaskLabel);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject updateTaskLabel(JsonObject request) throws CustomException {
        DOStaffTaskLabel staffTaskLabel= gson.fromJson(request.encode(), DOStaffTaskLabel.class);
          DOStaffTaskLabel result = propertyManager.updateTaskLabel(staffTaskLabel);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject deleteTaskLabel(JsonObject request) throws CustomException {
        propertyManager.deleteTaskLabel(request.getString("staffId"));
        return new JsonObject();
    }

    private JsonObject getTaskLabel(JsonObject request) throws CustomException {
        DOStaffTaskLabel staffTaskLabel = propertyManager.getTaskLabel(request.getString("staffId"));
        JsonObject result = new JsonObject(gson.toJson(staffTaskLabel));
        return result;
    }

    private JsonArray taskLabelList(JsonObject request) throws CustomException {
        DOListRequest listRequest = gson.fromJson(request.encode(), DOListRequest.class);
        ArrayList<DOStaffTaskLabel> result = propertyManager.taskLabelList(listRequest.getSkip(), listRequest.getLimit());
        return new JsonArray(gson.toJson(result));
    }

    private JsonObject taskLabelCount(JsonObject request) throws CustomException {
        DOCountRequest countRequest = gson.fromJson(request.encode(), DOCountRequest.class);
        DOListCountResult result = propertyManager.taskLabelCount(countRequest.getFilterData());

        return new JsonObject(gson.toJson(result));
    }

}
