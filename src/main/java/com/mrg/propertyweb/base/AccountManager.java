/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.base;

import com.google.gson.JsonArray;
import com.mrg.propertyweb.exceptions.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.mrg.propertyweb.dataaccess.Neo4jDbDAOFactory;
import com.mrg.propertyweb.util.InputValidatorUtil;
import com.mrg.propertyweb.dataaccess.IDAOFactory;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.service.IAccountManager;
import com.mrg.propertyweb.dataaccess.IDAOAccount;
import com.mrg.propertyweb.dataaccess.IDAOAgent;
import com.mrg.propertyweb.dataaccess.IDAOBuyer;
import com.mrg.propertyweb.dataaccess.IDAOSeller;
import com.mrg.propertyweb.dataaccess.IDAOStaff;
import com.mrg.propertyweb.dataobject.DOAccount;
import com.mrg.propertyweb.dataobject.DOAccountLoginRequest;
import com.mrg.propertyweb.dataobject.DOAccountLoginResult;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.util.DataUtil;
import com.mrg.propertyweb.util.HashUtil;
import com.mrg.propertyweb.util.JwtTokenUtil;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public class AccountManager implements IAccountManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    IDAOFactory daoFactory;
    IDAOAccount daoAccount;

    /**
     * Constructor
     *
     * @param db
     * @since 1.0
     */
    public AccountManager(IDbFactory db) {
        daoFactory = new Neo4jDbDAOFactory(db);
    }

    /**
     * Create Account
     *
     * @param account
     * @return account details
     * @throws CustomException
     */
    @Override
    public DOAccount create(DOAccount account) throws CustomException {

        daoAccount = daoFactory.getAccountDAO();
        IDAOSeller daoSeller = daoFactory.getSellerDAO();
        IDAOBuyer daoBuyer = daoFactory.getBuyerDAO();
        IDAOAgent daoAgent = daoFactory.getAgentDAO();
        IDAOStaff daoStaff = daoFactory.getStaffDAO();
        try {

            if (account == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String accountId = InputValidatorUtil.validateStringProperty("Account Id", account.getId());
            account.setId(accountId);

            if (daoAccount.isExistsById(account.getId())) {
                throw new AlreadyExistException("Account id already exist. Account Id : " + account.getId());
            }

            String username = InputValidatorUtil.validateStringProperty("Username", account.getUsername());
            account.setUsername(username);

            String type = InputValidatorUtil.validateStringProperty("Type", account.getType().toUpperCase());
            account.setType(type);

            switch (type) {
                case DataUtil.ACCOUNT_TYPE_AGENT:
                    if (!daoAgent.isExistsById(accountId)) {
                        throw new DoesNotExistException("Agent does not exist. Agent Id : " + accountId);
                    }
                    break;
                case DataUtil.ACCOUNT_TYPE_STAFF:
                    if (!daoStaff.isExistsById(accountId)) {
                        throw new DoesNotExistException("Staff does not exist. Staff Id : " + accountId);
                    }
                    break;
                case DataUtil.ACCOUNT_TYPE_SELLER:
                    if (!daoSeller.isExistsById(accountId)) {
                        throw new DoesNotExistException("Seller does not exist. Seller Id : " + accountId);
                    }
                    break;
                case DataUtil.ACCOUNT_TYPE_BUYER:
                    if (!daoBuyer.isExistsById(accountId)) {
                        throw new DoesNotExistException("Buyer does not exist. Buyer Id : " + accountId);
                    }
                    break;
                default:
                    throw new InvalidInputException("Invalid account type . type : " + type);

            }

            JsonArray roles = account.getRoles();
            if (roles == null || roles.size() == 0) {
                throw new InvalidInputException("Invalid role.");
            }

            /*
            for (int i = 0; i < roles.size(); i++) {
                String role = roles.get(i).getAsString();
                if (!role.equals(DataUtil.USER_ROLE_SUPER_ADMIN) && !role.equals(DataUtil.USER_ROLE_ADMIN) && !role.equals(DataUtil.USER_ROLE_FRANCHISEE) && !role.equals(DataUtil.USER_ROLE_STAFF) && !role.equals(DataUtil.USER_ROLE_BUYER) && !role.equals(DataUtil.USER_ROLE_SELLER)) {
                    throw new InvalidInputException("Invalid role.");
                }
            }*/
            account.setRoles(roles);

            if (daoAccount.isAccountExistsByUsername(username)) {
                throw new AlreadyExistException("Username already exist. Username : " + username);
            }

            String password = InputValidatorUtil.validateStringProperty("Password", account.getPassword());
            account.setPassword(HashUtil.getSecurePassword(password));

            daoAccount.create(account);

            DOAccount accountData = daoAccount.get(accountId);

            return accountData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * Update Roles
     *
     * @param account
     * @return account details
     * @throws CustomException
     */
    @Override
    public DOAccount updateRoles(DOAccount account) throws CustomException {

        daoAccount = daoFactory.getAccountDAO();
        try {

            if (account == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String accountId = InputValidatorUtil.validateStringProperty("Account Id", account.getId());
            account.setId(accountId);

            if (!daoAccount.isExistsById(account.getId())) {
                throw new DoesNotExistException("Account does not exist. Account Id : " + account.getId());
            }

            JsonArray roles = account.getRoles();
            if (roles == null || roles.size() == 0) {
                throw new InvalidInputException("Invalid role.");
            }
            /*
            for (int i = 0; i < roles.size(); i++) {
                String role = roles.get(i).getAsString();
                if (!role.equals(DataUtil.USER_ROLE_FRANCHISEE) && !role.equals(DataUtil.USER_ROLE_STAFF) && !role.equals(DataUtil.USER_ROLE_BUYER) && !role.equals(DataUtil.USER_ROLE_SELLER)) {
                    throw new InvalidInputException("Invalid role.");
                }
            }*/
            account.setRoles(roles);

            daoAccount.updateRoles(account);

            return daoAccount.get(accountId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * change Password
     *
     * @param account
     * @return account details
     * @throws CustomException
     */
    @Override
    public DOAccount changePassword(DOAccount account) throws CustomException {

        daoAccount = daoFactory.getAccountDAO();
        try {

            if (account == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String accountId = InputValidatorUtil.validateStringProperty("Account Id", account.getId());
            account.setId(accountId);

            if (!daoAccount.isExistsById(account.getId())) {
                throw new DoesNotExistException("Account does not exist. Account Id : " + account.getId());
            }

            DOAccount accountResult = daoAccount.get(account.getId());

            String username = InputValidatorUtil.validateStringProperty("Username", account.getUsername());
            account.setUsername(username);

            if (!accountResult.getUsername().equals(username)) {
                if (daoAccount.isAccountExistsByUsername(username)) {
                    throw new AlreadyExistException("Username already exist. Username : " + username);
                }
            }

            String password = InputValidatorUtil.validateStringProperty("Password", account.getPassword());
            account.setPassword(HashUtil.getSecurePassword(password));

            daoAccount.changePassword(account);

            return daoAccount.get(accountId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get Account details
     *
     * @param accountId
     * @return account details
     * @throws CustomException
     */
    @Override
    public DOAccount get(String accountId) throws CustomException {

        daoAccount = daoFactory.getAccountDAO();
        try {

            accountId = InputValidatorUtil.validateStringProperty("Account Id", accountId);

            if (!daoAccount.isExistsById(accountId)) {
                throw new DoesNotExistException("Account Id does not exist. Account Id : " + accountId);
            }
            return daoAccount.get(accountId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * activate Account
     *
     * @param accountId
     * @return account details
     * @throws CustomException
     */
    @Override
    public DOAccount activate(String accountId) throws CustomException {

        daoAccount = daoFactory.getAccountDAO();
        try {

            accountId = InputValidatorUtil.validateStringProperty("Account Id", accountId);

            DOAccount accountResult = daoAccount.get(accountId);

            if (accountResult == null) {
                throw new DoesNotExistException("Account does not exist. Account Id : " + accountId);
            }
            if (accountResult.getStatus().equals(DataUtil.STATUS_ACTIVE)) {
                throw new AlreadyExistException("Account is already active. Account Id : " + accountId);
            }
            if (accountResult.getStatus().equals(DataUtil.STATUS_DELETED)) {
                throw new DoesNotExistException("Account is already deleted. Account Id : " + accountId);
            }

            daoAccount.activate(accountId);

            return daoAccount.get(accountId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * deactivate Account
     *
     * @param accountId
     * @return account details
     * @throws CustomException
     */
    @Override
    public DOAccount deactivate(String accountId) throws CustomException {

        daoAccount = daoFactory.getAccountDAO();
        try {

            accountId = InputValidatorUtil.validateStringProperty("Account Id", accountId);

            DOAccount accountResult = daoAccount.get(accountId);

            if (accountResult == null) {
                throw new DoesNotExistException("Account does not exist. Account Id : " + accountId);
            }
            if (accountResult.getStatus().equals(DataUtil.STATUS_INACTIVE)) {
                throw new AlreadyExistException("Account is already inactive. Account Id : " + accountId);
            }
            if (accountResult.getStatus().equals(DataUtil.STATUS_DELETED)) {
                throw new DoesNotExistException("Account is already deleted. Account Id : " + accountId);
            }

            daoAccount.deactivate(accountId);

            return daoAccount.get(accountId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * delete account
     *
     * @param accountId
     * @throws CustomException
     */
    @Override
    public void delete(String accountId) throws CustomException {

        daoAccount = daoFactory.getAccountDAO();
        try {

            accountId = InputValidatorUtil.validateStringProperty("Account Id", accountId);

            if (!daoAccount.isExistsById(accountId)) {
                throw new DoesNotExistException("Account Id does not exist. Account Id : " + accountId);
            }
            daoAccount.delete(accountId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get account list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return account list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOAccount> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        daoAccount = daoFactory.getAccountDAO();
        try {

            if (skip <= 0) {
                skip = 0;
            }
            if (limit <= 0) {
                limit = 20;
            }

            return daoAccount.list(skip, limit, filterData, orderFields, isDescending);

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
     * get account count
     *
     * @param filterData
     * @return account count
     * @throws CustomException
     */
    @Override
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException {

        daoAccount = daoFactory.getAccountDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {

            countResult.setCount(daoAccount.count(filterData));

            return countResult;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    @Override
    public DOAccountLoginResult login(DOAccountLoginRequest loginRequest) throws CustomException {

        daoAccount = daoFactory.getAccountDAO();
        JwtTokenUtil jwtTokenUtil = new JwtTokenUtil();
        try {
            if (loginRequest == null) {
                throw new InvalidInputException("Invalid input data");
            }
            String username = InputValidatorUtil.validateStringProperty("Username", loginRequest.getUsername());
            loginRequest.setUsername(username);

            String password = InputValidatorUtil.validateStringProperty("password", loginRequest.getPassword());
            loginRequest.setPassword(password);

            String hashedPassword = daoAccount.getPasswordByUserName(username);

            if (hashedPassword == null) {
                throw new DoesNotExistException("Username does not exist.");
            }

            if (!HashUtil.verifyPassword(hashedPassword, password)) {
                throw new AuthenticationFailedException("Invalid password");
            }

            DOAccount accountExist = daoAccount.getAccountByUserName(username);

            DOAccountLoginResult loginResult = new DOAccountLoginResult();
            loginResult.setAccount(accountExist);
            loginResult.setAccessToken(jwtTokenUtil.getAccessToken(accountExist.getId(), accountExist.getRoles()));
            loginResult.setRefreshToken(jwtTokenUtil.getRefreshToken(accountExist.getId(), accountExist.getRoles()));

            return loginResult;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    @Override
    public DOAccountLoginResult refreshToken(String refreshToken) throws CustomException {

        daoAccount = daoFactory.getAccountDAO();
        JwtTokenUtil jwtTokenUtil = new JwtTokenUtil();
        DOAccountLoginResult loginResult = new DOAccountLoginResult();
        try {

            refreshToken = InputValidatorUtil.validateStringProperty("Refresh Token", refreshToken);

            jwtTokenUtil.refreshToken(refreshToken).andThen(res -> {
                if (res.succeeded()) {
                    loginResult.setAccessToken(res.result());
                } else {
                    throw new RuntimeException("Operation failed", res.cause());
                }

            });

            if (loginResult.getAccessToken() == null) {
                System.out.println("login failed");
                throw new AuthenticationFailedException("Token refresh failed");
            }
            return loginResult;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    @Override
    public void logout(String accountId) throws CustomException {

    }
}
