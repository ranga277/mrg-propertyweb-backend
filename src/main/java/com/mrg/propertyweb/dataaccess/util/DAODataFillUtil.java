/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess.util;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.mrg.propertyweb.dataobject.DODocument;
import com.mrg.propertyweb.dataobject.DOAccount;
import com.mrg.propertyweb.dataobject.DOActivity;
import com.mrg.propertyweb.dataobject.DOAgent;
import com.mrg.propertyweb.dataobject.DOAgentListItem;
import com.mrg.propertyweb.dataobject.DOAllocateArea;
import com.mrg.propertyweb.dataobject.DOApartmentBuyerRequirement;
import com.mrg.propertyweb.dataobject.DOApartmentUnit;
import com.mrg.propertyweb.dataobject.DOApartmentProject;
import com.mrg.propertyweb.dataobject.DOApartmentProjectListItem;
import com.mrg.propertyweb.dataobject.DOApartmentUnitParking;
import com.mrg.propertyweb.dataobject.DOApartmentUnitShare;
import com.mrg.propertyweb.dataobject.DOBuyer;
import com.mrg.propertyweb.dataobject.DOBuyerListItem;
import com.mrg.propertyweb.dataobject.DOBuyerRequirement;
import com.mrg.propertyweb.dataobject.DOCommunicationTrail;
import com.mrg.propertyweb.dataobject.DODistance;
import com.mrg.propertyweb.dataobject.DOHouse;
import com.mrg.propertyweb.dataobject.DOHouseFloor;
import com.mrg.propertyweb.dataobject.DOLand;
import com.mrg.propertyweb.dataobject.DOLocation;
import com.mrg.propertyweb.dataobject.DOPredefinedDocument;
import com.mrg.propertyweb.dataobject.DOProject;
import com.mrg.propertyweb.dataobject.DOPromotion;
import com.mrg.propertyweb.dataobject.DOProperty;
import com.mrg.propertyweb.dataobject.DORentInformation;
import com.mrg.propertyweb.dataobject.DOSelect;
import com.mrg.propertyweb.dataobject.DOSellInformation;
import com.mrg.propertyweb.dataobject.DOSeller;
import com.mrg.propertyweb.dataobject.DOSellerListItem;
import com.mrg.propertyweb.dataobject.DOStaff;
import com.mrg.propertyweb.dataobject.DOTower;
import java.util.ArrayList;
import java.util.List;
import org.neo4j.driver.Value;

/**
 *
 * @author Suranga
 */
public class DAODataFillUtil {

    static Gson gson = new Gson();

    private static String getAsString(Value value) {
        return value.isNull() ? null : value.asString();

    }

    private static Integer getAsInt(Value value) {
        return value.isNull() ? 0 : value.asInt();

    }

    private static Long getAsLong(Value value) {

        return value.isNull() ? 0 : value.asLong();

    }

    private static Boolean getAsBoolean(Value value) {
        return value.isNull() ? false : value.asBoolean();

    }
    
     private static Double getAsDouble(Value value) {
        return value.isNull() ? 0 : value.asDouble();

    }

    public static DOAccount getAccount(Value vData) {
        DOAccount account = new DOAccount();
        account.setId(vData.get("accountId").asString());
        account.setType(vData.get("type").asString());
        account.setUsername(vData.get("username").asString());
        String rolesString = vData.get("roles").asString();
        JsonArray roles = gson.fromJson(rolesString, JsonArray.class);
        account.setRoles(roles);
        account.setStatus(vData.get("status").asString());
        account.setCreatedAt(vData.get("createdAt").asLong());
        return account;
    }

    public static DODocument getDocument(Value vData) {
        DODocument document = new DODocument();
        document.setDocumentId(getAsString(vData.get("documentId")));
        document.setReferenceId(getAsString(vData.get("referenceId")));
        document.setName(getAsString(vData.get("name")));
        document.setType(getAsString(vData.get("type")));
        document.setMediaType(getAsString(vData.get("mediaType")));
        document.setDescription(getAsString(vData.get("description")));
        document.setReceived(getAsBoolean(vData.get("received")));
        document.setAccepted(getAsBoolean(vData.get("accepted")));
        document.setPredefined(getAsBoolean(vData.get("predefined")));
        document.setRemark(getAsString(vData.get("remark")));
        document.setStatus(getAsString(vData.get("status")));
        document.setSortIndex(getAsInt(vData.get("sortIndex")));
        document.setCreatedAt(getAsLong(vData.get("createdAt")));
        document.setUpdatedAt(getAsLong(vData.get("updatedAt")));
        return document;
    }

