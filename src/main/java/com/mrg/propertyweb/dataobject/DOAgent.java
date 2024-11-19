/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataobject;

import java.util.ArrayList;

/**
 *
 * @author Suranga
 */
public class DOAgent extends DOAgentListItem {

    ArrayList<DOLocation> allocateAreas = new ArrayList<>();
    ArrayList<DODocument> documents = new ArrayList<>();

    public ArrayList<DODocument> getDocuments() {
        return documents;
    }

    public void setDocuments(ArrayList<DODocument> documents) {
        this.documents = documents;
    }

    public ArrayList<DOLocation> getAllocateAreas() {
        return allocateAreas;
    }

    public void setAllocateAreas(ArrayList<DOLocation> allocateAreas) {
        this.allocateAreas = allocateAreas;
    }

}
