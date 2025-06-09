package com.mrg.propertyweb.filters;

import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.InvalidInputException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * p(p1), p(p1) -> clause(p1) and clause(p2) p(p1), p(p2)gp(p1)go(OR) ->
 * (clause(p1) or clause(p2)) p(p1), p(p2)gp(p1)go(OR), p(p3) -> (clause(p1) or
 * clause(p2)) and clause(p3) p(p1)g(g1), p(p2)gp(p3)g(g1)go(OR), p(p3) ->
 * (clause(p1) or clause(p2)) and clause(p3) #gp(p3) ignored
 *
 * @author nandana
 */
public class FilterUtil {

    private static String generatePropertyClause(String ref, DOPropertyFilter pFilter) throws CustomException {
        try {
            String pClause = ref + "." + pFilter.getProperty();
            switch (pFilter.getOperator()) {
                case EQUAL:
                    pClause += " = " + pFilter.getValue() + " ";
                    break;
                case NOT_EQUAL:
                    pClause += " <> " + pFilter.getValue() + " ";
                    break;
                case STRING_EQUAL:
                    if (!(pFilter.getValue() == null || pFilter.getValue().toString().isEmpty())) {
                        pClause += " = '" + pFilter.getValue() + "' ";
                    } else {
                        pClause = null;
                    }
                    break;
                case STRING_NOT_EQUAL:
                    if (!(pFilter.getValue() == null || pFilter.getValue().toString().isEmpty())) {
                        pClause += " <> '" + pFilter.getValue() + "' ";
                    } else {
                        pClause = null;
                    }
                    break;
                case LESS_THAN:
                    pClause += " < " + pFilter.getValue() + " ";
                    break;
                case GREATER_THAN:
                    pClause += " > " + pFilter.getValue() + " ";
                    break;
                case LESS_THAN_EQUAL:
                    pClause += " <= " + pFilter.getValue() + " ";
                    break;
                case GREATER_THAN_EQUAL:
                    pClause += " >= " + pFilter.getValue() + " ";
                    break;
                case CONTAINS:
                    if (!(pFilter.getValue() == null || pFilter.getValue().toString().isEmpty())) {
                        pClause = " lower(" + pClause + ") CONTAINS ('" + pFilter.getValue().toString().toLowerCase() + "') ";
                    } else {
                        pClause = null;
                    }
                    break;
                case CUSTOM:
                    pClause = null;
                    break;
            }
            return pClause;

        } catch (Exception ex) {
            throw new InvalidInputException("Generating whare clause failed");
        }
    }

    public static String generateWhereClause(String ref, ArrayList<DOPropertyFilter> filterData) throws CustomException {
        try {
            StringBuffer buff = new StringBuffer();

            String temp;
            boolean grouped;
            DOPropertyFilter f, g;
            FilterGroupingOperator go;

            ArrayList<DOPropertyFilter> usedFilters = new ArrayList<>();

            for (int i = 0; i < filterData.size(); i++) {
                f = filterData.get(i);
                temp = generatePropertyClause(ref, f);
                if (temp == null) {
                    continue;
                }

                grouped = false;
                if (usedFilters.contains(f)) {
                    continue;
                }

                //check grouped with this property
                if (f.getGroup() != null && !f.getGroup().isEmpty()) {
                    //check with group name
                    for (int j = i + 1; j < filterData.size(); j++) {
                        g = filterData.get(j);

                        if (f.getGroup().equals(g.getGroup())) {
                            //grouped
                            grouped = true;

                            go = g.getGroupingOperator();
                            if (go == null) {
                                go = FilterGroupingOperator.AND;
                            }

                            usedFilters.add(g);

                            switch (go) {
                                case AND:
                                    temp += " AND " + generatePropertyClause(ref, g);
                                    break;

                                case OR:
                                    temp += " OR " + generatePropertyClause(ref, g);
                                    break;
                            }

                        }

                    }

                } else {
                    //check with field name
                    for (int j = i + 1; j < filterData.size(); j++) {
                        g = filterData.get(j);

                        if (f.getProperty() != null && f.getProperty().equals(g.getGroupProperty())) {
                            //grouped
                            grouped = true;

                            go = g.getGroupingOperator();
                            if (go == null) {
                                go = FilterGroupingOperator.AND;
                            }

                            usedFilters.add(g);

                            switch (go) {
                                case AND:
                                    temp += " AND " + generatePropertyClause(ref, g);
                                    break;

                                case OR:
                                    temp += " OR " + generatePropertyClause(ref, g);
                                    break;
                            }

                        }
                    }
                }//end else

                if (grouped) {
                    temp = "(" + temp + ") ";
                }

                if (temp != null && !temp.isEmpty()) {
                    if (f.getGroupingOperator() != null) {
                        switch (f.getGroupingOperator()) {
                            case AND:
                                if (!buff.isEmpty()) {
                                    buff.append(" AND ");
                                }
                                break;
                            case OR:
                                if (!buff.isEmpty()) {
                                    buff.append(" OR ");
                                }
                                break;
                        }

                    } else {
                        //buff.append(" AND ");
                    }

                    buff.append(temp);
                }
                usedFilters.add(f);
            }

            return buff.toString();
        } catch (Exception ex) {
            throw new InvalidInputException("Generating whare clause failed");
        }
    }

