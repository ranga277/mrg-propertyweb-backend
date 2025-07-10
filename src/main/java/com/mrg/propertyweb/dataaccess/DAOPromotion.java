/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.google.gson.Gson;
import com.mrg.propertyweb.dataaccess.util.DAOCommonDataUtil;
import com.mrg.propertyweb.dataaccess.util.DAODataFillUtil;
import com.mrg.propertyweb.dataaccess.util.DAOIDGenerator;
import com.mrg.propertyweb.dataobject.DOPromotionPlan;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.DatabaseException;
import com.mrg.propertyweb.util.DataUtil;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.neo4j.driver.Value;

/**
 *
 * @author Suranga
 */
public class DAOPromotion implements IDAOPromotion {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    IDbFactory dbFactory;
    Gson gson = new Gson();

    DAOPromotion(IDbFactory db) {
        dbFactory = db;
    }

    @Override
    public boolean isExistsByPromotionPlanId(String promotionPlanId) throws CustomException {
        try {
            String queryString = "MATCH (p:PromotionPlan) WHERE p.deleted = false and p.promotionPlanId = '" + promotionPlanId + "' RETURN p.promotionPlanId";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        return true;
                    }
                    return false;
                });
            }
        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public String promotionPlanCreate(DOPromotionPlan promotionPlan) throws CustomException {
        try {

            String id = UUID.randomUUID().toString();

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("promotionPlanId", id);
            params.put("pid", promotionPlan.getPid());
            params.put("promotionDeadline", promotionPlan.getPromotionDeadline());
            params.put("promotionBudget", promotionPlan.getPromotionBudget());
            params.put("promotionTypes", gson.toJson(promotionPlan.getPromotionTypes()));
            params.put("status", DataUtil.STATUS_PENDING);
            params.put("createdAt", currentTime);

            String queryString = "CREATE (pp:PromotionPlan {"
                    + "promotionPlanId:$promotionPlanId,"
                    + "pid:$pid,"
                    + "promotionDeadline: $promotionDeadline,"
                    + "promotionBudget:$promotionBudget,"
                    + "promotionTypes:$promotionTypes,"
                    + "status:$status,"
                    + "createdAt : $createdAt,"
                    + "updatedAt : 0,"
                    + "deleted : false"
                    + "} )";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });
            }

            return id;

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public void promotionPlanUpdate(DOPromotionPlan promotionPlan) throws CustomException {
        try {
            long currentTime = Instant.now().getEpochSecond();
            Map<String, Object> params = new HashMap<>();
            params.put("promotionPlanId", promotionPlan.getPromotionPlanId());
            params.put("pid", promotionPlan.getPid());
            params.put("promotionDeadline", promotionPlan.getPromotionDeadline());
            params.put("promotionBudget", promotionPlan.getPromotionBudget());
            params.put("promotionTypes", gson.toJson(promotionPlan.getPromotionTypes()));
            params.put("updatedAt", currentTime);

            String queryString = "MATCH (a:PromotionPlan {promotionPlanId:$promotionPlanId}) SET "
                    + "a.promotionDeadline = $promotionDeadline,"
                    + "a.promotionBudget = $promotionBudget,"
                    + "a.promotionTypes = $promotionTypes,"
                    + "a.updatedAt = $updatedAt";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });

            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public DOPromotionPlan promotionPlanGet(String promotionPlanId) throws CustomException {
        try {
            String queryString = "MATCH (p:PromotionPlan) WHERE p.deleted = false and p.promotionPlanId = '" + promotionPlanId + "' RETURN p";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOPromotionPlan promotionPlan = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        promotionPlan = DAODataFillUtil.getPromotionPlan(vData);
                        break;
                    }
                    double totalCost = 0;
                    if (promotionPlan != null) {
                        com.google.gson.JsonArray promotionList = new com.google.gson.JsonArray();
                        String queryStringPromotionList = "MATCH (p:Promotion) WHERE p.deleted = false and p.promotionPlanId ='" + promotionPlanId + "' RETURN p ORDER BY p.createdAt";
                        Result resultPromotion = (Result) tx.run(queryStringPromotionList);
                        while (resultPromotion.hasNext()) {
                            Value vData = resultPromotion.next().fields().get(0).value();
                            totalCost += DAODataFillUtil.getAsDouble(vData.get("designCost")) + DAODataFillUtil.getAsDouble(vData.get("publisingCost"));
                            com.google.gson.JsonObject p = DAODataFillUtil.getPromotionListItem(vData);
                            promotionList.add(p);
                        }
                        promotionPlan.setPromotions(promotionList);
                        promotionPlan.setTotalCost(totalCost);
                    }
                    return promotionPlan;
                });
            }
        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public void promotionPlanDelete(String promotionPlanId) throws CustomException {
        try {

            Map<String, Object> params = new HashMap<>();
            params.put("promotionPlanId", promotionPlanId);
            params.put("deleted", true);

            String queryString = "MATCH (a:PromotionPlan {promotionPlanId:$promotionPlanId}) SET "
                    + "a.deleted = $deleted";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });

            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public ArrayList<DOPromotionPlan> promotionPlanList(String pid) throws CustomException {
        try {

            String queryString = "MATCH (p:PromotionPlan) WHERE p.deleted = false and p.pid ='" + pid + "' RETURN p ORDER BY p.createdAt";

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOPromotionPlan> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {
                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        DOPromotionPlan promotionPlan = DAODataFillUtil.getPromotionPlan(vData);
                        list.add(promotionPlan);
                    }
                    return list;
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public int promotionPlanCount(String pid) throws CustomException {
        try {

            String queryString = "MATCH (p:PromotionPlan) WHERE p.deleted = false and p.pid ='" + pid + "' RETURN count(p) as count";

            try (Session session = dbFactory.getSession()) {

                final String sql = queryString;
                return session.executeRead(tx -> {
                    int count = 0;
                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        count = vData.asInt();
                        break;
                    }
                    return count;
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public String createPromotion(String pid, JsonObject promotion) throws CustomException {
        try {

            String id = DAOIDGenerator.getId("Promotion");
            String promotionPlanId = promotion.getString("promotionPlanId");
            long currentTime = Instant.now().getEpochSecond();
            String promotionType = promotion.getString("promotionType");

            Map<String, Object> params = new HashMap<>();
            params.put("pid", pid);
            params.put("promotionId", id);
            params.put("promotionPlanId", promotionPlanId);
            params.put("promotionType", promotionType);
            params.put("createdAt", currentTime);

            String qString = "MATCH (p:Property {"
                    + "pid:$pid"
                    + "})"
                    + " CREATE (p)-[:" + DAOCommonDataUtil.R_PROMOTION + "]->"
                    + "(pr:Promotion  {"
                    + "pid:$pid,"
                    + "promotionPlanId:$promotionPlanId,"
                    + "promotionId:$promotionId,"
                    + "promotionType:$promotionType,";

            if (promotion.containsKey("paperName")) {
                params.put("paperName", promotion.getString("paperName"));
                qString += "paperName:$paperName,";
            }
            if (promotion.containsKey("durationWeeks")) {
                params.put("durationWeeks", promotion.getInteger("durationWeeks"));
                qString += "durationWeeks:$durationWeeks,";
            }

            if (promotion.containsKey("adSchedule")) {
                params.put("adSchedule", promotion.getJsonArray("adSchedule").toString());
                qString += "adSchedule:$adSchedule,";
            }
            if (promotion.containsKey("demographics")) {
                params.put("demographics", promotion.getJsonArray("demographics").toString());
                qString += "demographics:$demographics,";
            }

            if (promotion.containsKey("socialMediaFrequency")) {
                params.put("socialMediaFrequency", promotion.getJsonArray("socialMediaFrequency").toString());
                qString += "socialMediaFrequency:$socialMediaFrequency,";
            }

            if (promotion.containsKey("duration")) {
                JsonObject duration = promotion.getJsonObject("duration");
                if (duration != null) {
                    params.put("duration", duration.encode());
                    qString += "duration:$duration,";
                }
            }

            if (promotion.containsKey("boardNumber")) {
                params.put("boardNumber", promotion.getInteger("boardNumber"));
                qString += "boardNumber:$boardNumber,";
            }
            if (promotion.containsKey("carrier")) {
                params.put("carrier", promotion.getJsonArray("carrier").toString());
                qString += "carrier:$carrier,";
            }

            if (promotion.containsKey("publishTime")) {
                params.put("publishTime", promotion.getLong("publishTime"));
                qString += "publishTime:$publishTime,";
            }

            if (promotion.containsKey("adSize")) {
                params.put("adSize", promotion.getString("adSize"));
                qString += "adSize:$adSize,";
            }
            if (promotion.containsKey("frequency")) {
                params.put("frequency", promotion.getString("frequency"));
                qString += "frequency:$frequency,";
            }
            if (promotion.containsKey("adLink")) {
                params.put("adLink", promotion.getString("adLink"));
                qString += "adLink:$adLink,";
            }

            if (promotion.containsKey("destributionMethod")) {
                params.put("destributionMethod", promotion.getString("destributionMethod"));
                qString += "destributionMethod:$destributionMethod,";
            }
            if (promotion.containsKey("targetAudience")) {
                params.put("targetAudience", promotion.getString("targetAudience"));
                qString += "targetAudience:$targetAudience,";
            }

            if (promotion.containsKey("designCost")) {
                params.put("designCost", promotion.getDouble("designCost"));
                qString += "designCost:$designCost,";
            }

            if (promotion.containsKey("publisingCost")) {
                params.put("publisingCost", promotion.getDouble("publisingCost"));
                qString += "publisingCost:$publisingCost,";
            }

            if (promotion.containsKey("adContent")) {
                JsonObject adContent = promotion.getJsonObject("adContent");
                if (adContent != null) {
                    params.put("adContent", adContent.encode());
                    qString += "adContent:$adContent,";
                }
            }

            if (promotion.containsKey("siteName")) {
                params.put("siteName", promotion.getString("siteName"));
                qString += "siteName:$siteName,";
            }

            if (promotion.containsKey("platformName")) {
                params.put("platformName", promotion.getString("platformName"));
                qString += "platformName:$platformName,";
            }

            if (promotion.containsKey("quantity")) {
                params.put("quantity", promotion.getInteger("quantity"));
                qString += "quantity:$quantity,";
            }

            if (promotion.containsKey("checklist")) {
                params.put("checklist", promotion.getJsonObject("checklist").toString());
                qString += "checklist:$checklist,";
            }

            if (promotion.containsKey("finalAdImages")) {
                JsonArray finalAdImages = promotion.getJsonArray("finalAdImages");
                if (finalAdImages != null) {
                    params.put("finalAdImages", finalAdImages.encode());
                    qString += "finalAdImages:$finalAdImages,";
                }
            }

            if (promotion.containsKey("comment")) {
                params.put("comment", promotion.getString("comment"));
                qString += "comment:$comment,";
            }

            qString = qString
                    + "createdAt:$createdAt,"
                    + "updatedAt:0, "
                    + "deleted:false"
                    + "})";

            final String queryString = qString;
            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });
            }

            return id;
        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public void updatePromotion(String pid, JsonObject promotion) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();
            String promotionId = promotion.getString("promotionId");
            Map<String, Object> params = new HashMap<>();
            params.put("promotionId", promotionId);
            params.put("updatedAt", currentTime);

            String qString = "MATCH (p:Promotion {promotionId:$promotionId}) SET ";

            if (promotion.containsKey("paperName")) {
                params.put("paperName", promotion.getString("paperName"));
                qString += "p.paperName = $paperName,";
            }
            if (promotion.containsKey("durationWeeks")) {
                params.put("durationWeeks", promotion.getInteger("durationWeeks"));
                qString += "p.durationWeeks = $durationWeeks,";
            }

            if (promotion.containsKey("adSchedule")) {
                params.put("adSchedule", promotion.getJsonArray("adSchedule").toString());
                qString += "p.adSchedule = $adSchedule,";
            }

            if (promotion.containsKey("demographics")) {
                params.put("demographics", promotion.getJsonArray("demographics").toString());
                qString += "p.demographics = $demographics,";
            }
            if (promotion.containsKey("socialMediaFrequency")) {
                params.put("socialMediaFrequency", promotion.getJsonArray("socialMediaFrequency").toString());
                qString += "p.socialMediaFrequency = $socialMediaFrequency,";
            }

            if (promotion.containsKey("duration")) {
                JsonObject duration = promotion.getJsonObject("duration");
                if (duration != null) {
                    params.put("duration", duration.encode());
                    qString += "p.duration = $duration,";
                }
            }
            if (promotion.containsKey("boardNumber")) {
                params.put("boardNumber", promotion.getInteger("boardNumber"));
                qString += "p.boardNumber = $boardNumber,";
            }
            if (promotion.containsKey("carrier")) {
                params.put("carrier", promotion.getJsonArray("carrier").toString());
                qString += "p.carrier = $carrier,";
            }
            if (promotion.containsKey("publishDate")) {
                params.put("publishDate", promotion.getLong("publishDate"));
                qString += "p.publishDate = $publishDate,";
            }

            if (promotion.containsKey("publishTime")) {
                params.put("publishTime", promotion.getLong("publishTime"));
                qString += "p.publishTime = $publishTime,";
            }

            if (promotion.containsKey("adSize")) {
                params.put("adSize", promotion.getString("adSize"));
                qString += "p.adSize = $adSize,";
            }
            if (promotion.containsKey("frequency")) {
                params.put("frequency", promotion.getString("frequency"));
                qString += "p.frequency = $frequency,";
            }
            if (promotion.containsKey("adLink")) {
                params.put("adLink", promotion.getString("adLink"));
                qString += "p.adLink = $adLink,";
            }
            if (promotion.containsKey("destributionMethod")) {
                params.put("destributionMethod", promotion.getString("destributionMethod"));
                qString += "p.destributionMethod = $destributionMethod,";
            }
            if (promotion.containsKey("targetAudience")) {
                params.put("targetAudience", promotion.getString("targetAudience"));
                qString += "p.targetAudience = $targetAudience,";
            }
            if (promotion.containsKey("designCost")) {
                params.put("designCost", promotion.getDouble("designCost"));
                qString += "p.designCost = $designCost,";
            }

            if (promotion.containsKey("publisingCost")) {
                params.put("publisingCost", promotion.getDouble("publisingCost"));
                qString += "p.publisingCost = $publisingCost,";
            }

            if (promotion.containsKey("adContent")) {
                JsonObject adContent = promotion.getJsonObject("adContent");
                if (adContent != null) {
                    params.put("adContent", adContent.encode());
                    qString += "p.adContent = $adContent,";
                }
            }

            if (promotion.containsKey("siteName")) {
                params.put("siteName", promotion.getString("siteName"));
                qString += "p.siteName = $siteName,";
            }

            if (promotion.containsKey("platformName")) {
                params.put("platformName", promotion.getString("platformName"));
                qString += "p.platformName = $platformName,";
            }

            if (promotion.containsKey("quantity")) {
                params.put("quantity", promotion.getInteger("quantity"));
                qString += "p.quantity = $quantity,";
            }

            if (promotion.containsKey("checklist")) {
                params.put("checklist", promotion.getJsonObject("checklist").toString());
                qString += "p.checklist = $checklist,";
            }

            if (promotion.containsKey("finalAdImages")) {
                JsonArray finalAdImages = promotion.getJsonArray("finalAdImages");
                if (finalAdImages != null) {
                    params.put("finalAdImages", finalAdImages.encode());
                    qString += "p.finalAdImages = $finalAdImages,";
                }
            }

            if (promotion.containsKey("comment")) {
                params.put("comment", promotion.getString("comment"));
                qString += "p.comment = $comment,";
            }

            qString += "p.updatedAt = $updatedAt";

            final String queryString = qString;

            try (Session session = dbFactory.getSession()) {

                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });

            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public com.google.gson.JsonObject getPromotion(String pid, String promotionId) throws CustomException {
        try {
            String queryString = "MATCH (p:Promotion) WHERE p.deleted = false and p.pid ='" + pid + "' and  p.promotionId = '" + promotionId + "' RETURN p";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    com.google.gson.JsonObject promotion = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        promotion = DAODataFillUtil.getPromotion(vData);
                        break;
                    }
//                    if (promotion != null) {
//                        ArrayList<DOCommunicationTrail> summary = new ArrayList<>();
//                        String queryStringSummary = "MATCH (c:CommunicationTrail) WHERE c.deleted = false and c.propertyId = '" + pid + "' and c.referenceId ='" + promotionId + "' RETURN c ORDER BY c.createdAt";
//                        Result resultSummary = (Result) tx.run(queryStringSummary);
//                        while (resultSummary.hasNext()) {
//                            Value vDataSummary = resultSummary.next().fields().get(0).value();
//                            summary.add(DAODataFillUtil.getCommunicationTrail(vDataSummary));
//                        }
//                        promotion.put("summary", new JsonArray(gson.toJson(summary)));
//                    }
                    return promotion;
                });
            }
        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public void deletePromotion(String pid, String promotionId) throws CustomException {
        try {
            String queryString = "MATCH (p:Promotion {promotionId:'" + promotionId + "'}) SET p.deleted = true";
            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString);
                    return null;
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public boolean isExistsByPromotionId(String pid, String promotionId) throws CustomException {
        try {
            String queryString = "MATCH (p:Promotion) WHERE p.deleted = false and p.pid ='" + pid + "' and  p.promotionId = '" + promotionId + "' RETURN p.pid";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        return true;
                    }
                    return false;
                });
            }
        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public com.google.gson.JsonArray promotionList(String pid) throws CustomException {
        try {

            String queryString = "MATCH (p:Promotion) WHERE p.deleted = false and p.pid ='" + pid + "' RETURN p ORDER BY p.pid";

            try (Session session = dbFactory.getSession()) {

                com.google.gson.JsonArray list = new com.google.gson.JsonArray();
                final String sql = queryString;
                return session.executeRead(tx -> {
                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        com.google.gson.JsonObject p = DAODataFillUtil.getPromotion(vData);
                        list.add(p);
                    }
                    return list;
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public int promotionCount(String pid) throws CustomException {
        try {

            String queryString = "MATCH (p:Promotion) WHERE p.deleted = false and p.pid ='" + pid + "' RETURN count(p) as count";

            try (Session session = dbFactory.getSession()) {

                final String sql = queryString;
                return session.executeRead(tx -> {
                    int count = 0;
                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        count = vData.asInt();
                        break;
                    }
                    return count;
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public void publishPromotion(String pid, String promotionId) throws CustomException {
        try {
            String queryString = "MATCH (p:Promotion {promotionId:'" + promotionId + "'}) SET p.status = '" + DataUtil.STATUS_PUBLISHED + "'";
            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString);
                    return null;
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public void republishPromotionData(JsonObject promotion) throws CustomException {
        try {
            String promotionId = promotion.getString("promotionId");
            long currentTime = Instant.now().getEpochSecond();
            Map<String, Object> params = new HashMap<>();
            params.put("pid", promotion.getString("pid"));
            params.put("promotionId", promotionId);
            params.put("republishDate", promotion.getLong("republishDate"));
            params.put("republishAt", 0);
            params.put("description", promotion.getString("description"));
            params.put("publisingCost", promotion.getDouble("publisingCost"));
            params.put("createdAt", currentTime);

            String queryString = "MATCH (p:Promotion {"
                    + "promotionId:$promotionId"
                    + "}) SET p.status = '" + DataUtil.STATUS_REPUBLISH_IN_PROGRESS + "'"
                    + " CREATE (p)-[:" + DAOCommonDataUtil.R_REPUBLISH + "]->"
                    + "(re:RepublishPromotion {"
                    + "pid:$pid,"
                    + "promotionId:$promotionId,"
                    + "republishDate:$republishDate,"
                    + "republishAt:$republishAt,"
                    + "description:$description,"
                    + "publisingCost:$publisingCost,"
                    + "createdAt:$createdAt"
                    + "})";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public void republishPromotion(String pid, String promotionId) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();
            Map<String, Object> params = new HashMap<>();
            params.put("pid", pid);
            params.put("promotionId", promotionId);
            params.put("republishDate", promotionId);
            params.put("republishAt", currentTime);

            String queryString = "MATCH (p:Promotion {"
                    + "promotionId:$promotionId"
                    + "}) SET p.status = '" + DataUtil.STATUS_REPUBLISHED + "'";

            String queryString2 = "MATCH (p:RepublishPromotion {"
                    + "promotionId:$promotionId"
                    + "}) where p.republishAt = 0 SET p.republishAt = $republishAt";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    tx.run(queryString2, params);
                    return null;
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public double getPromotionTotalCost(String pid) throws CustomException {
        try {

            //String queryString = "MATCH (p:Promotion) WHERE p.deleted = false and p.pid ='" + pid + "' OPTIONAL MATCH (rp:RepublishPromotion {pid:'" + pid + "'}) RETURN SUM(p.publisingCost) + SUM(p.designCost) +SUM(rp.publisingCost) as totalCost";
            String queryString = "MATCH (p:Promotion) WHERE p.deleted = false AND p.pid = '" + pid + "' WITH SUM(p.publisingCost) + SUM(p.designCost) AS totalCost1 OPTIONAL MATCH (rp:RepublishPromotion) WHERE rp.pid = '" + pid + "' RETURN totalCost1, SUM(rp.publisingCost) AS totalCost2, (totalCost1 + SUM(rp.publisingCost)) AS grandTotal";
            try (Session session = dbFactory.getSession()) {

                final String sql = queryString;
                return session.executeRead(tx -> {
                    double count = 0;
                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(2).value();
                        count = vData.asDouble();
                        break;
                    }
                    return count;
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public com.google.gson.JsonObject getPromotionChecklist(String pid, String promotionId) throws CustomException {
        try {
            String queryString = "MATCH (p:Promotion) WHERE p.deleted = false and p.pid ='" + pid + "' and  p.promotionId = '" + promotionId + "' RETURN p";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    com.google.gson.JsonObject checklist = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        checklist = DAODataFillUtil.getAsJsonObject(vData.get("checklist"));
                        break;
                    }
                    return checklist;
                });
            }
        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public void updatePromotionPlanStatus(String promotionPlanId, String status) throws CustomException {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("promotionPlanId", promotionPlanId);
            params.put("status", status);
            String queryString = "MATCH (a:PromotionPlan {promotionPlanId:$promotionPlanId}) SET "
                    + "a.status = $status";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });

            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public void updatePropertyPromotionPlanStatus(String pid, String status) throws CustomException {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("pid", pid);
            params.put("promotionPlanStatus", status);
            String queryString = "MATCH (a:Property {pid:$pid}) SET "
                    + "a.promotionPlanStatus = $promotionPlanStatus";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });

            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

}
