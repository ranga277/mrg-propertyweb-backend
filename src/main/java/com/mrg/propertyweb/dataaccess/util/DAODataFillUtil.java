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
import com.mrg.propertyweb.dataobject.DOAgent;
import com.mrg.propertyweb.dataobject.DOAgentListItem;
import com.mrg.propertyweb.dataobject.DOAllocateArea;
import com.mrg.propertyweb.dataobject.DOApartment;
import com.mrg.propertyweb.dataobject.DOBuyer;
import com.mrg.propertyweb.dataobject.DOBuyerListItem;
import com.mrg.propertyweb.dataobject.DOCommunicationTrail;
import com.mrg.propertyweb.dataobject.DOHouse;
import com.mrg.propertyweb.dataobject.DOLand;
import com.mrg.propertyweb.dataobject.DOSeller;
import com.mrg.propertyweb.dataobject.DOSellerListItem;
import com.mrg.propertyweb.dataobject.DOStaff;
import org.neo4j.driver.Value;

/**
 *
 * @author Suranga
 */
public class DAODataFillUtil {

    static Gson gson = new Gson();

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
        document.setDocumentId(vData.get("documentId").asString());
        document.setReferenceId(vData.get("referenceId").asString());
        document.setName(vData.get("name").asString());
        document.setType(vData.get("type").asString());
        document.setDescription(vData.get("description").asString());
        document.setReceived(vData.get("received").asBoolean());
        document.setAccepted(vData.get("accepted").asBoolean());
        document.setSortIndex(vData.get("sortIndex").asInt());
        document.setCreatedAt(vData.get("createdAt").asLong());
        document.setUpdatedAt(vData.get("updatedAt").asLong());
        return document;
    }

    public static DOHouse getHouse(Value vData) {
        DOHouse house = new DOHouse();
        house.setPid(vData.get("pid").asString());
        house.setpType(vData.get("pType").asString());
        house.setDescription(vData.get("description").asString());
        house.setLocation(vData.get("location").asString());
        house.setStatus(vData.get("status").asString());
        house.setRoomCount(vData.get("roomCount").asInt());
        house.setCreatedAt(vData.get("createdAt").asLong());
        house.setUpdatedAt(vData.get("updatedAt").asLong());
        return house;
    }

    public static DOLand getLand(Value vData) {
        DOLand land = new DOLand();
        land.setPid(vData.get("pid").asString());
        land.setpType(vData.get("pType").asString());
        land.setDescription(vData.get("description").asString());
        land.setLocation(vData.get("location").asString());
        land.setStatus(vData.get("status").asString());
        land.setSize(vData.get("size").asInt());
        land.setCreatedAt(vData.get("createdAt").asLong());
        land.setUpdatedAt(vData.get("updatedAt").asLong());
        return land;
    }

    public static DOApartment getApartment(Value vData) {
        DOApartment apartment = new DOApartment();
        apartment.setPid(vData.get("pid").asString());
        apartment.setpType(vData.get("pType").asString());
        apartment.setDescription(vData.get("description").asString());
        apartment.setLocation(vData.get("location").asString());
        apartment.setStatus(vData.get("status").asString());
        apartment.setUnitNo(vData.get("unitNo").asInt());
        apartment.setCreatedAt(vData.get("createdAt").asLong());
        apartment.setUpdatedAt(vData.get("updatedAt").asLong());
        return apartment;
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
        agent.setStatus(vData.get("status").asString());
        agent.setCreatedAt(vData.get("createdAt").asLong());
        agent.setUpdatedAt(vData.get("updatedAt").asLong());
        return agent;
    }

    public static DOStaff getStaff(Value vData) {
        DOStaff staff = new DOStaff();
        staff.setId(vData.get("staffId").asString());
        staff.setFullName(vData.get("fullName").asString());
        staff.setEmail(vData.get("email").asString());
        staff.setMobileNumber(vData.get("mobileNumber").asString());
        staff.setWhatsAppNumber(vData.get("whatsAppNumber").asString());
        staff.setAddress(vData.get("address").asString());
        staff.setIdNumber(vData.get("idNumber").asString());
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
        communicationTrail.setAction(vData.get("action").asString());
        communicationTrail.setType(vData.get("type").asString());
        communicationTrail.setText(vData.get("text").asString());
        communicationTrail.setCreatedAt(vData.get("createdAt").asLong());
        communicationTrail.setUpdatedAt(vData.get("updatedAt").asLong());
        return communicationTrail;
    }
}
