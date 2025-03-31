package com.mrg.propertyweb.dataaccess;

import com.mrg.propertyweb.dataobject.external.DOExternalAppointment;
import com.mrg.propertyweb.dataobject.external.DOExternalDoctor;
import com.mrg.propertyweb.dataobject.external.DOExternalSession;
import com.mrg.propertyweb.exceptions.CustomException;

import java.util.ArrayList;


/**
 * @author yohan
 */
public interface IDAOExternal {

    ArrayList<DOExternalDoctor> getDoctors(String specialty, String location, String name) throws CustomException;

    ArrayList<DOExternalSession> getSessions(String doctorId, Long date) throws CustomException;

    DOExternalSession getSessionById(String sessionId) throws CustomException;

    DOExternalAppointment createAppointment(DOExternalAppointment appointment) throws CustomException;

}