    public static DOHouse getHouse(Value vHouse, Value vProperty) {
        DOHouse house = new DOHouse();
        house.setPid(vProperty.get("pid").asString());
        house.setPropertyClass(vProperty.get("propertyClass").asString());
        house.setLocationLatitude(vProperty.get("locationLatitude").asDouble());
        house.setLocationLongitude(vProperty.get("locationLongitude").asDouble());
        house.setSellerId(vProperty.get("sellerId").asString());
        house.setRentAgentId(vProperty.get("rentAgentId").asString());
        house.setSellAgentId(vProperty.get("sellAgentId").asString());
        house.setOwnership(vProperty.get("ownership").asString());
        house.setOwners(vProperty.get("owners").asString());
        house.setNote(vProperty.get("note").asString());
        house.setPreviewImageUrl(vProperty.get("previewImageUrl").asString());
        house.setManagementFee(vProperty.get("managementFee").asInt());
        house.setRentOrSell(vProperty.get("rentOrSell").asString());
        house.setStatus(vProperty.get("status").asString());
        house.setCreatedAt(vProperty.get("createdAt").asLong());
        house.setUpdatedAt(vProperty.get("updatedAt").asLong());

        house.setName(vHouse.get("name").asString());
        house.setAddress(vHouse.get("address").asString());
        house.setDescription(vHouse.get("description").asString());
        house.setHouseAreaSqft(vHouse.get("houseAreaSqft").asDouble());
        house.setLandAreaPerch(vHouse.get("landAreaPerch").asDouble());
        house.setHouseDirection(vHouse.get("houseDirection").asString());
        house.setNoOfOtherBathrooms(vHouse.get("noOfOtherBathrooms").asInt());
        house.setNoOfCoveredParkings(vHouse.get("noOfCoveredParkings").asInt());
        house.setNoOfUnCoveredParkings(vHouse.get("noOfUnCoveredParkings").asInt());
        house.setFurniture(vHouse.get("furniture").asString());
        house.setUnitDirection(vHouse.get("unitDirection").asString());
        house.setCondition(vHouse.get("condition").asString());
        house.setViews(vHouse.get("views").asString());
        house.setMaidRoom(vHouse.get("maidRoom").asBoolean());
        house.setMaidToiletAndBathroom(vHouse.get("maidToiletAndBathroom").asBoolean());
        house.setInspectionPersonName(vHouse.get("inspectionPersonName").asString());
        house.setInspectionPersonContact(vHouse.get("inspectionPersonContact").asString());
        house.setInspectionInstruction(vHouse.get("inspectionInstruction").asString());

        return house;
    }

    public static DOHouseFloor getHouseFloor(Value vData) {
        DOHouseFloor houseFloor = new DOHouseFloor();
        houseFloor.setName(vData.get("name").asString());
        houseFloor.setGround(vData.get("ground").asString());
        houseFloor.setNoOfBedRooms(vData.get("noOfBedRooms").asInt());
        houseFloor.setNoOfAttachedBathrooms(vData.get("noOfAttachedBathrooms").asInt());
        houseFloor.setNoOfACs(vData.get("noOfACs").asInt());
        return houseFloor;
    }

    public static DOLand getLand(Value vData) {
        DOLand land = new DOLand();
        land.setPid(vData.get("pid").asString());
        land.setPropertyClass(vData.get("propertyClass").asString());
        land.setDescription(vData.get("description").asString());
        land.setLocation(vData.get("location").asString());
        land.setStatus(vData.get("status").asString());
        land.setSize(vData.get("size").asInt());
        land.setCreatedAt(vData.get("createdAt").asLong());
        land.setUpdatedAt(vData.get("updatedAt").asLong());
        return land;
    }

