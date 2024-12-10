/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.google.gson.Gson;
import com.mrg.propertyweb.dataaccess.util.DAOCommonDataUtil;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.DatabaseException;
import com.mrg.propertyweb.dataaccess.util.DAODataFillUtil;
import com.mrg.propertyweb.dataaccess.util.DAOIDGenerator;
import com.mrg.propertyweb.dataobject.DOApartmentUnit;
import com.mrg.propertyweb.dataobject.DOApartmentUnitParking;
import com.mrg.propertyweb.dataobject.DODocument;
import com.mrg.propertyweb.dataobject.DOPredefinedDocument;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.filters.FilterUtil;
import com.mrg.propertyweb.util.DataUtil;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.neo4j.driver.Value;
import org.neo4j.driver.Record;

/**
 *
 * @author Suranga
 */
public class DAOApartmentUnit implements IDAOApartmentUnit {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    IDbFactory dbFactory;
    Gson gson = new Gson();

    DAOApartmentUnit(IDbFactory db) {
        dbFactory = db;
    }

    /**
     * Apartment Unit create
     *
     * @param apartmentUnit
     * @param predefinedDocuments
     * @return id
     * @throws CustomException
     */
    @Override
    public String create(DOApartmentUnit apartmentUnit, ArrayList<DOPredefinedDocument> predefinedDocuments) throws CustomException {

        try {

            String id = DAOIDGenerator.getId("apartmentUnit");

            long currentTime = Instant.now().getEpochSecond();

            String qString = "CREATE (au:ApartmentUnit {"
                    + "pid:'" + id + "', "
                    + "projectId:'" + apartmentUnit.getProjectId() + "', "
                    + "unitNo:'" + apartmentUnit.getUnitNo() + "', "
                    + "noOfUnitsOnFloor:" + apartmentUnit.getNoOfUnitsOnFloor() + ", "
                    + "towerNoOrName:'" + apartmentUnit.getTowerNoOrName() + "', "
                    + "floorNo:" + apartmentUnit.getFloorNo() + ", "
                    + "noOfRooms:" + apartmentUnit.getNoOfRooms() + ", "
                    + "noOfACs:" + apartmentUnit.getNoOfACs() + ", "
                    + "noOfAttachedBathrooms:" + apartmentUnit.getNoOfAttachedBathrooms() + ", "
                    + "noOfCommonBathrooms:" + apartmentUnit.getNoOfCommonBathrooms() + ", "
                    + "unitAreaSqft:" + apartmentUnit.getUnitAreaSqft() + ", "
                    + "noOfBalconies:" + apartmentUnit.getNoOfBalconies() + ", "
                    + "furniture:'" + apartmentUnit.getFurniture() + "', "
                    + "noOfParkings:" + apartmentUnit.getNoOfParkings() + ", "
                    + "views:'" + apartmentUnit.getViews() + "', "
                    + "views:" + gson.toJson(apartmentUnit.getViews()) + ", "
                    + "unitDirection:'" + apartmentUnit.getUnitDirection() + "', "
                    + "condition:'" + apartmentUnit.getCondition() + "', "
                    + "maidRoom:" + apartmentUnit.isMaidRoom() + ", "
                    + "maidToiletAndBathroom:" + apartmentUnit.isMaidToiletAndBathroom() + ", "
                    + "inspectionPersonName:'" + apartmentUnit.getInspectionPersonName() + "', "
                    + "inspectionPersonContact:'" + apartmentUnit.getInspectionPersonContact() + "', "
                    + "occupation:'" + apartmentUnit.getOccupation() + "' "
                    + "})"
                    + " -[:HAS_PROPERTY]->(p:Property  {"
                    + "pid:'" + id + "', "
                    + "locationLatitude:" + apartmentUnit.getLocationLatitude() + ", "
                    + "locationLongitude:" + apartmentUnit.getLocationLongitude() + ", "
                    + "locationCity:'" + apartmentUnit.getLocationCity() + "', "
                    + "status:'" + DataUtil.STATUS_REGISTERED + "', "
                    + "propertyClass:'" + apartmentUnit.getPropertyClass() + "',"
                    + "sellerId:'" + apartmentUnit.getSellerId() + "', "
                    + "rentAgentId:'" + apartmentUnit.getRentAgentId() + "', "
                    + "sellAgentId:'" + apartmentUnit.getSellAgentId() + "', "
                    + "ownership:'" + apartmentUnit.getOwnership() + "', "
                    + "owners:'" + apartmentUnit.getOwners() + "', "
                    + "note:'" + apartmentUnit.getNote() + "', "
                    + "previewImageUrl:'" + apartmentUnit.getPreviewImageUrl() + "', "
                    + "managementFee:" + apartmentUnit.getManagementFee() + ", "
                    + "rentOrSell:'" + apartmentUnit.getRentOrSell() + "', "
                    + "createdAt:" + currentTime + ", "
                    + "exclusive: " + apartmentUnit.isExclusive() + ", "
                    + "updatedAt:0, "
                    + "deleted:false"
                    + "} )";

            if ((apartmentUnit.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_SELL) || apartmentUnit.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_BOTH)) && apartmentUnit.getSellInformation() != null) {
                qString += " ,(p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(s:SellInformation  {"
                        + "paymentStatus:'" + apartmentUnit.getSellInformation().getPaymentStatus() + "',"
                        + "deedStatus:'" + apartmentUnit.getSellInformation().getDeedStatus() + "',"
                        + "price:" + apartmentUnit.getSellInformation().getPrice() + ","
                        + "includeManagementFee: " + apartmentUnit.getSellInformation().isIncludeManagementFee() + ", "
                        + "managementFee:" + apartmentUnit.getSellInformation().getManagementFee() + ","
                        + "negotiable: " + apartmentUnit.getSellInformation().isNegotiable() + ", "
                        + "includingSinkingFund: " + apartmentUnit.getSellInformation().isIncludingSinkingFund() + ", "
                        + "sinkingFund:" + apartmentUnit.getSellInformation().getSinkingFund() + " "
                        + "} )";
            }

