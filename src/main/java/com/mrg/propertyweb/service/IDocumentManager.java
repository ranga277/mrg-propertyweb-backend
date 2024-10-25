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
     * @return document details
     * @throws CustomException
     */
    public DODocument create(DODocument document) throws CustomException;

    /**
     * Check Document
     *
     * @param documentId check
     * @return document details
     * @throws CustomException
     */
    public DODocument check(String documentId) throws CustomException;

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

}
