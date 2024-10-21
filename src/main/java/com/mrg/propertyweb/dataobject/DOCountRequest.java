/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataobject;

import com.mrg.propertyweb.filters.DOPropertyFilter;
import java.util.ArrayList;

/**
 *
 * @author Suranga
 */
public class DOCountRequest {

    boolean deleted;
    private ArrayList<DOPropertyFilter> filterData = new ArrayList<>();

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    
    public ArrayList<DOPropertyFilter> getFilterData() {
        return filterData;
    }

    public void setFilterData(ArrayList<DOPropertyFilter> filterData) {
        this.filterData = filterData;
    }

}
