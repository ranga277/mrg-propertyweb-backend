/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;


import com.mrg.propertyweb.dataaccess.util.DAODataFillUtil;
import com.mrg.propertyweb.dataobject.external.DOExternalAppointment;
import com.mrg.propertyweb.dataobject.external.DOExternalDoctor;
import com.mrg.propertyweb.dataobject.external.DOExternalSession;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.DatabaseException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.neo4j.driver.Value;
import org.neo4j.driver.Values;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Yohan
 */
public class DAOExternal implements IDAOExternal {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    IDbFactory dbFactory;

    DAOExternal(IDbFactory db) {
        dbFactory = db;
    }

    public static long getStartOfDayEpoch(long epochSeconds) {
        return Instant.ofEpochSecond(epochSeconds)
                .atZone(ZoneId.of("Asia/Colombo"))
                .toLocalDate()
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli() / 1000;
    }

    public static long getEndOfDayEpoch(long epochSeconds) {
        return Instant.ofEpochSecond(epochSeconds)
                .atZone(ZoneId.of("Asia/Colombo"))
                .toLocalDate()
                .atTime(LocalTime.MAX)
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli() / 1000;
    }

    @Override
    public ArrayList<DOExternalDoctor> getDoctors(String specialty, String location, String name) throws CustomException {
        ArrayList<DOExternalDoctor> doctors = new ArrayList<>();
        try (Session session = dbFactory.getSession()) {
            StringBuilder whereClause = new StringBuilder();
            List<Object> parameters = new ArrayList<>();

            if (!specialty.isEmpty()) {
                whereClause.append(" toLower(n.specialty) CONTAINS toLower($specialty) ");
                parameters.add(specialty);
            }
            if (!location.isEmpty()) {
                if (!whereClause.isEmpty()) whereClause.append(" AND ");
                whereClause.append(" toLower(n.location) CONTAINS toLower($location) ");
                parameters.add(location);
            }
            if (!name.isEmpty()) {
                if (!whereClause.isEmpty()) whereClause.append(" AND ");
                whereClause.append(" toLower(n.name) CONTAINS toLower($name) ");
                parameters.add(name);
            }

            String cypherQuery = "MATCH (n:ExternalDoctor) " +
                    (!whereClause.isEmpty() ? "WHERE " + whereClause : "") +
                    " RETURN n";

            Result result = session.run(cypherQuery,
                    Values.parameters("specialty", specialty, "location", location, "name", name));

            while (result.hasNext()) {
                Value vData = result.next().fields().get(0).value();
                doctors.add(DAODataFillUtil.getExternalDoctor(vData));
            }
            return doctors;
        } catch (com.mrg.propertyweb.exceptions.CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public ArrayList<DOExternalSession> getSessions(String doctorId, Long date) throws CustomException {
        ArrayList<DOExternalSession> sessions = new ArrayList<>();
        try (Session session = dbFactory.getSession()) {
            StringBuilder whereClause = new StringBuilder();
            List<Object> parameters = new ArrayList<>();

            if (!doctorId.isEmpty()) {
                whereClause.append(" toLower(n.doctorId) CONTAINS toLower($doctorId) ");
                parameters.add(doctorId);
            }

            long dayStart = getStartOfDayEpoch(date);
            long dayEnd = getEndOfDayEpoch(date);
            if (date > 0) {
                if (!whereClause.isEmpty()) whereClause.append(" AND ");
                whereClause.append(" n.startTime >= $start AND n.endTime <= $end ");
                parameters.add(dayStart);
                parameters.add(dayEnd);
            }


            String cypherQuery = "MATCH (n:ExternalSession) " +
                    (!whereClause.isEmpty() ? "WHERE " + whereClause : "") +
                    " RETURN n";

            Result result = session.run(cypherQuery,
                    Values.parameters("doctorId", doctorId, "start", dayStart, "end", dayEnd));

            while (result.hasNext()) {
                Value vData = result.next().fields().get(0).value();
                sessions.add(DAODataFillUtil.getExternalSession(vData));
            }
            return sessions;
        } catch (com.mrg.propertyweb.exceptions.CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public DOExternalSession getSessionById(String sessionId) throws CustomException {
        DOExternalSession session = null;
        try (Session dbSession = dbFactory.getSession()) {
            String cypherQuery = "MATCH (n:ExternalSession {sessionId: $sessionId}) RETURN n";
            Result result = dbSession.run(cypherQuery, Values.parameters("sessionId", sessionId));
            if (result.hasNext()) {
                Value vData = result.next().fields().get(0).value();
                session = DAODataFillUtil.getExternalSession(vData);
            }
            return session;
        } catch (com.mrg.propertyweb.exceptions.CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public DOExternalAppointment createAppointment(DOExternalAppointment appointment) throws CustomException {

        try (Session dbSession = dbFactory.getSession()) {
            // Create appointment
            String createAppointmentQuery = "CREATE (a:ExternalAppointment {appointmentId: $appointmentId, sessionId: $sessionId, patientName: $patientName, doctorId: $doctorId, mobile: $mobile, number: $number, age: $age, status: $status}) RETURN a";
            dbSession.run(createAppointmentQuery, Values.parameters(
                    "appointmentId", appointment.getAppointmentId(),
                    "sessionId", appointment.getSessionId(),
                    "patientName", appointment.getPatientName(),
                    "mobile", appointment.getMobile(),
                    "doctorId", appointment.getDoctorId(),
                    "number", appointment.getNumber(),
                    "age", appointment.getAge(),
                    "status", appointment.getStatus()));

            // Increment session current number
            String incrementSessionQuery = "MATCH (s:ExternalSession {sessionId: $sessionId}) SET s.currentNumber = s.currentNumber + 1, s.status = CASE WHEN s.currentNumber + 1 >= s.maxNumber THEN 'FULL' ELSE s.status END RETURN s";
            Result result = dbSession.run(incrementSessionQuery, Values.parameters("sessionId", appointment.getSessionId()));

            if (result.hasNext()) {
                System.out.println("Session updated");
            }

            return appointment;
        } catch (com.mrg.propertyweb.exceptions.CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

}