    public static DOApartmentUnit getApartmentUnit(Value vApartmentUnit, Value vProperty) {
        DOApartmentUnit apartmentUnit = new DOApartmentUnit();

        apartmentUnit.setPid(vProperty.get("pid").asString());
        apartmentUnit.setPropertyClass(vProperty.get("propertyClass").asString());
        apartmentUnit.setLocationLatitude(vProperty.get("locationLatitude").asDouble());
        apartmentUnit.setLocationLongitude(vProperty.get("locationLongitude").asDouble());
        apartmentUnit.setLocationCity(vProperty.get("locationCity").asString());
        apartmentUnit.setSellerId(vProperty.get("sellerId").asString());
        apartmentUnit.setRentAgentId(vProperty.get("rentAgentId").asString());
        apartmentUnit.setSellAgentId(vProperty.get("sellAgentId").asString());
        apartmentUnit.setOwnership(vProperty.get("ownership").asString());
        apartmentUnit.setOwners(vProperty.get("owners").asString());
        apartmentUnit.setNote(vProperty.get("note").asString());
        apartmentUnit.setPreviewImageUrl(vProperty.get("previewImageUrl").asString());
        apartmentUnit.setManagementFee(vProperty.get("managementFee").asInt());
        apartmentUnit.setRentOrSell(vProperty.get("rentOrSell").asString());
        apartmentUnit.setStatus(vProperty.get("status").asString());
        apartmentUnit.setCreatedAt(vProperty.get("createdAt").asLong());
        apartmentUnit.setUpdatedAt(vProperty.get("updatedAt").asLong());

        apartmentUnit.setProjectId(vApartmentUnit.get("projectId").asString());
        apartmentUnit.setUnitNo(vApartmentUnit.get("unitNo").asString());
        apartmentUnit.setNoOfUnitsOnFloor(vApartmentUnit.get("noOfUnitsOnFloor").asInt());
        apartmentUnit.setTowerNoOrName(vApartmentUnit.get("towerNoOrName").asString());
        apartmentUnit.setFloorNo(vApartmentUnit.get("floorNo").asInt());
        apartmentUnit.setNoOfRooms(vApartmentUnit.get("noOfRooms").asInt());
        apartmentUnit.setNoOfACs(vApartmentUnit.get("noOfACs").asInt());
        apartmentUnit.setNoOfAttachedBathrooms(vApartmentUnit.get("noOfAttachedBathrooms").asInt());
        apartmentUnit.setNoOfCommonBathrooms(vApartmentUnit.get("noOfCommonBathrooms").asInt());
        apartmentUnit.setUnitAreaSqft(vApartmentUnit.get("unitAreaSqft").asInt());
        apartmentUnit.setNoOfBalconies(vApartmentUnit.get("noOfBalconies").asInt());
        apartmentUnit.setFurniture(vApartmentUnit.get("furniture").asString());
        apartmentUnit.setNoOfParkings(vApartmentUnit.get("noOfParkings").asInt());
        apartmentUnit.setUnitDirection(vApartmentUnit.get("unitDirection").asString());
        apartmentUnit.setCondition(vApartmentUnit.get("condition").asString());
        apartmentUnit.setViews(vApartmentUnit.get("views").asString());
        apartmentUnit.setMaidRoom(vApartmentUnit.get("maidRoom").asBoolean());
        apartmentUnit.setMaidToiletAndBathroom(vApartmentUnit.get("maidToiletAndBathroom").asBoolean());
        apartmentUnit.setInspectionPersonName(vApartmentUnit.get("inspectionPersonName").asString());
        apartmentUnit.setInspectionPersonContact(vApartmentUnit.get("inspectionPersonContact").asString());
        apartmentUnit.setOccupation(vApartmentUnit.get("occupation").asString());
        return apartmentUnit;
    }

