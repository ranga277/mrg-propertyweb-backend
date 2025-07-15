/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.service;

import com.mrg.propertyweb.dataobject.DOFieldOfficer;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOStaff;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.dataobject.DOStatusDetail;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IStaffManager {

    /**
     * Create Staff
     *
     * @param staff
     * @return staff details
     * @throws CustomException
     */
    public DOStaff create(DOStaff staff) throws CustomException;

    /**
     * Update Staff
     *
     * @param staff
     * @return staff details
     * @throws CustomException
     */
    public DOStaff update(DOStaff staff) throws CustomException;

    /**
     * get Staff details
     *
     * @param staffId
     * @return staff details
     * @throws CustomException
     */
    public DOStaff get(String staffId) throws CustomException;

    /**
     * activate Staff
     *
     * @param staffId
     * @return staff details
     * @throws CustomException
     */
    public DOStaff activate(String staffId) throws CustomException;

    /**
     * deactivate Staff
     *
     * @param staffId
     * @return staff details
     * @throws CustomException
     */
    public DOStaff deactivate(String staffId) throws CustomException;

    /**
     * delete staff
     *
     * @param staffId
     * @throws CustomException
     */
    public void delete(String staffId) throws CustomException;

    /**
     * get staff list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return staff list
     * @throws CustomException
     */
    public ArrayList<DOStaff> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    /**
     *
     * get staff count
     *
     * @param filterData
     * @return staff count
     * @throws CustomException
     */
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException;

    /**
     *
     * @param staffId
     * @param status
     * @throws CustomException
     */
    public void setStatus(String staffId, String status) throws CustomException;

    /**
     *
     * @param staffId
     * @return
     * @throws CustomException
     */
    public DOStatusDetail getStatus(String staffId) throws CustomException;

    /**
     *
     * @return @throws CustomException
     */
    public ArrayList<DOFieldOfficer> fieldOfficerList() throws CustomException;
}
