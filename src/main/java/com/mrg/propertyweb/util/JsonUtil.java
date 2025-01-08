/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.util;

import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

/**
 *
 * @author suranga
 */
public class JsonUtil {

    public static String getAllocateAreasSearch(String allocateAreasStr) {
        JsonArray allocateAreas = new JsonArray(allocateAreasStr);
        JsonArray allocateAreasSearch = new JsonArray();

        for (int i = 0; i < allocateAreas.size(); i++) {

            JsonObject item = allocateAreas.getJsonObject(i);
            if (!item.containsKey("province")) {
                JsonObject j = new JsonObject();
                j.put("province", item.getString("label"));
                j.put("district", "*");
                j.put("dsDivision", "*");
                allocateAreasSearch.add(j);
            } else if (item.containsKey("province") && !item.containsKey("district")) {
                JsonObject j = new JsonObject();
                j.put("province", item.getString("province"));
                j.put("district", item.getString("label"));
                j.put("dsDivision", "*");
                allocateAreasSearch.add(j);
            } else if (item.containsKey("province") && item.containsKey("district")) {
                JsonObject j = new JsonObject();
                j.put("province", item.getString("province"));
                j.put("district", item.getString("district"));
                j.put("dsDivision", item.getString("label"));
                allocateAreasSearch.add(j);
            }

        }

        return allocateAreasSearch.encode();

    }

}