    private static String generatePropertyClause(String[] refs, List<String> optional, DOPropertyFilter pFilter) throws CustomException {
        try {
            String clauseString = "";
            if (optional.contains(pFilter.getProperty())) {
                return buildClause(pFilter.getProperty(), pFilter);
            }

            StringBuilder pClause = new StringBuilder();
            for (String ref : refs) {
                String clause = buildClause(ref + "." + pFilter.getProperty(), pFilter);
                if (clause != null) {
                    if (pClause.length() > 0) {
                        pClause.append(" OR ");
                    }
                    pClause.append(clause);
                }
            }
            clauseString = pClause.toString();
            if (!clauseString.isEmpty() && refs.length > 1) {
                clauseString = "(" + clauseString + ")";
            }
            return clauseString;
        } catch (Exception ex) {
            throw new InvalidInputException("Generating where clause failed");
        }
    }

    private static String buildClause(String property, DOPropertyFilter pFilter) {
        switch (pFilter.getOperator()) {
            case EQUAL:
                return property + " = " + pFilter.getValue() + " ";
            case NOT_EQUAL:
                return property + " <> " + pFilter.getValue() + " ";
            case STRING_EQUAL:

                if (!(pFilter.getValue() == null || pFilter.getValue().toString().isEmpty())) {
                    return property + " = '" + pFilter.getValue() + "' ";
                } else {
                    return null;
                }

            case STRING_NOT_EQUAL:
                return property + " <> '" + pFilter.getValue() + "' ";
            case LESS_THAN:
                return property + " < " + pFilter.getValue() + " ";
            case GREATER_THAN:
                return property + " > " + pFilter.getValue() + " ";

            case LESS_THAN_EQUAL:
                return property + " <= " + pFilter.getValue() + " ";

            case GREATER_THAN_EQUAL:
                return property + " >= " + pFilter.getValue() + " ";
            case CONTAINS:
                String value = pFilter.getValue() != null ? pFilter.getValue().toString() : null;
                if (value == null || value.isEmpty()) {
                    return null;
                }
                return "lower(" + property + ") CONTAINS ('" + value.toLowerCase() + "') ";
            default:
                return null;
        }
    }

