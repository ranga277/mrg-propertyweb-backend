/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DODocument;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IDAODocument {

    public String create(DODocument document) throws CustomException;

    public void update(DODocument document) throws CustomException;

    public void accept(String documentId) throws CustomException;

    public void reject(String documentId, String remark) throws CustomException;

    public DODocument get(String documentId) throws CustomException;

    public DODocument getByReferenceId(String referenceId) throws CustomException;

    public void delete(String documentId) throws CustomException;

    public boolean isExistsById(String documentId) throws CustomException;

    public boolean isExistsByReferenceId(String referenceId) throws CustomException;

    public ArrayList<DODocument> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    public int count(List<DOPropertyFilter> filterData) throws CustomException;

    public void receive(String documentId, String mediaType) throws CustomException;

    public void setSortIndex(String documentId, int sortIndex) throws CustomException;

    public void setDocumentStatus(String documentId, String status) throws CustomException;

    public void clear(String documentId) throws CustomException;

}
