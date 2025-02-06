/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.util;

import com.mrg.propertyweb.dataobject.DOHouse;
import com.mrg.propertyweb.dataobject.DOLand;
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

    public static DOLand convertHouseToLand(DOHouse house) {
        DOLand land = new DOLand();

        if (house != null) {

            land.setSellerId(house.getSellerId());
            //land.setRentAgentId(house.getRentAgentId());
            //land.setSellAgentId(house.getSellAgentId());
            land.setOwnership(house.getOwnership());
            land.setOwners(house.getOwners());
            land.setNote(house.getNote());
            land.setRentOrSell(house.getRentOrSell());
            land.setExclusive(house.isExclusive());
            land.setSameAsOwner(house.isSameAsOwner());
            land.setLocationLatitude(house.getLocationLatitude());
            land.setLocationLongitude(house.getLocationLongitude());
            land.setLocationCity(house.getLocationCity());
            land.setAddressAssessmentNo(house.getAddressAssessmentNo());
            land.setAddressStreetName(house.getAddressStreetName());
            land.setAddressTown(house.getAddressTown());
            land.setDescription(house.getDescription());
            land.setLocalAuthorityArea(house.getLocalAuthorityArea());
            land.setLandmarks(house.getLandmarks());
            land.setTowns(house.getTowns());
            land.setBusStops(house.getBusStops());
            land.setRailwayStations(house.getRailwayStations());
            land.setMetroStations(house.getMetroStations());
            land.setLandAreaPerch(house.getLandAreaPerch());
            land.setAccessRoad(house.getAccessRoad());
            land.setRoadWidth(house.getRoadWidth());
            land.setViews(house.getViews());
            land.setInspectionPersonName(house.getInspectionPersonName());
            land.setInspectionPersonContact(house.getInspectionPersonContact());
            land.setInspectionInstruction(house.getInspectionInstruction());
            land.setRentInformation(house.getRentInformation());
            land.setSellInformation(house.getSellInformation());
            land.setProvince(house.getProvince());
            land.setDistrict(house.getDistrict());
            land.setDsDivision(house.getDsDivision());
            land.setIsLocationCanShare(house.isIsLocationCanShare());

        }

        return land;
    }

}
