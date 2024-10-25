/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.base;

import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.mrg.propertyweb.dataaccess.Neo4jDbDAOFactory;
import com.mrg.propertyweb.util.InputValidatorUtil;
import com.mrg.propertyweb.dataaccess.IDAOFactory;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.service.IDocumentManager;
import com.mrg.propertyweb.dataaccess.IDAODocument;
import com.mrg.propertyweb.dataobject.DODocument;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public class DocumentManager implements IDocumentManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    IDbFactory dbFactory;
    IDAOFactory daoFactory;
    IDAODocument daoDocument;

    /**
     * Constructor
     *
     * @param db
     * @since 1.0
     */
    public DocumentManager(IDbFactory db) {
        this.dbFactory = db;
        daoFactory = new Neo4jDbDAOFactory(db);
    }

    /**
     * Create Document
     *
     * @param document
     * @return document details
     * @throws CustomException
     */
    @Override
    public DODocument create(DODocument document) throws CustomException {
        daoDocument = daoFactory.getDocumentDAO();
        try {
            //dbs.startTrananaction();
            if (document == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String referenceId = InputValidatorUtil.validateStringProperty("Reference Id", document.getReferenceId());
            document.setReferenceId(referenceId);

            String name = InputValidatorUtil.validateStringProperty("Name", document.getName());
            document.setName(name);

            String description = InputValidatorUtil.fillDefaultPropertyValues(document.getDescription());
            document.setDescription(description);

            String documentId = daoDocument.create(document);

            DODocument documentData = daoDocument.get(documentId);

            return documentData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * Check Document
     *
     * @param documentId check
     * @return document details
     * @throws CustomException
     */
    @Override
    public DODocument check(String documentId) throws CustomException {

        daoDocument = daoFactory.getDocumentDAO();
        try {

            documentId = InputValidatorUtil.validateStringProperty("Document Id", documentId);

            if (!daoDocument.isExistsById(documentId)) {
                throw new DoesNotExistException("Document does not exist. Document Id : " + documentId);
            }

            DODocument documentResult = daoDocument.get(documentId);

            if (documentResult.isChecked()) {
                throw new AlreadyExistException("Document already checked. Document Id : " + documentId);
            }

            daoDocument.check(documentId);
            DODocument documentData = daoDocument.get(documentId);

            return documentData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get Document details
     *
     * @param documentId
     * @return document details
     * @throws CustomException
     */
    @Override
    public DODocument get(String documentId) throws CustomException {

        daoDocument = daoFactory.getDocumentDAO();
        try {

            documentId = InputValidatorUtil.validateStringProperty("Document Id", documentId);

            if (!daoDocument.isExistsById(documentId)) {
                throw new DoesNotExistException("Document Id does not exist. Document Id : " + documentId);
            }
            return daoDocument.get(documentId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * delete document
     *
     * @param documentId
     * @throws CustomException
     */
    @Override
    public void delete(String documentId) throws CustomException {

        daoDocument = daoFactory.getDocumentDAO();
        try {

            documentId = InputValidatorUtil.validateStringProperty("Document Id", documentId);

            if (!daoDocument.isExistsById(documentId)) {
                throw new DoesNotExistException("Document Id does not exist. Document Id : " + documentId);
            }
            daoDocument.delete(documentId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get document list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return document list
     * @throws CustomException
     */
    @Override
    public ArrayList<DODocument> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        daoDocument = daoFactory.getDocumentDAO();
        try {

            if (skip <= 0) {
                skip = 0;
            }
            if (limit <= 0) {
                limit = 20;
            }

            return daoDocument.list(skip, limit, filterData, orderFields, isDescending);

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
     * get document count
     *
     * @param filterData
     * @return document count
     * @throws CustomException
     */
    @Override
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException {

        daoDocument = daoFactory.getDocumentDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {

            countResult.setCount(daoDocument.count(filterData));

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
