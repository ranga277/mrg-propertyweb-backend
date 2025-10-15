/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.google.gson.Gson;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.DatabaseException;
import com.mrg.propertyweb.dataaccess.util.DAODataFillUtil;
import com.mrg.propertyweb.dataobject.DOAppointment;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.filters.FilterUtil;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.neo4j.driver.Value;

/**
 *
 * @author Suranga
 */
public class DAOAppointment implements IDAOAppointment {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    Gson gson = new Gson();
    IDbFactory dbFactory;

    DAOAppointment(IDbFactory db) {
        dbFactory = db;
    }

    /**
     * Appointment create
     *
     * @param appointment
     * @return id
     * @throws CustomException
     */
    @Override
    public String create(DOAppointment appointment) throws CustomException {
        

        try {
            String id = UUID.randomUUID().toString();
            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("appointmentId", id);
            params.put("calendarId", appointment.getCalendarId());
            params.put("propertyId", appointment.getPropertyId());
            params.put("summary", appointment.getSummary());
            params.put("isAllDay", appointment.isAllDay());
            params.put("description", appointment.getDescription());
            params.put("timeZone", appointment.getTimeZone());
            params.put("startDateTime", appointment.getStartDateTime());
            params.put("endDateTime", appointment.getEndDateTime());
            params.put("location", appointment.getLocation());
            params.put("attendees", gson.toJson(appointment.getAttendees()));
            params.put("eventType", appointment.getEventType());
            params.put("creator", appointment.getCreator());
            params.put("organizer", appointment.getOrganizer());
            params.put("roleType", appointment.getRoleType());
            params.put("appointmentType", appointment.getAppointmentType());
            params.put("buyerMsg", appointment.getBuyerMsg());
            params.put("sellerMsg", appointment.getSellerMsg());
            params.put("createdAt", currentTime);

            String queryString = "CREATE (a:Appointment {"
                    + "appointmentId:$appointmentId,"
                    + "calendarId:$calendarId,"
                    + "propertyId:$propertyId,"
                    + "summary:$summary,"
                    + "isAllDay:$isAllDay,"
                    + "description:$description,"
                    + "timeZone:$timeZone,"
                    + "startDateTime:$startDateTime,"
                    + "endDateTime:$endDateTime,"
                    + "location:$location,"
                    + "eventType:$eventType,"
                    + "creator:$creator,"
                    + "organizer:$organizer,"
                    + "roleType:$roleType,"
                    + "buyerMsg:$buyerMsg,"
                    + "sellerMsg:$sellerMsg,"
                    + "createdAt:$createdAt,"
                    + "appointmentType:$appointmentType,"
                    + "attendees:$attendees } )";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });

            }

            return id;

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    /**
     * Appointment update
     *
     * @param appointment
     * @throws CustomException
     */
    @Override
    public void update(DOAppointment appointment) throws CustomException {
        try {

            Map<String, Object> params = new HashMap<>();
            params.put("appointmentId", appointment.getAppointmentId());
            params.put("calendarId", appointment.getCalendarId());
            params.put("summary", appointment.getSummary());
            params.put("isAllDay", appointment.isAllDay());
            params.put("description", appointment.getDescription());
            params.put("timeZone", appointment.getTimeZone());
            params.put("startDateTime", appointment.getStartDateTime());
            params.put("endDateTime", appointment.getEndDateTime());
            params.put("location", appointment.getLocation());
            params.put("attendees", gson.toJson(appointment.getAttendees()));
            params.put("eventType", appointment.getEventType());
            params.put("creator", appointment.getCreator());
            params.put("organizer", appointment.getOrganizer());
            params.put("roleType", appointment.getRoleType());
            params.put("appointmentType", appointment.getAppointmentType());
            params.put("buyerMsg", appointment.getBuyerMsg());
            params.put("sellerMsg", appointment.getSellerMsg());

            String queryString = "MATCH (a:Appointment {appointmentId:$appointmentId}) SET "
                    + "a.calendarId = $calendarId,"
                    + "a.summary = $summary,"
                    + "a.isAllDay = $isAllDay,"
                    + "a.description = $description,"
                    + "a.timeZone = $timeZone,"
                    + "a.startDateTime = $startDateTime,"
                    + "a.endDateTime = $endDateTime,"
                    + "a.location = $location,"
                    + "a.attendees = $attendees,"
                    + "a.eventType = $eventType,"
                    + "a.creator = $creator,"
                    + "a.organizer = $organizer,"
                    + "a.roleType = $roleType,"
                     + "a.sellerMsg = $sellerMsg,"
                    + "a.buyerMsg = $buyerMsg,"
                    + "a.appointmentType = $appointmentType,"
                    + "a.attendees = $attendees";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });

            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    /**
     * Appointment details get
     *
     * @param appointmentId
     * @return Appointment details
     * @throws CustomException
     */
    @Override
    public DOAppointment get(String appointmentId) throws CustomException {
        try {
            String queryString = "MATCH (a:Appointment) WHERE a.appointmentId = '" + appointmentId + "' RETURN a";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOAppointment appointment = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        appointment = DAODataFillUtil.getAppointment(vData);
                        break;
                    }

                    return appointment;
                });
            }
        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    /**
     * Appointment delete
     *
     * @param appointmentId
     * @throws CustomException
     */
    @Override
    public void delete(String appointmentId) throws CustomException {
        try {
            String queryString = "MATCH (a:Appointment {appointmentId:'" + appointmentId + "'}) DELETE a";
            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString);
                    return null;
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    /**
     * Appointment is exists by calendarId
     *
     *
     * @param appointmentId
     * @return isExist or not
     * @throws CustomException
     */
    @Override
    public boolean isExistsById(String appointmentId) throws CustomException {
        try {
            String queryString = "MATCH (a:Appointment) WHERE a.appointmentId = '" + appointmentId + "' RETURN a";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        return true;
                    }
                    return false;
                });
            }
        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    /**
     * Appointment list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return Appointment list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOAppointment> list(int skip, int limit, List<DOPropertyFilter> filterData,
            ArrayList<String> orderFields, boolean isDescending) throws CustomException {
        try {

            String label = "Appointment";
            String queryString = "MATCH (a:" + label + ") ";
            String whereClause = "";

            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause("a", (ArrayList<DOPropertyFilter>) filterData);
            }

            if (!whereClause.isEmpty()) {
                queryString = queryString + " WHERE " + whereClause;
            }

            queryString = queryString + " RETURN DISTINCT a ";

            if (orderFields != null && !orderFields.isEmpty()) {
                String orderStr = String.join(",a.", orderFields);
                queryString = queryString + "ORDER BY a." + orderStr;
                if (isDescending) {
                    queryString += " DESC";
                }
            } else {
                queryString = queryString + "ORDER BY a.createdAt";
                if (isDescending) {
                    queryString += " DESC";
                }
            }
            queryString = queryString + " SKIP " + skip + " LIMIT " + limit;

            System.out.println("---------------------------------------Appointment list query String---------------------------------------------------------------");
            System.out.println(queryString);
            System.out.println("---------------------------------------end---------------------------------------------------------------");

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOAppointment> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {
                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        DOAppointment appointment = DAODataFillUtil.getAppointment(vData);
                        list.add(appointment);

                    }
                    return list;
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    /**
     * Appointment count
     *
     * @param filterData
     * @return Appointment count
     * @throws CustomException
     */
    @Override
    public int count(List<DOPropertyFilter> filterData) throws CustomException {

        try {

            String whereClause = "";
            String label = "Appointment";
            String queryString = "MATCH (a:" + label + ") ";

            if (filterData != null && !filterData.isEmpty()) {

                whereClause = FilterUtil.generateWhereClause("a", (ArrayList<DOPropertyFilter>) filterData);
            }

            queryString = queryString + " RETURN count(DISTINCT a) as count ";

            System.out.println("---------------------------------------Appointment count query String---------------------------------------------------------------");
            System.out.println(queryString);
            System.out.println("---------------------------------------end---------------------------------------------------------------");

            try (Session session = dbFactory.getSession()) {

                final String sql = queryString;
                return session.executeRead(tx -> {
                    int count = 0;
                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        count = vData.asInt();
                        break;
                    }
                    return count;
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }

    }

}