    public static DOApartmentUnitShare getApartmentUnitShare(Value vApartmentUnit, Value vProperty, Value shareData) {
        DOApartmentUnitShare apartmentUnit = new DOApartmentUnitShare();

        apartmentUnit.setPid(vProperty.get("pid").asString());
        apartmentUnit.setPropertyClass(vProperty.get("propertyClass").asString());
        apartmentUnit.setLocationLatitude(vProperty.get("locationLatitude").asDouble());
        apartmentUnit.setLocationLongitude(vProperty.get("locationLongitude").asDouble());
        apartmentUnit.setLocationCity(vProperty.get("locationCity").asString());
        apartmentUnit.setSellerId(vProperty.get("sellerId").asString());
        apartmentUnit.setRentAgentId(vProperty.get("rentAgentId").asString());
        apartmentUnit.setSellAgentId(vProperty.get("sellAgentId").asString());
        apartmentUnit.setOwnership(vProperty.get("ownership").asString());
        apartmentUnit.setOwners(vProperty.get("owners").asString());
        apartmentUnit.setNote(vProperty.get("note").asString());
        apartmentUnit.setPreviewImageUrl(vProperty.get("previewImageUrl").asString());
        apartmentUnit.setManagementFee(vProperty.get("managementFee").asInt());
        apartmentUnit.setRentOrSell(vProperty.get("rentOrSell").asString());
        apartmentUnit.setStatus(vProperty.get("status").asString());
        apartmentUnit.setCreatedAt(vProperty.get("createdAt").asLong());
        apartmentUnit.setUpdatedAt(vProperty.get("updatedAt").asLong());

        apartmentUnit.setProjectId(vApartmentUnit.get("projectId").asString());
        apartmentUnit.setUnitNo(vApartmentUnit.get("unitNo").asString());
        apartmentUnit.setNoOfUnitsOnFloor(vApartmentUnit.get("noOfUnitsOnFloor").asInt());
        apartmentUnit.setTowerNoOrName(vApartmentUnit.get("towerNoOrName").asString());
        apartmentUnit.setFloorNo(vApartmentUnit.get("floorNo").asInt());
        apartmentUnit.setNoOfRooms(vApartmentUnit.get("noOfRooms").asInt());
        apartmentUnit.setNoOfACs(vApartmentUnit.get("noOfACs").asInt());
        apartmentUnit.setNoOfAttachedBathrooms(vApartmentUnit.get("noOfAttachedBathrooms").asInt());
        apartmentUnit.setNoOfCommonBathrooms(vApartmentUnit.get("noOfCommonBathrooms").asInt());
        apartmentUnit.setUnitAreaSqft(vApartmentUnit.get("unitAreaSqft").asInt());
        apartmentUnit.setNoOfBalconies(vApartmentUnit.get("noOfBalconies").asInt());
        apartmentUnit.setFurniture(vApartmentUnit.get("furniture").asString());
        apartmentUnit.setNoOfParkings(vApartmentUnit.get("noOfParkings").asInt());
        apartmentUnit.setUnitDirection(vApartmentUnit.get("unitDirection").asString());
        apartmentUnit.setCondition(vApartmentUnit.get("condition").asString());
        apartmentUnit.setViews(vApartmentUnit.get("views").asString());
        apartmentUnit.setMaidRoom(vApartmentUnit.get("maidRoom").asBoolean());
        apartmentUnit.setMaidToiletAndBathroom(vApartmentUnit.get("maidToiletAndBathroom").asBoolean());
        apartmentUnit.setInspectionPersonName(vApartmentUnit.get("inspectionPersonName").asString());
        apartmentUnit.setInspectionPersonContact(vApartmentUnit.get("inspectionPersonContact").asString());
        apartmentUnit.setOccupation(vApartmentUnit.get("occupation").asString());

        if (!shareData.isNull()) {
            apartmentUnit.setShare(true);
            apartmentUnit.setShareInterestStatus(shareData.get("state").asString());
        }
        return apartmentUnit;
    }

    public static DOBuyer getBuyer(Value vData) {
        DOBuyer buyer = new DOBuyer();
        buyer.setBuyerId(vData.get("buyerId").asString());
        buyer.setFullName(vData.get("fullName").asString());
        buyer.setEmail(vData.get("email").asString());
        buyer.setMobileNumber(vData.get("mobileNumber").asString());
        buyer.setWhatsAppNumber(vData.get("whatsAppNumber").asString());
        buyer.setAddress(vData.get("address").asString());
        buyer.setCity(vData.get("city").asString());
        buyer.setCountry(vData.get("country").asString());
        buyer.setIdNumber(vData.get("idNumber").asString());
        buyer.setStatus(vData.get("status").asString());
        buyer.setCreatedAt(vData.get("createdAt").asLong());
        buyer.setUpdatedAt(vData.get("updatedAt").asLong());
        return buyer;
    }

    public static DOBuyerListItem getBuyerListItem(Value vData) {
        DOBuyerListItem buyer = new DOBuyerListItem();
        buyer.setBuyerId(vData.get("buyerId").asString());
        buyer.setFullName(vData.get("fullName").asString());
        buyer.setEmail(vData.get("email").asString());
        buyer.setMobileNumber(vData.get("mobileNumber").asString());
        buyer.setWhatsAppNumber(vData.get("whatsAppNumber").asString());
        buyer.setAddress(vData.get("address").asString());
        buyer.setCity(vData.get("city").asString());
        buyer.setCountry(vData.get("country").asString());
        buyer.setIdNumber(vData.get("idNumber").asString());
        buyer.setStatus(vData.get("status").asString());
        buyer.setCreatedAt(vData.get("createdAt").asLong());
        buyer.setUpdatedAt(vData.get("updatedAt").asLong());
        return buyer;
    }

