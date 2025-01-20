/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.mrg.propertyweb.dataobject.DOActivity;
import com.mrg.propertyweb.dataobject.DOAgent;
import com.mrg.propertyweb.dataobject.DOBuyer;
import com.mrg.propertyweb.dataobject.DOPredefinedDocument;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOProperty;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IDAOProperty {

    public boolean isExistsById(String pid) throws CustomException;

    public boolean isExistsByPropertyId(String propertyId) throws CustomException;

    public DOProperty getProperty(String pid) throws CustomException;

    public void setPropertyStatus(String pid, String status) throws CustomException;

    public ArrayList<DOProperty> list(String userId, int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    public int count(String userId, List<DOPropertyFilter> filterData) throws CustomException;

    public String createPredefinedDocument(DOPredefinedDocument predefinedDocument) throws CustomException;

    public DOPredefinedDocument getPredefinedDocument(String predefinedDocumentId) throws CustomException;

    public ArrayList<DOPredefinedDocument> predefinedDocumentListByClassAndType(String propertyClass, String transactionType) throws CustomException;

    public ArrayList<DOActivity> activityList(String pid, String promotionId) throws CustomException;

    public String createActivity(String pid, String promotionId, DOActivity activity) throws CustomException;

    public void updateActivity(String pid, String promotionId, DOActivity activity) throws CustomException;

    public DOActivity getActivity(String pid, String promotionId, String activityId) throws CustomException;

    public void deleteActivity(String pid, String promotionId, String activityId) throws CustomException;

    public boolean isExistsByActivityId(String pid, String promotionId, String activityId) throws CustomException;

    public DOAgent getClosestAgent(String propertyClass, String transactionType, String province, String district, String dsDivision, double price, String categoryStr) throws CustomException;

    public void setStatus(String pid, String status) throws CustomException;

    public String getStatus(String pid) throws CustomException;

    public ArrayList<DOBuyer> buyerList(String pid) throws CustomException;

}
