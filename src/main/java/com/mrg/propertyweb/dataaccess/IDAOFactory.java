/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

/**
 *
 * @author suranga
 */
public interface IDAOFactory {

    public IDAOAccount getAccountDAO();

    public IDAODocument getDocumentDAO();

    public IDAOHouse getHouseDAO();

    public IDAOLand getLandDAO();

    public IDAOApartmentUnit getApartmentUnitDAO();

    public IDAOBuyer getBuyerDAO();

    public IDAOSeller getSellerDAO();

    public IDAOAgent getAgentDAO();

    public IDAOStaff getStaffDAO();

    public IDAOCommunicationTrail getCommunicationTrailDAO();

    public IDAOProject getProjectDAO();

    public IDAOApartmentProject getApartmentProjectDAO();

    public IDAOApartmentBuyer getApartmentBuyerDAO();

    public IDAOHouseBuyer getHouseBuyerDAO();

    public IDAOLandBuyer getLandBuyerDAO();

    public IDAOProperty getPropertyDAO();

    public IDAOPromotion getPromotionDAO();

    public IDAOCommon getCommonDAO();

    public IDAOAppointment getAppointmentDAO();

}
