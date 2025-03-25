package com.mrg.propertyweb.dataaccess;

import com.mrg.propertyweb.dataobject.DOExternalDoctor;
import com.mrg.propertyweb.exceptions.CustomException;

import java.util.ArrayList;


/**
 * @author yohan
 */
public interface IDAOExternal {
    ArrayList<DOExternalDoctor> getDoctors(String speciality, String location, String name) throws CustomException;
}