    public static DOSeller getSeller(Value vData) {
        DOSeller seller = new DOSeller();
        seller.setSellerId(vData.get("sellerId").asString());
        seller.setFullName(vData.get("fullName").asString());
        seller.setEmail(vData.get("email").asString());
        seller.setPrimaryContactNumber(vData.get("primaryContactNumber").asString());
        String otherContactNumbersString = vData.get("otherContactNumbers").asString();
        JsonArray contactNumbers = gson.fromJson(otherContactNumbersString, JsonArray.class);
        seller.setOtherContactNumbers(contactNumbers);
        seller.setWhatsAppNumber(vData.get("whatsAppNumber").asString());
        seller.setAddress(vData.get("address").asString());
        seller.setCity(vData.get("city").asString());
        seller.setCountry(vData.get("country").asString());
        seller.setIdNumber(vData.get("idNumber").asString());
        seller.setOverseasNumber(vData.get("overseasNumber").asString());
        seller.setSecondEmail(vData.get("secondEmail").asString());
        seller.setSourceType(vData.get("sourceType").asString());
        seller.setDateOfAdvertisement(vData.get("dateOfAdvertisement").asLong());
        seller.setDirectContact(vData.get("directContact").asBoolean());
        seller.setNote(vData.get("note").asString());
        seller.setRemark(vData.get("remark").asString());
        seller.setStatus(vData.get("status").asString());
        seller.setCreatedAt(vData.get("createdAt").asLong());
        seller.setUpdatedAt(vData.get("updatedAt").asLong());
        return seller;
    }

    public static DOSellerListItem getSellerListItem(Value vData) {
        DOSellerListItem seller = new DOSellerListItem();
        seller.setSellerId(vData.get("sellerId").asString());
        seller.setFullName(vData.get("fullName").asString());
        seller.setEmail(vData.get("email").asString());
        seller.setPrimaryContactNumber(vData.get("primaryContactNumber").asString());
        String otherContactNumbersString = vData.get("otherContactNumbers").asString();
        JsonArray contactNumbers = gson.fromJson(otherContactNumbersString, JsonArray.class);
        seller.setOtherContactNumbers(contactNumbers);
        seller.setWhatsAppNumber(vData.get("whatsAppNumber").asString());
        seller.setAddress(vData.get("address").asString());
        seller.setCity(vData.get("city").asString());
        seller.setCountry(vData.get("country").asString());
        seller.setIdNumber(vData.get("idNumber").asString());
        seller.setOverseasNumber(vData.get("overseasNumber").asString());
        seller.setSecondEmail(vData.get("secondEmail").asString());
        seller.setSourceType(vData.get("sourceType").asString());
        seller.setDateOfAdvertisement(vData.get("dateOfAdvertisement").asLong());
        seller.setDirectContact(vData.get("directContact").asBoolean());
        seller.setNote(vData.get("note").asString());
        seller.setRemark(vData.get("remark").asString());
        seller.setStatus(vData.get("status").asString());
        seller.setCreatedAt(vData.get("createdAt").asLong());
        seller.setUpdatedAt(vData.get("updatedAt").asLong());
        return seller;
    }

    public static DOAgent getAgent(Value vData) {
        DOAgent agent = new DOAgent();
        agent.setAgentId(vData.get("agentId").asString());
        agent.setFullName(vData.get("fullName").asString());
        agent.setEmail(vData.get("email").asString());
        agent.setMobileNumber(vData.get("mobileNumber").asString());
        agent.setWhatsAppNumber(vData.get("whatsAppNumber").asString());
        agent.setAddress(vData.get("address").asString());
        agent.setIdNumber(vData.get("idNumber").asString());
        agent.setPropertyClass(vData.get("propertyClass").asString());
        agent.setTransactionType(vData.get("transactionType").asString());
        agent.setStatus(vData.get("status").asString());
        agent.setCreatedAt(vData.get("createdAt").asLong());
        agent.setUpdatedAt(vData.get("updatedAt").asLong());
        return agent;
    }

    public static DOStaff getStaff(Value vData) {
        DOStaff staff = new DOStaff();
        staff.setStaffId(vData.get("staffId").asString());
        staff.setFullName(vData.get("fullName").asString());
        staff.setEmail(vData.get("email").asString());
        staff.setMobileNumber(vData.get("mobileNumber").asString());
        staff.setWhatsAppNumber(vData.get("whatsAppNumber").asString());
        staff.setAddress(vData.get("address").asString());
        staff.setIdNumber(vData.get("idNumber").asString());
        staff.setType(vData.get("type").asString());
        staff.setPropertyClass(vData.get("propertyClass").asString());
        staff.setTransactionType(vData.get("transactionType").asString());
        staff.setStatus(vData.get("status").asString());
        staff.setCreatedAt(vData.get("createdAt").asLong());
        staff.setUpdatedAt(vData.get("updatedAt").asLong());
        return staff;
    }

