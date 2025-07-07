/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.mrg.propertyweb.dbmanager.IDbFactory;

/**
 *
 * @author suranga
 */
public class Neo4jDbDAOFactory implements IDAOFactory {

    IDbFactory dbFactory;

    public Neo4jDbDAOFactory(IDbFactory db) {
        dbFactory = db;
    }

    @Override
    public IDAOAccount getAccountDAO() {
        return new DAOAccount(dbFactory);
    }

    @Override
    public IDAODocument getDocumentDAO() {
        return new DAODocument(dbFactory);
    }

    @Override
    public IDAOHouse getHouseDAO() {
        return new DAOHouse(dbFactory);
    }

    @Override
    public IDAOLand getLandDAO() {
        return new DAOLand(dbFactory);
    }

    @Override
    public IDAOApartmentUnit getApartmentUnitDAO() {
        return new DAOApartmentUnit(dbFactory);
    }

    @Override
    public IDAOBuyer getBuyerDAO() {
        return new DAOBuyer(dbFactory);
    }

    @Override
    public IDAOSeller getSellerDAO() {
        return new DAOSeller(dbFactory);
    }

    @Override
    public IDAOAgent getAgentDAO() {
        return new DAOAgent(dbFactory);
    }

    @Override
    public IDAOStaff getStaffDAO() {
        return new DAOStaff(dbFactory);
    }

    @Override
    public IDAOCommunicationTrail getCommunicationTrailDAO() {
        return new DAOCommunicationTrail(dbFactory);
    }

    @Override
    public IDAOProject getProjectDAO() {
        return new DAOProject(dbFactory);
    }

    @Override
    public IDAOApartmentProject getApartmentProjectDAO() {
        return new DAOApartmentProject(dbFactory);
    }

    @Override
    public IDAOApartmentBuyer getApartmentBuyerDAO() {
        return new DAOApartmentBuyer(dbFactory);
    }

    @Override
    public IDAOProperty getPropertyDAO() {
        return new DAOProperty(dbFactory);
    }

    @Override
    public IDAOHouseBuyer getHouseBuyerDAO() {
        return new DAOHouseBuyer(dbFactory);
    }

    @Override
    public IDAOPromotion getPromotionDAO() {
        return new DAOPromotion(dbFactory);
    }

    @Override
    public IDAOLandBuyer getLandBuyerDAO() {
        return new DAOLandBuyer(dbFactory);
    }

    @Override
    public IDAOCommon getCommonDAO() {
        return new DAOCommon(dbFactory);
    }

    @Override
    public IDAOAppointment getAppointmentDAO() {
        return new DAOAppointment(dbFactory);
    }

}
