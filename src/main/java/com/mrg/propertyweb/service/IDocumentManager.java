/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.service;

import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DODocument;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IDocumentManager {

    /**
     * Create Document
     *
     * @param document
     * @param uploadedFileName
     * @param contentType
     * @return document details
     * @throws CustomException
     */
    public DODocument create(DODocument document, String uploadedFileName, String contentType) throws CustomException;

    /**
     * Update Document
     *
     * @param document
     * @return document details
     * @throws CustomException
     */
    public DODocument update(DODocument document) throws CustomException;

    /**
     * Accept Document
     *
     * @param documentId
     * @return document details
     * @throws CustomException
     */
    public DODocument accept(String documentId) throws CustomException;

    /**
     * Reject Document
     *
     * @param documentId
     * @param remark
     * @return document details
     * @throws CustomException
     */
    public DODocument reject(String documentId, String remark) throws CustomException;

    /**
     * get Document details
     *
     * @param documentId
     * @return document details
     * @throws CustomException
     */
    public DODocument get(String documentId) throws CustomException;

    /**
     * delete document
     *
     * @param documentId
     * @throws CustomException
     */
    public void delete(String documentId) throws CustomException;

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
    public ArrayList<DODocument> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    /**
     *
     * get document count
     *
     * @param filterData
     * @return document count
     * @throws CustomException
     */
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException;

    /**
     *
     * @param documentId
     * @param uploadedFileName
     * @param contentType
     * @param mediaType
     * @return
     * @throws CustomException
     */
    public DODocument upload(String documentId, String uploadedFileName, String contentType, String mediaType) throws CustomException;

    /**
     *
     * @param documentId
     * @param status
     * @throws CustomException
     */
    public void setStatus(String documentId, String status) throws CustomException;

    /**
     * clear document
     *
     * @param documentId
     * @throws CustomException
     */
    public void clear(String documentId) throws CustomException;
}