    public static DOAgentListItem getAgentListItem(Value vData) {
        DOAgentListItem agent = new DOAgentListItem();
        agent.setAgentId(vData.get("agentId").asString());
        agent.setFullName(vData.get("fullName").asString());
        agent.setEmail(vData.get("email").asString());
        agent.setMobileNumber(vData.get("mobileNumber").asString());
        agent.setWhatsAppNumber(vData.get("whatsAppNumber").asString());
        agent.setPropertyClass(vData.get("propertyClass").asString());
        agent.setTransactionType(vData.get("transactionType").asString());
        agent.setAddress(vData.get("address").asString());
        agent.setIdNumber(vData.get("idNumber").asString());
        agent.setStatus(vData.get("status").asString());
        agent.setCreatedAt(vData.get("createdAt").asLong());
        agent.setUpdatedAt(vData.get("updatedAt").asLong());
        return agent;
    }

    public static DOAllocateArea getAllocateArea(Value vData) {
        DOAllocateArea allocateArea = new DOAllocateArea();
        allocateArea.setId(vData.get("allocateAreaId").asString());
        allocateArea.setDistrict(vData.get("district").asString());
        allocateArea.setCity(vData.get("city").asString());
        allocateArea.setArea(vData.get("area").asString());
        return allocateArea;
    }

    public static DOCommunicationTrail getCommunicationTrail(Value vData) {
        DOCommunicationTrail communicationTrail = new DOCommunicationTrail();
        communicationTrail.setCommunicationTrailId(vData.get("communicationTrailId").asString());
        communicationTrail.setPropertyId(vData.get("propertyId").asString());
        communicationTrail.setAction(vData.get("action").asString());
        communicationTrail.setType(vData.get("type").asString());
        communicationTrail.setText(vData.get("text").asString());
        communicationTrail.setCreatedAt(vData.get("createdAt").asLong());
        communicationTrail.setUpdatedAt(vData.get("updatedAt").asLong());
        return communicationTrail;
    }

    public static DOProject getProject(Value vData) {
        DOProject project = new DOProject();
        project.setProjectId(vData.get("projectId").asString());
        project.setType(vData.get("type").asString());
        project.setCompany(vData.get("company").asString());
        project.setAddress(vData.get("address").asString());
        project.setName(vData.get("name").asString());
        project.setLocationLatitude(vData.get("locationLatitude").asDouble());
        project.setLocationLongitude(vData.get("locationLongitude").asDouble());
        project.setLocationCity(vData.get("locationCity").asString());
        project.setStatus(vData.get("status").asString());
        project.setCreatedAt(vData.get("createdAt").asLong());
        project.setUpdatedAt(vData.get("updatedAt").asLong());
        return project;
    }

    public static DOApartmentProject getApartmentProject(Value vData) {
        DOApartmentProject project = new DOApartmentProject();
        project.setProjectId(vData.get("projectId").asString());
        project.setType(vData.get("type").asString());
        project.setCompany(vData.get("company").asString());
        project.setAddress(vData.get("address").asString());
        project.setName(vData.get("name").asString());
        project.setLocationLatitude(vData.get("locationLatitude").asDouble());
        project.setLocationLongitude(vData.get("locationLongitude").asDouble());
        project.setLocationCity(vData.get("locationCity").asString());
        project.setStatus(vData.get("status").asString());
        project.setCreatedAt(vData.get("createdAt").asLong());
        project.setUpdatedAt(vData.get("updatedAt").asLong());

        project.setContractor(vData.get("contractor").asString());
        project.setAdditionalNotes(vData.get("additionalNotes").asString());
        project.setStandByGenerator(vData.get("standByGenerator").asString());

        project.setWaterSump(vData.get("waterSump").asBoolean());
        project.setPressurePump(vData.get("pressurePump").asBoolean());

        return project;
    }

    public static DOApartmentProjectListItem getApartmentProjectListItem(Value vData) {
        DOApartmentProjectListItem project = new DOApartmentProjectListItem();
        project.setProjectId(vData.get("projectId").asString());
        project.setType(vData.get("type").asString());
        project.setCompany(vData.get("company").asString());
        project.setAddress(vData.get("address").asString());
        project.setName(vData.get("name").asString());
        project.setLocationLatitude(vData.get("locationLatitude").asDouble());
        project.setLocationLongitude(vData.get("locationLongitude").asDouble());
        project.setLocationCity(vData.get("locationCity").asString());
        project.setStatus(vData.get("status").asString());
        project.setCreatedAt(vData.get("createdAt").asLong());
        project.setUpdatedAt(vData.get("updatedAt").asLong());

        project.setContractor(vData.get("contractor").asString());

        return project;
    }

    public static DODistance getDistance(Value vData) {
        DODistance distance = new DODistance();
        distance.setName(vData.get("name").asString());
        distance.setDistance(vData.get("distance").asDouble());
        return distance;
    }

