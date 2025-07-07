/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOAppointment;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IDAOAppointment {

    public String create(DOAppointment appointment) throws CustomException;

    public void update(DOAppointment appointment) throws CustomException;

    public DOAppointment get(String appointmentId) throws CustomException;

    public void delete(String appointmentId) throws CustomException;

    public boolean isExistsById(String appointmentId) throws CustomException;

    public ArrayList<DOAppointment> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    public int count(List<DOPropertyFilter> filterData) throws CustomException;

}
