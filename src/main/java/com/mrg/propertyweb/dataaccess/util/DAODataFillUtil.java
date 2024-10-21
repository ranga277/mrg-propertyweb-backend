/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess.util;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.mrg.propertyweb.dataobject.DOPerson;
import com.mrg.propertyweb.dataobject.DOAccount;
import com.mrg.propertyweb.dataobject.DOProperty;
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
        account.setCreatedAt(vData.get("createdAt").asInt());
        return account;
    }

    public static DOPerson getPerson(Value vData) {
        DOPerson person = new DOPerson();
        person.setPersonId(vData.get("personId").asString());
        person.setType(vData.get("type").asString());
        person.setFullName(vData.get("fullName").asString());
        person.setEmail(vData.get("email").asString());
        person.setPhoneNumber(vData.get("phoneNumber").asString());
        person.setCreatedAt(vData.get("createdAt").asInt());
        return person;
    }

    public static DOProperty getProperty(Value vData) {
        DOProperty property = new DOProperty();
        property.setPropertyId(vData.get("propertyId").asString());
        property.setType(vData.get("type").asString());
        property.setDescription(vData.get("description").asString());
        property.setLocation(vData.get("location").asString());
        property.setCreatedAt(vData.get("createdAt").asInt());
        return property;
    }

}