    public static DOTower getTower(Value vData) {
        DOTower tower = new DOTower();
        tower.setName(vData.get("name").asString());
        tower.setNoOfFloors(vData.get("noOfFloors").asInt());
        tower.setUnitsPerFloor(vData.get("unitsPerFloor").asInt());
        tower.setNoOfElevators(vData.get("noOfElevators").asInt());
        return tower;
    }

    public static DOSelect getSelect(Value vData) {
        DOSelect select = new DOSelect();
        select.setName(vData.get("name").asString());
        select.setSelected(vData.get("selected").asBoolean());
        select.setCheckBoxVisible(vData.get("checkBoxVisible").asBoolean());
        return select;
    }

    public static DOApartmentUnitParking getApartmentUnitParking(Value vData) {
        DOApartmentUnitParking apartmentUnitParking = new DOApartmentUnitParking();
        apartmentUnitParking.setCovered(vData.get("covered").asString());
        apartmentUnitParking.setIdentification(vData.get("identification").asString());
        return apartmentUnitParking;
    }

    public static DOSellInformation getSellInformation(Value vData) {
        DOSellInformation sellInformation = new DOSellInformation();
        sellInformation.setExclusive(vData.get("exclusive").asBoolean());
        sellInformation.setDeedStatus(vData.get("deedStatus").asString());
        sellInformation.setPaymentStatus(vData.get("paymentStatus").asString());
        sellInformation.setManagementFee(vData.get("managementFee").asInt());
        sellInformation.setIncludingSinkingFund(vData.get("includingSinkingFund").asBoolean());
        sellInformation.setSinkingFund(vData.get("sinkingFund").asInt());
        return sellInformation;
    }

    public static DORentInformation getRentInformation(Value vData) {
        DORentInformation rentInformation = new DORentInformation();
        rentInformation.setPaymentStatus(vData.get("paymentStatus").asString());
        rentInformation.setExclusive(vData.get("exclusive").asBoolean());
        rentInformation.setIncludeManagementFee(vData.get("includeManagementFee").asBoolean());
        rentInformation.setMinimumTermMonths(vData.get("minimumTermMonths").asInt());
        rentInformation.setOnlyForeigners(vData.get("onlyForeigners").asBoolean());
        rentInformation.setRentFee(vData.get("rentFee").asInt());
        rentInformation.setRentInAdvanceMonth(vData.get("rentInAdvanceMonth").asInt());
        rentInformation.setSecurityDeposit(vData.get("securityDeposit").asInt());
        rentInformation.setNegotiable(vData.get("negotiable").asBoolean());
        rentInformation.setIncludingSinkingFund(vData.get("includingSinkingFund").asBoolean());
        rentInformation.setSinkingFund(vData.get("sinkingFund").asInt());
        return rentInformation;
    }

    public static DOBuyerRequirement getBuyerRequirement(Value vData) {
        DOBuyerRequirement buyerRequirement = new DOBuyerRequirement();
        buyerRequirement.setBuyerRequirementId(vData.get("buyerRequirementId").asString());
        buyerRequirement.setBuyerId(vData.get("buyerId").asString());
        buyerRequirement.setName(vData.get("name").asString());
        buyerRequirement.setPropertyClass(vData.get("propertyClass").asString());
        buyerRequirement.setTransactionType(vData.get("transactionType").asString());
        buyerRequirement.setCreatedAt(vData.get("createdAt").asLong());
        buyerRequirement.setUpdatedAt(vData.get("updatedAt").asLong());
        return buyerRequirement;
    }

