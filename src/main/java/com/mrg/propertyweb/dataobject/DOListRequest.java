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
public class DOListRequest {

    private int limit;
    private int skip;
    boolean descending;
    boolean deleted;
    ArrayList<DOPropertyFilter> filterData = new ArrayList<>();
    ArrayList<String> orderFields = new ArrayList<>();

    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        this.limit = limit;
    }

    public int getSkip() {
        return skip;
    }

    public void setSkip(int skip) {
        this.skip = skip;
    }

    public boolean isDescending() {
        return descending;
    }

    public void setDescending(boolean descending) {
        this.descending = descending;
    }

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

    public ArrayList<String> getOrderFields() {
        return orderFields;
    }

    public void setOrderFields(ArrayList<String> orderFields) {
        this.orderFields = orderFields;
    }

}
