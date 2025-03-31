/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.service;


import com.mrg.propertyweb.dataobject.external.DOExternalAppointment;
import com.mrg.propertyweb.dataobject.external.DOExternalDoctor;
import com.mrg.propertyweb.dataobject.external.DOExternalSession;
import com.mrg.propertyweb.exceptions.CustomException;

import java.util.ArrayList;

/**
 * @author Yohan
 */
public interface IExternalManager {

    ArrayList<DOExternalDoctor> getDoctors(String specialty, String location, String name) throws CustomException;

    ArrayList<DOExternalSession> getSessions(String doctorId, String date) throws CustomException;

    DOExternalAppointment createAppointment(DOExternalAppointment appointment) throws CustomException;

}