            if ((apartmentUnit.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_RENT) || apartmentUnit.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_BOTH)) && apartmentUnit.getRentInformation() != null) {
                qString += " ,(p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(r:RentInformation  {"
                        + "paymentStatus:'" + apartmentUnit.getRentInformation().getPaymentStatus() + "',"
                        + "onlyForeigners:" + apartmentUnit.getRentInformation().isOnlyForeigners() + ","
                        + "minimumTermMonths:" + apartmentUnit.getRentInformation().getMinimumTermMonths() + ","
                        + "rentInAdvanceMonth:" + apartmentUnit.getRentInformation().getRentInAdvanceMonth() + ","
                        + "securityDeposit:" + apartmentUnit.getRentInformation().getSecurityDeposit() + ","
                        + "rentFee:" + apartmentUnit.getRentInformation().getRentFee() + ","
                        + "includeManagementFee:" + apartmentUnit.getRentInformation().isIncludeManagementFee() + ","
                        + "managementFee:" + apartmentUnit.getRentInformation().getManagementFee() + ","
                        + "negotiable: " + apartmentUnit.getRentInformation().isNegotiable() + ", "
                        + "includingSinkingFund: " + apartmentUnit.getRentInformation().isIncludingSinkingFund() + ", "
                        + "sinkingFund:" + apartmentUnit.getRentInformation().getSinkingFund() + ""
                        + "} )";
            }

            if (!predefinedDocuments.isEmpty()) {
                for (int i = 0; i < predefinedDocuments.size(); i++) {
                    DOPredefinedDocument predefinedDocument = predefinedDocuments.get(i);
                    String preferedId = UUID.randomUUID().toString();
                    qString += ",(au) -[:" + DAOCommonDataUtil.R_DOCUMENT + "]->(:Document {documentId:'" + preferedId + "', referenceId:'" + id + "', remark:'', name:'" + predefinedDocument.getDocumentName() + "',description:'" + predefinedDocument.getDocumentDescription() + "',type:'" + predefinedDocument.getPropertyClass() + "_" + predefinedDocument.getTransactionType() + "',status:'" + DataUtil.STATUS_NEW + "',accepted: false ,received:false,predefined:true,sortIndex:" + i + ", createdAt : " + currentTime + ", updatedAt : 0}  )";
                }
            }

            if (!apartmentUnit.getParkings().isEmpty()) {
                for (DOApartmentUnitParking apartmentUnitParking : apartmentUnit.getParkings()) {
                    qString += ",(au) -[:" + DAOCommonDataUtil.R_PARKING + "]->(:ApartmentUnitParking  {covered:'" + apartmentUnitParking.getCovered() + "', identification:'" + apartmentUnitParking.getIdentification() + "'} )";
                }
            }

            String layoutQuery = "";
            if (!apartmentUnit.getUnitLayouts().isEmpty()) {
                for (DODocument unitLayout : apartmentUnit.getUnitLayouts()) {
                    layoutQuery += " WITH au MATCH (lo:Document {documentId: '" + unitLayout.getDocumentId() + "'}) CREATE (au)-[:" + DAOCommonDataUtil.R_UNIT_LAYOUT + "]->(lo)";
                }
            }

            if (!apartmentUnit.getAttachedPhotos().isEmpty()) {
                for (DODocument attachedPhoto : apartmentUnit.getAttachedPhotos()) {
                    layoutQuery += " WITH au MATCH (ap:Document {documentId: '" + attachedPhoto.getDocumentId() + "'}) SET ap.sortIndex = " + attachedPhoto.getSortIndex() + " CREATE (au)-[:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]->(ap)";
                }
            }

            if (!apartmentUnit.getSellerId().isEmpty()) {
                layoutQuery += "  WITH au MATCH (s:Seller {sellerId:'" + apartmentUnit.getSellerId() + "'}) CREATE (au)-[:" + DAOCommonDataUtil.R_SELLER + "]->(s)";
            }

            if (!apartmentUnit.getProjectId().isEmpty()) {
                layoutQuery += "  WITH au MATCH (pr:ApartmentProject {projectId:'" + apartmentUnit.getProjectId() + "'}) CREATE (au)-[:" + DAOCommonDataUtil.R_PROJECT + "]->(pr)";
            }

            final String queryString = qString + layoutQuery;
            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString);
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
     * Apartment Unit update
     *
     * @param apartmentUnit
     * @throws CustomException
     */
    @Override
    public void update(DOApartmentUnit apartmentUnit) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            String deleteQString = "MATCH (au:ApartmentUnit {pid:'" + apartmentUnit.getPid() + "'})"
                    + " OPTIONAL MATCH (au) -[:" + DAOCommonDataUtil.R_PARKING + "]-(p:ApartmentUnitParking)"
                    + " OPTIONAL MATCH (au) -[r_ul:" + DAOCommonDataUtil.R_UNIT_LAYOUT + "]->(ul:Document)"
                    + " OPTIONAL MATCH (au) -[r_ap:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]->(ap:Document)"
                    + " OPTIONAL MATCH (au) -[r_d:" + DAOCommonDataUtil.R_DOCUMENT + "]->(d:Document)"
                    + " OPTIONAL MATCH (au) -[r_p:" + DAOCommonDataUtil.R_PROJECT + "]->(pj:ApartmentProject)"
                    + " OPTIONAL MATCH (au) -[r_s:" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller)"
                    + " OPTIONAL MATCH (au) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(si:SellInformation)"
                    + " OPTIONAL MATCH (au) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(r:RentInformation)"
                    + " WHERE d.predefined = false "
                    + " DELETE r_ul,r_ap,r_d,r_p,r_s "
                    + " DETACH DELETE p,r,si";

            String qString = "MATCH (au:ApartmentUnit {pid:'" + apartmentUnit.getPid() + "'}),(p:Property {pid:'" + apartmentUnit.getPid() + "'}) "
                    + "SET  au.projectId = '" + apartmentUnit.getProjectId() + "', "
                    + "au.unitNo = '" + apartmentUnit.getUnitNo() + "', "
                    + "au.noOfUnitsOnFloor = " + apartmentUnit.getNoOfUnitsOnFloor() + ", "
                    + "au.towerNoOrName = '" + apartmentUnit.getTowerNoOrName() + "', "
                    + "au.floorNo = " + apartmentUnit.getFloorNo() + ", "
                    + "au.noOfRooms = " + apartmentUnit.getNoOfRooms() + ", "
                    + "au.noOfACs = " + apartmentUnit.getNoOfACs() + ", "
                    + "au.noOfAttachedBathrooms = " + apartmentUnit.getNoOfAttachedBathrooms() + ", "
                    + "au.noOfCommonBathrooms = " + apartmentUnit.getNoOfCommonBathrooms() + ", "
                    + "au.unitAreaSqft = " + apartmentUnit.getUnitAreaSqft() + ", "
                    + "au.noOfBalconies = " + apartmentUnit.getNoOfBalconies() + ", "
                    + "au.furniture = '" + apartmentUnit.getFurniture() + "', "
                    + "au.views =" + gson.toJson(apartmentUnit.getViews()) + ", "
                    + "au.unitDirection = '" + apartmentUnit.getUnitDirection() + "', "
                    + "au.condition = '" + apartmentUnit.getCondition() + "', "
                    + "au.maidRoom = " + apartmentUnit.isMaidRoom() + ", "
                    + "au.maidToiletAndBathroom = " + apartmentUnit.isMaidToiletAndBathroom() + ", "
                    + "au.noOfParkings = " + apartmentUnit.getNoOfParkings() + ", "
                    + "au.inspectionPersonName = '" + apartmentUnit.getInspectionPersonName() + "', "
                    + "au.occupation = '" + apartmentUnit.getOccupation() + "', "
                    + "au.inspectionPersonContact = '" + apartmentUnit.getInspectionPersonContact() + "', "
                    + "p.sellerId = '" + apartmentUnit.getSellerId() + "', "
                    + "p.locationLatitude = " + apartmentUnit.getLocationLatitude() + ", "
                    + "p.locationLongitude = " + apartmentUnit.getLocationLongitude() + ", "
                    + "p.locationCity = '" + apartmentUnit.getLocationCity() + "', "
                    + "p.rentAgentId = '" + apartmentUnit.getRentAgentId() + "', "
                    + "p.sellAgentId = '" + apartmentUnit.getSellAgentId() + "', "
                    + "p.ownership = '" + apartmentUnit.getOwnership() + "', "
                    + "p.owners = '" + apartmentUnit.getOwners() + "', "
                    + "p.note = '" + apartmentUnit.getNote() + "', "
                    + "p.propertyClass = '" + apartmentUnit.getPropertyClass() + "', "
                    + "p.previewImageUrl='" + apartmentUnit.getPreviewImageUrl() + "', "
                    + "p.managementFee = " + apartmentUnit.getManagementFee() + ", "
                    + "p.rentOrSell = '" + apartmentUnit.getRentOrSell() + "', "
                    + "p.exclusive = " + apartmentUnit.isExclusive() + ", "
                    + "p.updatedAt = " + currentTime;

            if ((apartmentUnit.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_SELL) || apartmentUnit.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_BOTH)) && apartmentUnit.getSellInformation() != null) {
                qString += " CREATE (p) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]->(:SellInformation  {"
                        + "paymentStatus:'" + apartmentUnit.getSellInformation().getPaymentStatus() + "',"
                        + "deedStatus:'" + apartmentUnit.getSellInformation().getDeedStatus() + "',"
                        + "price:" + apartmentUnit.getSellInformation().getPrice() + ","
                        + "includeManagementFee: " + apartmentUnit.getSellInformation().isIncludeManagementFee() + ", "
                        + "managementFee:" + apartmentUnit.getSellInformation().getManagementFee() + ","
                        + "negotiable: " + apartmentUnit.getSellInformation().isNegotiable() + ", "
                        + "includingSinkingFund: " + apartmentUnit.getSellInformation().isIncludingSinkingFund() + ", "
                        + "sinkingFund:" + apartmentUnit.getSellInformation().getSinkingFund() + " "
                        + "} )";
            }

            if ((apartmentUnit.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_RENT) || apartmentUnit.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_BOTH)) && apartmentUnit.getRentInformation() != null) {
                qString += " CREATE (p) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]->(:RentInformation  {"
                        + "paymentStatus:'" + apartmentUnit.getRentInformation().getPaymentStatus() + "',"
                        + "onlyForeigners:" + apartmentUnit.getRentInformation().isOnlyForeigners() + ","
                        + "minimumTermMonths:" + apartmentUnit.getRentInformation().getMinimumTermMonths() + ","
                        + "rentInAdvanceMonth:" + apartmentUnit.getRentInformation().getRentInAdvanceMonth() + ","
                        + "securityDeposit:" + apartmentUnit.getRentInformation().getSecurityDeposit() + ","
                        + "rentFee:" + apartmentUnit.getRentInformation().getRentFee() + ","
                        + "includeManagementFee:" + apartmentUnit.getRentInformation().isIncludeManagementFee() + ","
                        + "managementFee:" + apartmentUnit.getRentInformation().getManagementFee() + ","
                        + "negotiable: " + apartmentUnit.getRentInformation().isNegotiable() + ", "
                        + "includingSinkingFund: " + apartmentUnit.getRentInformation().isIncludingSinkingFund() + ", "
                        + "sinkingFund:" + apartmentUnit.getRentInformation().getSinkingFund() + " "
                        + "} )";
            }

            if (!apartmentUnit.getParkings().isEmpty()) {
                for (DOApartmentUnitParking apartmentUnitParking : apartmentUnit.getParkings()) {
                    qString += ",(au) -[:" + DAOCommonDataUtil.R_PARKING + "]->(:ApartmentUnitParking  {covered:'" + apartmentUnitParking.getCovered() + "', identification:'" + apartmentUnitParking.getIdentification() + "'} )";
                }
            }

            if (!apartmentUnit.getDocuments().isEmpty()) {
                for (DODocument document : apartmentUnit.getDocuments()) {
                    qString += " WITH au MATCH (dc:Document {documentId: '" + document.getDocumentId() + "'}) SET dc.referenceId = '" + document.getReferenceId() + "', dc.remark = '" + document.getRemark() + "', dc.name = '" + document.getName() + "',dc.description = '" + document.getDescription() + "',dc.type = '" + document.getType() + "' ,dc.sortIndex = " + document.getSortIndex() + ", dc.updatedAt = " + currentTime + " CREATE (au)-[:" + DAOCommonDataUtil.R_DOCUMENT + "]->(dc)";
                }
            }

            String layoutQuery = "";
            if (!apartmentUnit.getUnitLayouts().isEmpty()) {
                for (DODocument unitLayout : apartmentUnit.getUnitLayouts()) {
                    layoutQuery += " WITH au MATCH (lo:Document {documentId: '" + unitLayout.getDocumentId() + "'}) CREATE (au)-[:" + DAOCommonDataUtil.R_UNIT_LAYOUT + "]->(lo)";
                }
            }

            if (!apartmentUnit.getAttachedPhotos().isEmpty()) {
                for (DODocument attachedPhoto : apartmentUnit.getAttachedPhotos()) {
                    layoutQuery += " WITH au MATCH (ap:Document {documentId: '" + attachedPhoto.getDocumentId() + "'}) SET ap.sortIndex = " + attachedPhoto.getSortIndex() + " CREATE (au)-[:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]->(ap)";
                }
            }

            if (!apartmentUnit.getSellerId().isEmpty()) {
                layoutQuery += "  WITH au MATCH (s:Seller {sellerId:'" + apartmentUnit.getSellerId() + "'}) CREATE (au)-[:" + DAOCommonDataUtil.R_SELLER + "]->(s)";
            }

            if (!apartmentUnit.getProjectId().isEmpty()) {
                layoutQuery += "  WITH au MATCH (pr:ApartmentProject {projectId:'" + apartmentUnit.getProjectId() + "'}) CREATE (au)-[:" + DAOCommonDataUtil.R_PROJECT + "]->(pr)";
            }

            final String queryString = qString + layoutQuery;
            System.out.println(deleteQString);
            try (Session session = dbFactory.getSession()) {

                session.executeWrite(tx -> {
                    tx.run(deleteQString);
                    return null;
                });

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
     * Apartment Unit details get
     *
     * @param pid
     * @return Apartment Unit details
     * @throws CustomException
     */
    @Override
    public DOApartmentUnit get(String pid) throws CustomException {
        try {
            String queryString = "MATCH (au:ApartmentUnit )-[HAS_PROPERTY]-> (p:Property)  OPTIONAL MATCH (au)-[" + DAOCommonDataUtil.R_PROJECT + "]->(pr:ApartmentProject) OPTIONAL MATCH (au)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) OPTIONAL MATCH (sa:Agent {agentId: p.sellAgentId}) OPTIONAL MATCH (ra:Agent {agentId: p.rentAgentId}) WITH  au,p,s,pr,sa,ra WHERE au.pid = '" + pid + "' RETURN au,p,s,pr,sa,ra";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOApartmentUnit apartmentUnit = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Record record = result.next();

                        // Extract property and apartment unit nodes
                        Value propertyValue = record.get("p");
                        Value apartmentUnitValue = record.get("au");
                        Value apartmentProjectValue = record.get("pr");
                        Value sellerValue = record.get("s");
                        Value sellAgentValue = record.get("sa");
                        Value rentAgentValue = record.get("ra");
                        apartmentUnit = DAODataFillUtil.getApartmentUnit(apartmentUnitValue, propertyValue);
                        if (!apartmentProjectValue.isNull()) {
                            apartmentUnit.setProjectName(apartmentProjectValue.get("name").asString());
                        }
                        if (!sellerValue.isNull()) {
                            apartmentUnit.setSellerName(sellerValue.get("fullName").asString());
                        }

                        if (!sellAgentValue.isNull()) {
                            apartmentUnit.setSellAgentName(sellAgentValue.get("fullName").asString());
                            apartmentUnit.setSellAgentMobile(sellAgentValue.get("mobileNumber").asString());
                        }

                        if (!rentAgentValue.isNull()) {
                            apartmentUnit.setRentAgentName(rentAgentValue.get("fullName").asString());
                            apartmentUnit.setRentAgetMobile(rentAgentValue.get("mobileNumber").asString());
                        }
                        break;
                    }
                    if (apartmentUnit != null) {
                        String parkingQueryString = "MATCH (au:ApartmentUnit {pid:'" + apartmentUnit.getPid() + "'}) -[:" + DAOCommonDataUtil.R_PARKING + "]-(p:ApartmentUnitParking) RETURN p";
                        result = (Result) tx.run(parkingQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            apartmentUnit.getParkings().add(DAODataFillUtil.getApartmentUnitParking(vData));
                        }

                        String documentQueryString = "MATCH (au:ApartmentUnit {pid:'" + apartmentUnit.getPid() + "'}) -[:" + DAOCommonDataUtil.R_DOCUMENT + "]-(d:Document) RETURN d";
                        result = (Result) tx.run(documentQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            apartmentUnit.getDocuments().add(DAODataFillUtil.getDocument(vData));
                        }

                        String layoutQueryString = "MATCH (au:ApartmentUnit {pid:'" + apartmentUnit.getPid() + "'}) -[:" + DAOCommonDataUtil.R_UNIT_LAYOUT + "]-(d:Document) RETURN d order by d.sortIndex ";
                        result = (Result) tx.run(layoutQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            apartmentUnit.getUnitLayouts().add(DAODataFillUtil.getDocument(vData));
                        }

                        String attachPhotosQueryString = "MATCH (au:ApartmentUnit {pid:'" + apartmentUnit.getPid() + "'}) -[:" + DAOCommonDataUtil.R_ATTACHED_PHOTO + "]-(d:Document) RETURN d order by d.sortIndex";
                        result = (Result) tx.run(attachPhotosQueryString);
                        while (result.hasNext()) {
                            Value vData = result.next().fields().get(0).value();
                            apartmentUnit.getAttachedPhotos().add(DAODataFillUtil.getDocument(vData));
                        }

                        if (apartmentUnit.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_RENT) || apartmentUnit.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_BOTH)) {
                            String rentQueryString = "MATCH (p:Property {pid:'" + apartmentUnit.getPid() + "'}) -[:" + DAOCommonDataUtil.R_RENT_INFORMATION + "]-(r:RentInformation) RETURN r";
                            result = (Result) tx.run(rentQueryString);
                            while (result.hasNext()) {
                                Value vData = result.next().fields().get(0).value();
                                apartmentUnit.setRentInformation(DAODataFillUtil.getRentInformation(vData));
                            }
                        }

                        if (apartmentUnit.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_SELL) || apartmentUnit.getRentOrSell().equals(DataUtil.TRANSACTION_TYPE_BOTH)) {
                            String sellQueryString = "MATCH (p:Property {pid:'" + apartmentUnit.getPid() + "'}) -[:" + DAOCommonDataUtil.R_SELL_INFORMATION + "]-(s:SellInformation) RETURN s";
                            result = (Result) tx.run(sellQueryString);
                            while (result.hasNext()) {
                                Value vData = result.next().fields().get(0).value();
                                apartmentUnit.setSellInformation(DAODataFillUtil.getSellInformation(vData));
                            }
                        }

                    }
                    return apartmentUnit;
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
     * Apartment Unit delete
     *
     * @param pid
     * @return deleted or not
     * @throws CustomException
     */
    @Override
    public boolean delete(String pid) throws CustomException {
        boolean isDeleted = false;
        try {
            String queryString = "MATCH (au:ApartmentUnit {pid:'" + pid + "'}) SET au.deleted = true RETURN au";
            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString);
                    return null;
                });
            }
            isDeleted = true;

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
        return isDeleted;
    }

    /**
     * Apartment Unit is exists by pid
     *
     *
     * @param pid
     * @return isExist or not
     * @throws CustomException
     */
    @Override
    public boolean isExistsById(String pid) throws CustomException {
        try {
            String queryString = "MATCH (p:Property ) WHERE p.deleted = false and  p.pid = '" + pid + "' RETURN p";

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
     * ApartmentUnit list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return ApartmentUnit list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOApartmentUnit> list(int skip, int limit, List<DOPropertyFilter> filterData,
            ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        try {

            String label = "ApartmentUnit ";
            String queryString = "MATCH (au:" + label + ")-[HAS_PROPERTY]-> (p:Property) OPTIONAL MATCH (au)-[" + DAOCommonDataUtil.R_PROJECT + "]->(pr:ApartmentProject) OPTIONAL MATCH (au)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller)  OPTIONAL MATCH (sa:Agent {agentId: p.sellAgentId}) OPTIONAL MATCH (ra:Agent {agentId: p.rentAgentId}) WITH au,p,pr,s,ra,sa,pr.name AS projectName,s.fullName as sellerName,ra.fullName as rentAgentName,sa.fullName as sellAgentName  WHERE p.deleted = false ";

            String[] values = {"au", "p", "pr", "s", "sa", "ra"};
            String[] optional = {"projectName", "sellerName", "rentAgentName", "sellAgentName"};
            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause(values, optional, (ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }
            queryString = queryString + " RETURN au,p,s,pr,sa,ra ";

            String odrStr = "";
            if (orderFields != null && !orderFields.isEmpty()) {
                odrStr += FilterUtil.generateOrderClause(orderFields, values, optional);
                odrStr = " ORDER BY " + odrStr;
            } else {
                queryString = queryString + "ORDER BY au.pid";
                if (isDescending) {
                    queryString += " DESC";
                }
            }
            queryString = queryString + odrStr + " SKIP " + skip + " LIMIT " + limit;

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOApartmentUnit> list = new ArrayList<>();

                final String sql = queryString;
                return session.executeRead(tx -> {
                    DOApartmentUnit apartmentUnit = null;

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Record record = result.next();

                        // Extract property and apartment unit nodes
                        Value propertyValue = record.get("p");
                        Value apartmentUnitValue = record.get("au");
                        Value apartmentProjectValue = record.get("pr");
                        Value sellerValue = record.get("s");
                        Value sellAgentValue = record.get("sa");
                        Value rentAgentValue = record.get("ra");
                        apartmentUnit = DAODataFillUtil.getApartmentUnit(apartmentUnitValue, propertyValue);
                        if (!apartmentProjectValue.isNull()) {
                            apartmentUnit.setProjectName(apartmentProjectValue.get("name").asString());
                        }
                        if (!sellerValue.isNull()) {
                            apartmentUnit.setSellerName(sellerValue.get("fullName").asString());
                        }

                        if (!sellAgentValue.isNull()) {
                            apartmentUnit.setSellAgentName(sellAgentValue.get("fullName").asString());
                            apartmentUnit.setSellAgentMobile(sellAgentValue.get("mobileNumber").asString());
                        }

                        if (!rentAgentValue.isNull()) {
                            apartmentUnit.setRentAgentName(rentAgentValue.get("fullName").asString());
                            apartmentUnit.setRentAgetMobile(rentAgentValue.get("mobileNumber").asString());
                        }
                        list.add(apartmentUnit);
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
     * Apartment Unit count
     *
     * @param filterData
     * @return Apartment Unit count
     * @throws CustomException
     */
    @Override
    public int count(List<DOPropertyFilter> filterData) throws CustomException {

        try {

            String whereClause = "";
            String label = "ApartmentUnit ";
            String queryString = "MATCH (au:" + label + ")-[HAS_PROPERTY]-> (p:Property) OPTIONAL MATCH (au)-[" + DAOCommonDataUtil.R_PROJECT + "]->(pr:ApartmentProject) OPTIONAL MATCH (au)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) WITH au,p,pr,s,pr.name AS projectName,s.fullName as sellerName WHERE p.deleted = false ";

            String[] values = {"au", "p", "pr", "s"};
            String[] optional = {"projectName", "sellerName"};
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause(values, optional, (ArrayList<DOPropertyFilter>) filterData);
            }

            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }

            queryString = queryString + " RETURN count(au) as count ";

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
