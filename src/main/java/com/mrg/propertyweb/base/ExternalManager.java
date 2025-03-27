/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this position file, choose Tools | Positions
 * and open the position in the editor.
 */
package com.mrg.propertyweb.base;


import com.mrg.propertyweb.dataaccess.IDAOExternal;
import com.mrg.propertyweb.dataaccess.IDAOFactory;
import com.mrg.propertyweb.dataaccess.Neo4jDbDAOFactory;
import com.mrg.propertyweb.dataaccess.util.DAOIDGenerator;
import com.mrg.propertyweb.dataobject.external.DOExternalAppointment;
import com.mrg.propertyweb.dataobject.external.DOExternalDoctor;
import com.mrg.propertyweb.dataobject.external.DOExternalSession;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.DoesNotExistException;
import com.mrg.propertyweb.exceptions.InvalidInputException;
import com.mrg.propertyweb.exceptions.UnknownException;
import com.mrg.propertyweb.service.IExternalManager;
import com.mrg.propertyweb.util.DataUtil;
import com.mrg.propertyweb.util.InputValidatorUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;

/**
 * @author yohan
 */
public class ExternalManager implements IExternalManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    IDbFactory dbFactory;
    IDAOFactory daoFactory;

    /**
     * Constructor
     *
     * @param db db factory object
     * @since 1.0
     */
    public ExternalManager(IDbFactory db) {
        this.dbFactory = db;
        daoFactory = new Neo4jDbDAOFactory(db);
    }

    @Override
    public ArrayList<DOExternalDoctor> getDoctors(String specialty, String location, String name) throws CustomException {
        IDAOExternal daoExternal = daoFactory.getExternalDAO();
        try {

            location = InputValidatorUtil.fillDefaultPropertyValues(location);
            name = InputValidatorUtil.fillDefaultPropertyValues(name);
            specialty = InputValidatorUtil.fillDefaultPropertyValues(specialty);


            return daoExternal.getDoctors(specialty, location, name);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    @Override
    public ArrayList<DOExternalSession> getSessions(String doctorId, String date) throws CustomException {
        IDAOExternal daoExternal = daoFactory.getExternalDAO();
        try {

            doctorId = InputValidatorUtil.fillDefaultPropertyValues(doctorId);
            date = InputValidatorUtil.fillDefaultPropertyValues(date);
            long epoch = 0L;
            if (!date.isEmpty()) {
                LocalDate localDate = LocalDate.parse(date);
                epoch = localDate.atStartOfDay(ZoneId.systemDefault()).toEpochSecond();
            }
            return daoExternal.getSessions(doctorId, epoch);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    @Override
    public DOExternalAppointment createAppointment(DOExternalAppointment appointment) throws CustomException {
        IDAOExternal daoExternal = daoFactory.getExternalDAO();
        try {
            String appointmentId = DAOIDGenerator.getId("appointment", "AP-", DataUtil.FORMAT_5);
            appointment.setAppointmentId(appointmentId);
            appointment.setStatus("NEW");

            String sessionId = InputValidatorUtil.validateStringProperty("Session Id", appointment.getSessionId());
            DOExternalSession session = daoExternal.getSessionById(sessionId);
            if (session == null) {
                throw new DoesNotExistException("Session does not exist");
            }
            if (session.getStatus().equals("FULL")) {
                throw new InvalidInputException("Session is full. Please select another session");
            }
            return daoExternal.createAppointment(appointment);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

}
