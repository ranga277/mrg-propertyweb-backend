/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.mrg.propertyweb.exceptions.CustomException;
import io.vertx.core.json.JsonObject;

/**
 *
 * @author Suranga
 */
public interface IDAOPromotion {

    public String createPromotion(String pid, JsonObject promotion) throws CustomException;

    public void updatePromotion(String pid, JsonObject promotion) throws CustomException;

    public com.google.gson.JsonObject getPromotion(String pid, String promotionId) throws CustomException;

    public void deletePromotion(String pid, String promotionId) throws CustomException;

    public boolean isExistsByPromotionId(String pid, String promotionId) throws CustomException;

    public com.google.gson.JsonArray promotionList(String pid) throws CustomException;

    public int promotionCount(String pid) throws CustomException;

    public void publishPromotion(String pid, String promotionId) throws CustomException;

    public void republishPromotionData(JsonObject promotion) throws CustomException;

    public void republishPromotion(String pid, String promotionId) throws CustomException;

    public double getPromotionTotalCost(String pid) throws CustomException;

    public com.google.gson.JsonObject getPromotionChecklist(String pid, String promotionId) throws CustomException;

}
