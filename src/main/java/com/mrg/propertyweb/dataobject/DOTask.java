/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataobject;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Madushan
 */
public class DOTask {

    private String taskId;
    private String tid;
    private String pid;
    private String taskName;
    private String taskAssignor;
    private String taskAssignee;    
    private long taskAssignDate;
    private long taskEndDate;
    private String taskAction;
    private String taskComment;
    private String taskAssigneeComment;
    private boolean createEvent;
    private String calendar;
    private long eventStartAt;
    private List<DOTaskLabel> labelList = new ArrayList<>();
    private String parentTaskId;
    private List<DOTask> subTasks = new ArrayList<>();
    private String propertyClass;
    private double locationLatitude;
    private double locationLongitude;
    private String eventNote;
    private String location;
    private boolean isAllDay;
    private long createdAt;
    private long updatedAt;

    public String getTaskId() {
        return taskId;
    }

    public String getPid() {
        return pid;
    }

    public String getTid() {
        return tid;
    }

    public void setTid(String tid) {
        this.tid = tid;
    }

    public String getTaskName() {
        return taskName;
    }

    public String getTaskAssignor() {
        return taskAssignor;
    }

    public String getTaskAssignee() {
        return taskAssignee;
    }

    public long getTaskAssignDate() {
        return taskAssignDate;
    }

    public long getTaskEndDate() {
        return taskEndDate;
    }

    public String getTaskAction() {
        return taskAction;
    }

    public String getTaskComment() {
        return taskComment;
    }

    public String getTaskAssigneeComment() {
        return taskAssigneeComment;
    }

    public boolean isCreateEvent() {
        return createEvent;
    }

    public String getCalendar() {
        return calendar;
    }

    public long getEventStartAt() {
        return eventStartAt;
    }

    public List<DOTaskLabel> getLabelList() {
        return labelList;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public void setPid(String pid) {
        this.pid = pid;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    public void setTaskAssignor(String taskAssignor) {
        this.taskAssignor = taskAssignor;
    }

    public void setTaskAssignee(String taskAssignee) {
        this.taskAssignee = taskAssignee;
    }

    public void setTaskAssignDate(long taskAssignDate) {
        this.taskAssignDate = taskAssignDate;
    }

    public void setTaskEndDate(long taskEndDate) {
        this.taskEndDate = taskEndDate;
    }

    public void setTaskAction(String taskAction) {
        this.taskAction = taskAction;
    }

    public void setTaskComment(String taskComment) {
        this.taskComment = taskComment;
    }

    public void setCreateEvent(boolean createEvent) {
        this.createEvent = createEvent;
    }

    public void setTaskAssigneeComment(String taskAssigneeComment) {
        this.taskAssigneeComment = taskAssigneeComment;
    }

    public void setCalendar(String calendar) {
        this.calendar = calendar;
    }

    public void setEventStartAt(long eventStartat) {
        this.eventStartAt = eventStartat;
    }

    public void setLabelList(List<DOTaskLabel> labelList) {
        this.labelList = labelList;
    }

    public String getParentTaskId() {
        return parentTaskId;
    }

    public List<DOTask> getSubTasks() {
        return subTasks;
    }

    public void setParentTaskId(String parentTaskId) {
        this.parentTaskId = parentTaskId;
    }

    public void setSubTasks(List<DOTask> subTasks) {
        this.subTasks = subTasks;
    }

    public String getPropertyClass() {
        return propertyClass;
    }

    public void setPropertyClass(String propertyClass) {
        this.propertyClass = propertyClass;
    }

    public double getLocationLatitude() {
        return locationLatitude;
    }

    public double getLocationLongitude() {
        return locationLongitude;
    }

    public String getEventNote() {
        return eventNote;
    }

    public String getLocation() {
        return location;
    }

    public boolean isIsAllDay() {
        return isAllDay;
    }

    public void setLocationLatitude(double locationLatitude) {
        this.locationLatitude = locationLatitude;
    }

    public void setLocationLongitude(double locationLongitude) {
        this.locationLongitude = locationLongitude;
    }

    public void setEventNote(String eventNote) {
        this.eventNote = eventNote;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setIsAllDay(boolean isAllDay) {
        this.isAllDay = isAllDay;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

}