    public static DOApartmentBuyerRequirement getApartmentBuyerRequirement(Value vDataBuyerRequirement, Value vDataApartmentBuyerRequirement) {
        DOApartmentBuyerRequirement apartmentBuyerRequirement = new DOApartmentBuyerRequirement();
        apartmentBuyerRequirement.setBuyerRequirementId(vDataBuyerRequirement.get("buyerRequirementId").asString());
        apartmentBuyerRequirement.setBuyerId(vDataBuyerRequirement.get("buyerId").asString());
        apartmentBuyerRequirement.setName(vDataBuyerRequirement.get("name").asString());
        apartmentBuyerRequirement.setPropertyClass(vDataBuyerRequirement.get("propertyClass").asString());
        apartmentBuyerRequirement.setTransactionType(vDataBuyerRequirement.get("transactionType").asString());
        apartmentBuyerRequirement.setCreatedAt(vDataBuyerRequirement.get("createdAt").asLong());
        apartmentBuyerRequirement.setUpdatedAt(vDataBuyerRequirement.get("updatedAt").asLong());

        apartmentBuyerRequirement.setNoOfRooms(vDataApartmentBuyerRequirement.get("noOfRooms").asInt());
        apartmentBuyerRequirement.setNoOfParkings(vDataApartmentBuyerRequirement.get("noOfParkings").asInt());
        apartmentBuyerRequirement.setNoOfAttachedBathrooms(vDataApartmentBuyerRequirement.get("noOfAttachedBathrooms").asInt());
        apartmentBuyerRequirement.setRentOrBuyingCostMax(vDataApartmentBuyerRequirement.get("rentOrBuyingCostMax").asDouble());
        apartmentBuyerRequirement.setRentOrBuyingCostMin(vDataApartmentBuyerRequirement.get("rentOrBuyingCostMin").asDouble());
        apartmentBuyerRequirement.setSqftAreaMin(vDataApartmentBuyerRequirement.get("sqftAreaMin").asDouble());
        apartmentBuyerRequirement.setSqftAreaMax(vDataApartmentBuyerRequirement.get("sqftAreaMax").asDouble());
        apartmentBuyerRequirement.setPreferedProjectId(vDataApartmentBuyerRequirement.get("preferedProjectId").asString());
        apartmentBuyerRequirement.setLookForOther(vDataApartmentBuyerRequirement.get("lookForOther").asBoolean());

        List<String> furnishing = vDataApartmentBuyerRequirement.get("furnishing").asList(val -> val.asString());
        apartmentBuyerRequirement.setFurnishing(new ArrayList<>(furnishing));

        return apartmentBuyerRequirement;
    }

    public static DOLocation getLocation(Value vData) {
        DOLocation location = new DOLocation();
        location.setLatitude(vData.get("latitude").asDouble());
        location.setLongitude(vData.get("longitude").asDouble());
        location.setRadius(vData.get("radius").asDouble());
        List<String> cities = vData.get("cities").asList(val -> val.asString());
        location.setCities(new ArrayList<>(cities));
        return location;
    }

    public static DOProperty getProperty(Value vData) {

        DOProperty property = new DOProperty();
        property.setPid(vData.get("pid").asString());
        property.setPropertyClass(vData.get("propertyClass").asString());
        property.setLocationLatitude(vData.get("locationLatitude").asDouble());
        property.setLocationLongitude(vData.get("locationLongitude").asDouble());
        property.setSellerId(vData.get("sellerId").asString());
        property.setRentAgentId(vData.get("rentAgentId").asString());
        property.setSellAgentId(vData.get("sellAgentId").asString());
        property.setOwnership(vData.get("ownership").asString());
        property.setOwners(vData.get("owners").asString());
        property.setNote(vData.get("note").asString());
        property.setPreviewImageUrl(vData.get("previewImageUrl").asString());
        property.setManagementFee(vData.get("managementFee").asInt());
        property.setRentOrSell(vData.get("rentOrSell").asString());
        property.setStatus(vData.get("status").asString());
        property.setCreatedAt(vData.get("createdAt").asLong());
        property.setUpdatedAt(vData.get("updatedAt").asLong());
        return property;
    }

    public static DOPromotion getPromotion(Value vData) {
        DOPromotion promotion = new DOPromotion();
        promotion.setPromotionId(vData.get("promotionId").asString());
        promotion.setName(vData.get("name").asString());
        promotion.setDescription(vData.get("description").asString());
        promotion.setStatus(vData.get("status").asString());
        promotion.setCreatedAt(vData.get("createdAt").asLong());
        promotion.setUpdatedAt(vData.get("updatedAt").asLong());
        return promotion;
    }

    public static DOActivity getActivity(Value vData) {
        DOActivity activity = new DOActivity();
        activity.setActivityId(vData.get("activityId").asString());
        activity.setName(vData.get("name").asString());
        activity.setDescription(vData.get("description").asString());
        activity.setStatus(vData.get("status").asString());
        activity.setCreatedAt(vData.get("createdAt").asLong());
        activity.setUpdatedAt(vData.get("updatedAt").asLong());
        return activity;
    }

    public static DOPredefinedDocument getPredefinedDocument(Value vData) {
        DOPredefinedDocument predefinedDocument = new DOPredefinedDocument();
        predefinedDocument.setPredefinedDocumentId(vData.get("predefinedDocumentId").asString());
        predefinedDocument.setPropertyClass(vData.get("propertyClass").asString());
        predefinedDocument.setTransactionType(vData.get("transactionType").asString());
        predefinedDocument.setDocumentName(vData.get("documentName").asString());
        predefinedDocument.setDocumentType(vData.get("documentType").asString());
        predefinedDocument.setDocumentDescription(vData.get("documentDescription").asString());
        predefinedDocument.setCreatedAt(vData.get("createdAt").asLong());
        return predefinedDocument;
    }

}
