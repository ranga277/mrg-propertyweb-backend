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
import com.mrg.propertyweb.base.AccountManager;
import com.mrg.propertyweb.dataobject.DOAccount;
import com.mrg.propertyweb.dataobject.DOAccountLoginRequest;
import com.mrg.propertyweb.dataobject.DOAccountLoginResult;
import com.mrg.propertyweb.dataobject.DOCountRequest;
import com.mrg.propertyweb.dataobject.DOListCountResult;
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
public class AccountVerticle extends AbstractVerticle {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    final String EB_ADDRESS = "mrg.propertyweb.account";
    AccountManager accountManager;
    Gson gson = new Gson();

    @Override
    public void start(Promise<Void> startPromise) throws Exception {

        accountManager = new AccountManager(DBManager.getInstance().getFactory());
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

                case "account.create":
                    result = accountCreate(req.getJsonObject("data"));
                    break;
                case "account.update_roles":
                    result = accountUpdateRoles(req.getJsonObject("data"));
                    break;
                case "account.change_password":
                    result = accountChangePassword(req.getJsonObject("data"));
                    break;
                case "account.delete":
                    result = accountDelete(req.getJsonObject("data"));
                    break;
                case "account.activate":
                    result = accountActivate(req.getJsonObject("data"));
                    break;
                case "account.deactivate":
                    result = accountDeactivate(req.getJsonObject("data"));
                    break;
                case "account.get":
                    result = accountGet(req.getJsonObject("data"));
                    break;
                case "account.count":
                    result = accountCount(req.getJsonObject("data"));
                    break;
                case "account.list":
                    result = accountList(req.getJsonObject("data"));
                    break;
                case "account.login":
                    result = accountLogin(req.getJsonObject("data"));
                    break;
                case "account.refresh_token":
                    result = accountRefreshToken(req.getJsonObject("data"));
                    break;
                default:
                    throw new InvalidInputException("Invalid result");
            }
        } catch (CustomException ex) {
            throw ex;
        }
        return result;
    }

    private JsonObject accountCreate(JsonObject request) throws CustomException {
        DOAccount account = gson.fromJson(request.encode(), DOAccount.class);
        DOAccount result = accountManager.create(account);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject accountUpdateRoles(JsonObject request) throws CustomException {
        DOAccount updateRequest = gson.fromJson(request.encode(), DOAccount.class);
        DOAccount result = accountManager.updateRoles(updateRequest);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject accountChangePassword(JsonObject request) throws CustomException {
        DOAccount changePasswordRequest = gson.fromJson(request.encode(), DOAccount.class);
        DOAccount result = accountManager.changePassword(changePasswordRequest);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject accountDelete(JsonObject request) throws CustomException {
        accountManager.delete(request.getString("accountId"));
        return new JsonObject();
    }

    private JsonObject accountActivate(JsonObject request) throws CustomException {
        DOAccount account = accountManager.activate(request.getString("accountId"));
        JsonObject result = new JsonObject(gson.toJson(account));
        return result;
    }

    private JsonObject accountDeactivate(JsonObject request) throws CustomException {
        DOAccount account = accountManager.deactivate(request.getString("accountId"));
        JsonObject result = new JsonObject(gson.toJson(account));
        return result;
    }

    private JsonObject accountGet(JsonObject request) throws CustomException {
        DOAccount account = accountManager.get(request.getString("accountId"));
        JsonObject result = new JsonObject(gson.toJson(account));
        return result;
    }

    private JsonObject accountCount(JsonObject request) throws CustomException {
        DOCountRequest countRequest = gson.fromJson(request.encode(), DOCountRequest.class);
        DOListCountResult result = accountManager.count(countRequest.getFilterData(), countRequest.isDeleted());
        return new JsonObject(gson.toJson(result));
    }

    private JsonArray accountList(JsonObject request) throws CustomException {
        DOListRequest listRequest = gson.fromJson(request.encode(), DOListRequest.class);
        ArrayList<DOAccount> result = accountManager.list(listRequest.getSkip(), listRequest.getLimit(), listRequest.getFilterData(), listRequest.getOrderFields(), listRequest.isDescending(), listRequest.isDeleted());
        return new JsonArray(gson.toJson(result));
    }

    private JsonObject accountLogin(JsonObject request) throws CustomException {
        DOAccountLoginRequest loginRequest = gson.fromJson(request.encode(), DOAccountLoginRequest.class);
        DOAccountLoginResult result = accountManager.login(loginRequest);
        return new JsonObject(gson.toJson(result));
    }

    private JsonObject accountRefreshToken(JsonObject request) throws CustomException {
        DOAccountLoginResult result = accountManager.refreshToken(request.getString("refreshToken"));
        return new JsonObject(gson.toJson(result));
    }

}
