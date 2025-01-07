/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataobject;

import com.google.gson.JsonArray;
import java.util.ArrayList;

/**
 *
 * @author Suranga
 */
public class DOAgent extends DOAgentListItem {

    JsonArray allocateAreas;
    ArrayList<DODocument> documents = new ArrayList<>();

    public JsonArray getAllocateAreas() {
        return allocateAreas;
    }

    public void setAllocateAreas(JsonArray allocateAreas) {
        this.allocateAreas = allocateAreas;
    }

    public ArrayList<DODocument> getDocuments() {
        return documents;
    }

    public void setDocuments(ArrayList<DODocument> documents) {
        this.documents = documents;
    }

}
