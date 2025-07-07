/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.service;

import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOAppointment;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IAppointmentManager {

    /**
     * Create Appointment
     *
     * @param appointment
     * @return appointment details
     * @throws CustomException
     */
    public DOAppointment create(DOAppointment appointment) throws CustomException;

    /**
     * Update Appointment
     *
     * @param appointment
     * @return appointment details
     * @throws CustomException
     */
    public DOAppointment update(DOAppointment appointment) throws CustomException;

    /**
     * get Appointment details
     *
     * @param calendarId
     * @return appointment details
     * @throws CustomException
     */
    public DOAppointment get(String calendarId) throws CustomException;

    /**
     * delete appointment
     *
     * @param calendarId
     * @throws CustomException
     */
    public void delete(String calendarId) throws CustomException;

    /**
     * get appointment list
  
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return appointment list
     * @throws CustomException
     */
    public ArrayList<DOAppointment> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    /**
     *
     * get appointment count
     *
     * @param filterData
     * @return appointment count
     * @throws CustomException
     */
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException;

}
