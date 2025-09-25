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
import com.mrg.propertyweb.dataobject.DOStaffTaskLabel;
import com.mrg.propertyweb.dataobject.DOTask;
import com.mrg.propertyweb.dataobject.DOWorkflow;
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

    public boolean isExistsWorkflow(String id) throws CustomException;

    public boolean isExistsWorkflow(String id, String pid, String buyerId) throws CustomException;

    public String addWorkflow(String userId, DOWorkflow workflow) throws CustomException;

    public void updateWorkflow(String userId, DOWorkflow workflow) throws CustomException;

    public DOWorkflow getWorkflow(String id) throws CustomException;

    public void deleteWorkflow(String id) throws CustomException;

    public ArrayList<DOWorkflow> getWorkflowList(String pid, String buyerId, String name) throws CustomException;

    public String createTask(DOTask task) throws CustomException;

    public DOTask getTask(String taskId) throws CustomException;

    public String updateTask(DOTask task) throws CustomException;

    public boolean isTaskExistsById(String id) throws CustomException;

    public boolean deleteTask(String taskId) throws CustomException;

    public ArrayList<DOTask> getTaskList(int skip, int limit, List<DOPropertyFilter> filterData,
            ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    public int getTaskCount(List<DOPropertyFilter> filterData) throws CustomException;

    public String addStaffTaskLabel(DOStaffTaskLabel staffTaskLabel) throws CustomException;

    public String updateStaffTaskLabel(DOStaffTaskLabel staffTaskLabel) throws CustomException;

    public DOStaffTaskLabel getStaffTaskLabel(String id) throws CustomException;

    public void deleteStaffTaskLabel(String id) throws CustomException;

    public ArrayList<DOStaffTaskLabel> getStaffTaskLabelList(int skip, int limit) throws CustomException;

    public int getStaffTaskLabelCount() throws CustomException;

    public boolean isStaffTaskLabelStaffId(String id) throws CustomException;
}
