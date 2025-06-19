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

            land.setLocationVerified(house.isLocationVerified());
            land.setData(house.getData());
            land.setSourceData(house.getSourceData());
            land.setSourceType(house.getSolarType());
            land.setUnaccompaniedViewingPermitted(house.isUnaccompaniedViewingPermitted());
            land.setUniqueSellingProposition(house.getUniqueSellingProposition());
            land.setTechnicalBrandedFeatures(house.getTechnicalBrandedFeatures());
            land.setAestheticDesignFeatures(house.getAestheticDesignFeatures());
            land.setInspectionArrangements(house.getInspectionArrangements());

        }

        return land;
    }

    public static DOHouse convertLandToHouse(DOLand land) {
        DOHouse house = new DOHouse();

        if (land != null) {

            house.setSellerId(land.getSellerId());
            house.setOwnership(land.getOwnership());
            house.setOwners(land.getOwners());
            house.setNote(land.getNote());
            house.setRentOrSell(land.getRentOrSell());
            house.setExclusive(land.isExclusive());
            house.setSameAsOwner(land.isSameAsOwner());
            house.setLocationLatitude(land.getLocationLatitude());
            house.setLocationLongitude(land.getLocationLongitude());
            house.setLocationCity(land.getLocationCity());
            house.setAddressAssessmentNo(land.getAddressAssessmentNo());
            house.setAddressStreetName(land.getAddressStreetName());
            house.setAddressTown(land.getAddressTown());
            house.setDescription(land.getDescription());
            house.setLocalAuthorityArea(land.getLocalAuthorityArea());
            house.setLandmarks(land.getLandmarks());
            house.setTowns(land.getTowns());
            house.setBusStops(land.getBusStops());
            house.setRailwayStations(land.getRailwayStations());
            house.setMetroStations(land.getMetroStations());
            house.setLandAreaPerch(land.getLandAreaPerch());
            house.setAccessRoad(land.getAccessRoad());
            house.setRoadWidth(land.getRoadWidth());
            house.setViews(land.getViews());
            house.setInspectionPersonName(land.getInspectionPersonName());
            house.setInspectionPersonContact(land.getInspectionPersonContact());
            house.setInspectionInstruction(land.getInspectionInstruction());
            house.setRentInformation(land.getRentInformation());
            house.setSellInformation(land.getSellInformation());
            house.setProvince(land.getProvince());
            house.setDistrict(land.getDistrict());
            house.setDsDivision(land.getDsDivision());
            house.setIsLocationCanShare(land.isIsLocationCanShare());

            house.setLivingAndCommonAreas(new com.google.gson.JsonArray());
            house.setBedroomsAndBathrooms(new com.google.gson.JsonArray());
            house.setKitchenAndDining(new com.google.gson.JsonArray());
            house.setLaundryAndStorage(new com.google.gson.JsonArray());
            house.setStaffAndServiceQuarters(new com.google.gson.JsonArray());
            house.setSecurityAndSafety(new com.google.gson.JsonArray());
            house.setUtilityAndTechnology(new com.google.gson.JsonArray());
            house.setAdditionalFeatures(new com.google.gson.JsonArray());
            house.setOutdoorAndInfrastructure(new com.google.gson.JsonArray());

            house.setLocationVerified(land.isLocationVerified());
            house.setData(land.getData());
            house.setSourceData(land.getSourceData());
            house.setSourceType(land.getSourceType());
            house.setUnaccompaniedViewingPermitted(land.isUnaccompaniedViewingPermitted());
            house.setUniqueSellingProposition(land.getUniqueSellingProposition());
            house.setTechnicalBrandedFeatures(land.getTechnicalBrandedFeatures());
            house.setAestheticDesignFeatures(land.getAestheticDesignFeatures());
            house.setInspectionArrangements(land.getInspectionArrangements());

        }

        return house;
    }

}
