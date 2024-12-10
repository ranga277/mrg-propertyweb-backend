/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.util;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.auth.PubSecKeyOptions;
import io.vertx.ext.auth.authentication.TokenCredentials;
import io.vertx.ext.auth.jwt.JWTAuth;
import io.vertx.ext.auth.jwt.JWTAuthOptions;

/**
 *
 * @author Yohan
 */
public class JwtTokenUtil {

    String SECRET = "propertyweb-token-secret-eba91803-2379-4b0e-9d59-52a1d5e39869";
    Vertx vertx;
    JWTAuth jwtAuth;
    int accessTokenExpiretion = 60000;//600
    Gson gson = new Gson();

    public JwtTokenUtil() {
        vertx = DataUtil.vertx;
        jwtAuth = JWTAuth.create(vertx, new JWTAuthOptions().addPubSecKey(new PubSecKeyOptions().setAlgorithm("HS256").setBuffer(SECRET)));
    }

    public JWTAuth getAuthProvider() {
        return this.jwtAuth;
    }

    public String getAccessToken(String userId, JsonArray roles) {

        if (roles == null) {
            roles = new JsonArray();
        }

        long expiredAt = System.currentTimeMillis() / 1000 + accessTokenExpiretion;

        return jwtAuth.generateToken(new JsonObject().put("sid", UuidUtil.getUUID()).put("sub", userId).put("aud", gson.toJson(roles)).put("exp", expiredAt));
    }

    public String getRefreshToken(String userId, JsonArray roles) {

        if (roles == null) {
            roles = new JsonArray();
        }
        return jwtAuth.generateToken(
                new JsonObject().put("sid", UuidUtil.getUUID()).put("sub", userId).put("aud", gson.toJson(roles)));
    }

    public Future<String> refreshToken(String refreshToken) {
        Promise<String> result = Promise.promise();
        jwtAuth.authenticate(new TokenCredentials(refreshToken), res -> {
            if (res.succeeded()) {
                String userId = res.result().subject();
                JsonArray roles = gson.fromJson(res.result().attributes().getJsonObject("accessToken").getString("aud"), JsonArray.class);
                String accessToken = getAccessToken(userId, roles);
                result.complete(accessToken);
            } else {
                result.fail("Invalid refresh token");
            }
        });
        return result.future();
    }

}
