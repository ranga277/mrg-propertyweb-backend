/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.base;

import com.google.gson.JsonArray;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.mrg.propertyweb.dataaccess.Neo4jDbDAOFactory;
import com.mrg.propertyweb.util.InputValidatorUtil;
import com.mrg.propertyweb.dataaccess.IDAOFactory;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.service.IAppointmentManager;
import com.mrg.propertyweb.dataaccess.IDAOAppointment;
import com.mrg.propertyweb.dataobject.DOAppointment;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public class AppointmentManager implements IAppointmentManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    IDAOFactory daoFactory;
    IDAOAppointment daoAppointment;

    /**
     * Constructor
     *
     * @param db
     * @since 1.0
     */
    public AppointmentManager(IDbFactory db) {
        daoFactory = new Neo4jDbDAOFactory(db);
    }

    /**
     * Create Appointment
     *
     * @param appointment
     * @return appointment details
     * @throws CustomException
     */
    @Override
    public DOAppointment create(DOAppointment appointment) throws CustomException {
        daoAppointment = daoFactory.getAppointmentDAO();
        try {
            //dbs.startTrananaction();
            if (appointment == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String calendarId = InputValidatorUtil.validateStringProperty("Calendar Id", appointment.getCalendarId());
            appointment.setCalendarId(calendarId);

            if (daoAppointment.isExistsById(calendarId)) {
                throw new AlreadyExistException("Calendar Id already exist. Calendar Id : " + calendarId);
            }

            JsonArray attendees = appointment.getAttendees();
            if (attendees == null) {
                attendees = new JsonArray();
            }
            appointment.setAttendees(attendees);

            String summary = InputValidatorUtil.fillDefaultPropertyValues(appointment.getSummary());
            appointment.setSummary(summary);

            String description = InputValidatorUtil.fillDefaultPropertyValues(appointment.getDescription());
            appointment.setDescription(description);

            String appointmentId = daoAppointment.create(appointment);

            DOAppointment appointmentData = daoAppointment.get(appointmentId);

            return appointmentData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * Update Appointment
     *
     * @param appointment
     * @return appointment details
     * @throws CustomException
     */
    @Override
    public DOAppointment update(DOAppointment appointment) throws CustomException {

        daoAppointment = daoFactory.getAppointmentDAO();
        try {

            if (appointment == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String appointmentId = InputValidatorUtil.validateStringProperty("Appointment Id", appointment.getAppointmentId());
            appointment.setAppointmentId(appointmentId);

            if (!daoAppointment.isExistsById(appointmentId)) {
                throw new DoesNotExistException("Appointment Id does not exist. Appointment Id : " + appointmentId);
            }

            JsonArray attendees = appointment.getAttendees();
            if (attendees == null) {
                attendees = new JsonArray();
            }
            appointment.setAttendees(attendees);

            String summary = InputValidatorUtil.fillDefaultPropertyValues(appointment.getSummary());
            appointment.setSummary(summary);

            String description = InputValidatorUtil.fillDefaultPropertyValues(appointment.getDescription());
            appointment.setDescription(description);

            daoAppointment.update(appointment);
            DOAppointment appointmentData = daoAppointment.get(appointmentId);

            return appointmentData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get Appointment details
     *
     * @param appointmentId
     * @return appointment details
     * @throws CustomException
     */
    @Override
    public DOAppointment get(String appointmentId) throws CustomException {

        daoAppointment = daoFactory.getAppointmentDAO();
        try {

            appointmentId = InputValidatorUtil.validateStringProperty("Appointment Id", appointmentId);

            if (!daoAppointment.isExistsById(appointmentId)) {
                throw new DoesNotExistException("Appointment Id does not exist. Appointment Id : " + appointmentId);
            }

            return daoAppointment.get(appointmentId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * delete appointment
     *
     * @param appointmentId
     * @throws CustomException
     */
    @Override
    public void delete(String appointmentId) throws CustomException {

        daoAppointment = daoFactory.getAppointmentDAO();
        try {

            appointmentId = InputValidatorUtil.validateStringProperty("Appointment Id", appointmentId);

            if (!daoAppointment.isExistsById(appointmentId)) {
                throw new DoesNotExistException("Appointment Id does not exist. Appointment Id : " + appointmentId);
            }
            daoAppointment.delete(appointmentId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get appointment list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return appointment list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOAppointment> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        daoAppointment = daoFactory.getAppointmentDAO();
        try {

            if (skip <= 0) {
                skip = 0;
            }
            if (limit <= 0) {
                limit = 20;
            }

            return daoAppointment.list(skip, limit, filterData, orderFields, isDescending);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     *
     * get appointment count
     *
     * @param filterData
     * @return appointment count
     * @throws CustomException
     */
    @Override
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException {

        daoAppointment = daoFactory.getAppointmentDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {

            countResult.setCount(daoAppointment.count(filterData));

            return countResult;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

}