    public static String generateWhereClause(String[] refs, String[] optional, ArrayList<DOPropertyFilter> filterData) throws CustomException {
        try {
            StringBuffer buff = new StringBuffer();

            String temp;
            boolean grouped;
            DOPropertyFilter f, g;
            FilterGroupingOperator go;

            ArrayList<DOPropertyFilter> usedFilters = new ArrayList<>();
            List<String> optionalList = Arrays.asList(optional);
            for (int i = 0; i < filterData.size(); i++) {
                f = filterData.get(i);
                if (f.value == null) {
                    continue;
                }
                if (f.value.toString().isEmpty()) {
                    continue;
                }
                temp = generatePropertyClause(refs, optionalList, f);
                if (temp == null) {
                    continue;
                }
                if (temp.isEmpty()) {
                    continue;
                }

                grouped = false;
                if (usedFilters.contains(f)) {
                    continue;
                }

                //check grouped with this property
                if (f.getGroup() != null && !f.getGroup().isEmpty()) {
                    //check with group name
                    for (int j = i + 1; j < filterData.size(); j++) {
                        g = filterData.get(j);

                        if (g.value == null) {
                            continue;
                        }
                        if (g.value.toString().isEmpty()) {
                            continue;
                        }

                        if (f.getGroup().equals(g.getGroup())) {
                            //grouped
                            grouped = true;

                            go = g.getGroupingOperator();
                            if (go == null) {
                                go = FilterGroupingOperator.AND;
                            }

                            usedFilters.add(g);

                            switch (go) {
                                case AND:
                                    temp += " AND " + generatePropertyClause(refs, optionalList, g);
                                    break;

                                case OR:
                                    temp += " OR " + generatePropertyClause(refs, optionalList, g);
                                    break;
                            }

                        }

                    }

                } else {
                    //check with field name
                    for (int j = i + 1; j < filterData.size(); j++) {
                        g = filterData.get(j);

                        if (f.getProperty() != null && f.getProperty().equals(g.getGroupProperty())) {
                            //grouped
                            grouped = true;

                            go = g.getGroupingOperator();
                            if (go == null) {
                                go = FilterGroupingOperator.AND;
                            }

                            usedFilters.add(g);

                            switch (go) {
                                case AND:
                                    temp += " AND " + generatePropertyClause(refs, optionalList, g);
                                    break;

                                case OR:
                                    temp += " OR " + generatePropertyClause(refs, optionalList, g);
                                    break;
                            }

                        }
                    }
                }//end else

                if (grouped) {
                    temp = "(" + temp + ") ";
                }

                if (temp != null && !temp.isEmpty()) {
                    if (f.getGroupingOperator() != null && !buff.isEmpty()) {
                        switch (f.getGroupingOperator()) {
                            case AND:
                                buff.append(" AND ");
                                break;

                            case OR:
                                buff.append(" OR ");
                                break;
                        }

                    } else {
                        //buff.append(" AND ");
                    }

                    buff.append(temp);
                }
                usedFilters.add(f);
            }

            return buff.toString();
        } catch (Exception ex) {
            throw new InvalidInputException("Generating whare clause failed");
        }
    }

    public static String generateOrderClause(ArrayList<String> orderFields, String[] entities, String[] optional) {
        String odrStr = "";
        List<String> optionalList = Arrays.asList(optional);
        for (String orderField : orderFields) {
            String feilds[] = orderField.split(" ");
            if (!odrStr.isEmpty()) {
                odrStr += ",";
            }
            odrStr += generateCoalesceQuery(entities, optionalList, feilds[0]);
            if (feilds.length > 1) {
                odrStr += " " + feilds[1] + " ";
            }
        }
        return odrStr;
    }

    public static String generateCoalesceQuery(String[] entities, List<String> optional, String property) {
        StringBuilder coalesceBuilder = new StringBuilder("COALESCE(");

        if (optional.contains(property)) {
            coalesceBuilder.append("toString(").append(property).append(")");
        } else {
            for (int i = 0; i < entities.length; i++) {
                coalesceBuilder.append("toString(").append(entities[i]).append(".").append(property).append(")");
                if (i < entities.length - 1) {
                    coalesceBuilder.append(", ");
                }
            }
        }

        coalesceBuilder.append(", '')");
        return coalesceBuilder.toString();
    }

    public static void main(String[] args) {

        try {
            ArrayList<DOPropertyFilter> filterData = new ArrayList<>();

            DOPropertyFilter f1 = new DOPropertyFilter();
            f1.setProperty("accountname");
            f1.setValue("su");
            f1.setOperator(FilterOperator.CONTAINS);
            filterData.add(f1);

//            DOPropertyFilter f2 = new DOPropertyFilter();
//            f2.setProperty("ip");
//            f2.setValue("127.0.0.1");
//            f2.setOperator(FilterOperator.EQUAL);
//            f2.setGroupingOperator(FilterGroupingOperator.OR);
//            filterData.add(f2);
//
//            DOPropertyFilter f3 = new DOPropertyFilter();
//            f3.setProperty("ip");
//            f3.setValue("127.0.0.2");
//            f3.setOperator(FilterOperator.EQUAL);
//            f3.setGroupProperty("ip");
//            f3.setGroupingOperator(FilterGroupingOperator.OR);
//            filterData.add(f3);
//
//            DOPropertyFilter f4 = new DOPropertyFilter();
//            f4.setProperty("ip");
//            f4.setValue("127.0.0.3");
//            f4.setOperator(FilterOperator.EQUAL);
//            f4.setGroupProperty("ip");
//            f4.setGroupingOperator(FilterGroupingOperator.OR);
            // filterData.add(f4);
            String w = FilterUtil.generateWhereClause("a", filterData);
            System.out.println(">>" + w);
        } catch (CustomException ex) {
            Logger.getLogger(FilterUtil.class.getName()).log(Level.SEVERE, null, ex);
        }

    }
}
