/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.google.gson.Gson;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.DatabaseException;
import com.mrg.propertyweb.dataaccess.util.DAODataFillUtil;
import com.mrg.propertyweb.dataobject.DOAccount;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.filters.FilterUtil;
import com.mrg.propertyweb.util.DataUtil;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.neo4j.driver.Value;

/**
 *
 * @author Suranga
 */
public class DAOAccount implements IDAOAccount {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    Gson gson = new Gson();
    IDbFactory dbFactory;

    DAOAccount(IDbFactory db) {
        dbFactory = db;
    }

    /**
     * Account create
     *
     * @param account
     * @throws CustomException
     */
    @Override
    public void create(DOAccount account) throws CustomException {

        try {
            long currentTime = Instant.now().getEpochSecond();

            String queryString = "CREATE (a:Account {accountId:'" + account.getId() + "', type:'" + account.getType() + "', roles:'" + gson.toJson(account.getRoles()) + "', username:'" + account.getUsername() + "', password:'" + account.getPassword() + "', status:'" + DataUtil.STATUS_ACTIVE + "', createdAt : " + currentTime + ", updatedAt : 0} ) RETURN a";

            try (Session session = dbFactory.getSession()) {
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
     * Account update
     *
     * @param account
     * @throws CustomException
     */
    @Override
    public void updateRoles(DOAccount account) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            String queryString = "MATCH (a:Account {accountId:'" + account.getId() + "'}) SET  a.roles = '" + gson.toJson(account.getRoles()) + "', a.updatedAt = " + currentTime + " RETURN a";

            try (Session session = dbFactory.getSession()) {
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
     * change Password
     *
     * @param account
     * @throws CustomException
     */
    @Override
    public void changePassword(DOAccount account) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            String queryString = "MATCH (a:Account {accountId:'" + account.getId() + "'}) SET  a.username = '" + account.getUsername() + "', a.password = '" + account.getPassword() + "', a.updatedAt = " + currentTime + " RETURN a";

            try (Session session = dbFactory.getSession()) {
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
     * Account details get
     *
     * @param accountId
     * @return Account details
     * @throws CustomException
     */
    @Override
    public DOAccount get(String accountId) throws CustomException {
        try {

            String queryString = "MATCH (a:Account) WHERE a.accountId = '" + accountId + "' RETURN a";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOAccount account = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        account = DAODataFillUtil.getAccount(vData);
                        break;
                    }
                    return account;
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public void activate(String accountId) throws CustomException {
        try {
            String queryString = "MATCH (a:Account {accountId:'" + accountId + "'}) SET a.status = '" + DataUtil.STATUS_ACTIVE + "' RETURN a";
            try (Session session = dbFactory.getSession()) {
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

    @Override
    public void deactivate(String accountId) throws CustomException {
        try {
            String queryString = "MATCH (a:Account {accountId:'" + accountId + "'}) SET a.status = '" + DataUtil.STATUS_INACTIVE + "' RETURN a";
            try (Session session = dbFactory.getSession()) {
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
     * Account delete
     *
     * @param accountId
     * @throws CustomException
     */
    @Override
    public void delete(String accountId) throws CustomException {
        try {
            String queryString = "MATCH (a:Account {accountId:'" + accountId + "'}) SET a.status = '" + DataUtil.STATUS_DELETED + "' RETURN a";
            try (Session session = dbFactory.getSession()) {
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
     * Account is exists by accountId
     *
     * @param accountId
     * @return isExist or not
     * @throws CustomException
     */
    @Override
    public boolean isExistsById(String accountId) throws CustomException {

        try {
            String queryString = "MATCH (a:Account) WHERE a.accountId = '" + accountId + "' RETURN a";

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
     * Account is exists by username
     *
     * @param username
     * @return isExist or not
     * @throws CustomException
     */
    @Override
    public boolean isAccountExistsByUsername(String username) throws CustomException {

        try {

            String queryString = "MATCH (a:Account {username: '" + username + "'} ) WHERE a:Account OR a:AccountDeleted RETURN a";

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
     * Account list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @param deleted
     * @return Account list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOAccount> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending, boolean deleted) throws CustomException {

        try {

            String label = deleted ? "AccountDeleted" : "Account";
            String queryString = "MATCH (a:" + label + ") ";

            String whereClause = "";
            if (filterData != null && filterData.size() > 0) {
                whereClause = FilterUtil.generateWhereClause("a", (ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " WHERE " + whereClause;
            }
            queryString = queryString + " RETURN a ";

            if (orderFields != null && orderFields.size() > 0) {
                String orderStr = String.join(",a.", orderFields);
                queryString = queryString + "ORDER BY a." + orderStr;
                if (isDescending) {
                    queryString += " DESC";
                }
            } else {
                queryString = queryString + "ORDER BY a.accountId";
                if (isDescending) {
                    queryString += " DESC";
                }
            }
            queryString = queryString + " SKIP " + skip + " LIMIT " + limit;

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOAccount> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        list.add(DAODataFillUtil.getAccount(vData));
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
     * Account count
     *
     * @param filterData
     * @param deleted
     * @return Account count
     * @throws CustomException
     */
    @Override
    public int count(List<DOPropertyFilter> filterData, boolean deleted) throws CustomException {

        try {

            String whereClause = "";
            String label = deleted ? "AccountDeleted" : "Account";
            String queryString = "MATCH (a:" + label + ") ";
            if (filterData != null && filterData.size() > 0) {
                whereClause = FilterUtil.generateWhereClause("a", (ArrayList<DOPropertyFilter>) filterData);
            }

            if (!whereClause.isEmpty()) {
                queryString = queryString + " WHERE " + whereClause;
            }

            queryString = queryString + " RETURN count(a) as count ";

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

    @Override
    public String getPasswordByUserName(String username) throws CustomException {
        try {

            String queryString = "MATCH (a:Account) WHERE a.username = '" + username + "' RETURN a";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    String password = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        password = vData.get("password").asString();
                        break;
                    }
                    return password;
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public DOAccount getAccountByUserName(String username) throws CustomException {

        try {

            String queryString = "MATCH (a:Account) WHERE a.username = '" + username + "' RETURN a";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOAccount account = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        account = DAODataFillUtil.getAccount(vData);
                        break;
                    }
                    return account;
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }

    }

    @Override
    public DOAccount getDeletedAccount(String accountId) throws CustomException {
        try {

            String queryString = "MATCH (a:AccountDeleted) WHERE a.accountId = '" + accountId + "' RETURN a";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOAccount account = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        account = DAODataFillUtil.getAccount(vData);
                        break;
                    }
                    return account;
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
