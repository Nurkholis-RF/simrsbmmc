package fungsi;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.CallableStatement;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class AuditDokumenSql {
    private static final Pattern DML = Pattern.compile(
            "(?is)^\\s*(?:/\\*.*?\\*/\\s*)*(INSERT(?:\\s+IGNORE)?\\s+INTO|REPLACE\\s+INTO|UPDATE|DELETE\\s+FROM)\\s+((?:[`\"]?[\\w$]+[`\"]?\\s*\\.\\s*)?[`\"]?[\\w$]+[`\"]?)");
    private static final Pattern FILTER_KEY = Pattern.compile(
            "(?i)(`?no_rawat`?|`?no_rkm_medis`?)\\s*=\\s*\\?");
    private static final Pattern INSERT_COLUMNS = Pattern.compile(
            "(?is)\\b(?:INSERT(?:\\s+IGNORE)?\\s+INTO|REPLACE\\s+INTO)\\s+(?:[`\"]?[\\w$]+[`\"]?\\s*\\.\\s*)?[`\"]?[\\w$]+[`\"]?\\s*\\(([^)]*)\\)\\s*VALUES\\s*\\(");
    private static final Pattern INSERT_VALUES = Pattern.compile(
            "(?is)\\b(?:INSERT(?:\\s+IGNORE)?\\s+INTO|REPLACE\\s+INTO)\\s+(?:[`\"]?[\\w$]+[`\"]?\\s*\\.\\s*)?[`\"]?[\\w$]+[`\"]?\\s*(?:\\([^)]*\\)\\s*)?VALUES\\s*\\((.*)\\)");
    private static final Pattern INLINE_KEY = Pattern.compile(
            "(?i)(no_rawat|no_rkm_medis)\\s*=\\s*['\"]?([^'\"\\s,)]+)");
    private static final Map<Connection, Connection> WRAPPERS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<String, List<String>> DOCUMENT_KEYS = new ConcurrentHashMap<>();

    private AuditDokumenSql() {
    }

    static Connection wrap(Connection connection) {
        if (connection == null || Proxy.isProxyClass(connection.getClass())) {
            return connection;
        }
        synchronized (WRAPPERS) {
            Connection wrapped = WRAPPERS.get(connection);
            if (wrapped == null) {
                wrapped = (Connection) Proxy.newProxyInstance(
                        Connection.class.getClassLoader(),
                        new Class<?>[]{Connection.class},
                        new ConnectionHandler(connection));
                WRAPPERS.put(connection, wrapped);
            }
            return wrapped;
        }
    }

    static boolean isClinicalWrite(Connection connection, String sql) throws SQLException {
        return describe(connection, sql) != null;
    }

    static void clearMetadataCache() {
        DOCUMENT_KEYS.clear();
        WRAPPERS.clear();
    }

    private static Write describe(Connection connection, String sql) throws SQLException {
        if (sql == null) {
            return null;
        }
        Matcher matcher = DML.matcher(sql);
        if (!matcher.find()) {
            return null;
        }
        String verb = matcher.group(1).trim().toUpperCase(Locale.ROOT);
        if (verb.contains("REPLACE")) {
            verb = "REPLACE";
        } else if (verb.contains("INSERT")) {
            verb = sql.toLowerCase(Locale.ROOT).contains("on duplicate key update") ? "UPSERT" : "INSERT";
        } else if (verb.startsWith("DELETE")) {
            verb = "DELETE";
        } else {
            verb = "UPDATE";
        }

        String tableReference = matcher.group(2).replace("`", "").replace("\"", "").replace(" ", "");
        String table = tableReference.substring(tableReference.lastIndexOf('.') + 1);
        List<String> keys = documentKeys(connection, table);
        return keys.isEmpty() ? null : new Write(verb, table, keys);
    }

    private static List<String> documentKeys(Connection connection, String table) throws SQLException {
        String catalog = connection.getCatalog();
        String cacheKey = String.valueOf(catalog).toLowerCase(Locale.ROOT) + "." + table.toLowerCase(Locale.ROOT);
        List<String> cached = DOCUMENT_KEYS.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        List<String> columns = new ArrayList<>();
        List<String> primaryKeys = new ArrayList<>();
        DatabaseMetaData metadata = connection.getMetaData();
        try (ResultSet rs = metadata.getColumns(catalog, null, table, null)) {
            while (rs.next()) {
                columns.add(rs.getString("COLUMN_NAME"));
            }
        }
        if (columns.isEmpty()) {
            try (ResultSet rs = metadata.getColumns(catalog, null, table.toUpperCase(Locale.ROOT), null)) {
                while (rs.next()) {
                    columns.add(rs.getString("COLUMN_NAME"));
                }
            }
        }
        for (String column : columns) {
            if ("no_rawat".equalsIgnoreCase(column) || "no_rkm_medis".equalsIgnoreCase(column)) {
                primaryKeys.add(column);
            }
        }
        if (!primaryKeys.isEmpty()) {
            try (ResultSet rs = metadata.getPrimaryKeys(catalog, null, table)) {
                while (rs.next()) {
                    String column = rs.getString("COLUMN_NAME");
                    if (column != null && !primaryKeys.contains(column)) {
                        primaryKeys.add(column);
                    }
                }
            }
        }
        List<String> result = Collections.unmodifiableList(primaryKeys);
        DOCUMENT_KEYS.put(cacheKey, result);
        return result;
    }

    private static String identity(Write write, String sql, Map<Integer, Object> parameters,
            Connection connection) throws SQLException {
        Map<String, String> values = new LinkedHashMap<>();
        if ("INSERT".equals(write.action) || "UPSERT".equals(write.action) || "REPLACE".equals(write.action)) {
            Matcher columnsMatcher = INSERT_COLUMNS.matcher(sql);
            if (columnsMatcher.find()) {
                String[] columns = columnsMatcher.group(1).split(",");
                for (int i = 0; i < columns.length; i++) {
                    String column = columns[i].replace("`", "").replace("\"", "").trim();
                    if (containsIgnoreCase(write.keys, column) && parameters.containsKey(i + 1)) {
                        values.put(column, value(parameters.get(i + 1)));
                    }
                }
            } else {
                Matcher valuesMatcher = INSERT_VALUES.matcher(sql);
                if (valuesMatcher.find()) {
                    List<String> columns = tableColumns(connection, write.table);
                    if (!parameters.isEmpty()) {
                        int index = 1;
                        for (String column : columns) {
                            if (containsIgnoreCase(write.keys, column) && parameters.containsKey(index)) {
                                values.put(column, value(parameters.get(index)));
                            }
                            index++;
                        }
                    } else {
                        List<String> rowValues = splitValues(valuesMatcher.group(1));
                        for (int i = 0; i < columns.size() && i < rowValues.size(); i++) {
                            if (containsIgnoreCase(write.keys, columns.get(i))) {
                                values.put(columns.get(i), value(unquote(rowValues.get(i))));
                            }
                        }
                    }
                }
            }
        } else {
            Matcher matcher = FILTER_KEY.matcher(sql);
            while (matcher.find()) {
                String column = matcher.group(1).replace("`", "").trim();
                int parameterIndex = countPlaceholders(sql, matcher.start()) + 1;
                if (containsIgnoreCase(write.keys, column) && parameters.containsKey(parameterIndex)) {
                    values.put(column, value(parameters.get(parameterIndex)));
                }
            }
        }
        if ("INSERT".equals(write.action) || "UPSERT".equals(write.action) || "REPLACE".equals(write.action)) {
            Matcher matcher = FILTER_KEY.matcher(sql);
            while (matcher.find()) {
                String column = matcher.group(1).replace("`", "").trim();
                int parameterIndex = countPlaceholders(sql, matcher.start()) + 1;
                if (containsIgnoreCase(write.keys, column) && parameters.containsKey(parameterIndex)) {
                    values.put(column, value(parameters.get(parameterIndex)));
                }
            }
        }
        Matcher inline = INLINE_KEY.matcher(sql);
        while (inline.find()) {
            if (containsIgnoreCase(write.keys, inline.group(1))) {
                values.put(inline.group(1), inline.group(2));
            }
        }
        if (values.isEmpty()) {
            return "IDENTITAS_TIDAK_TERURAI";
        }
        StringBuilder result = new StringBuilder();
        for (Map.Entry<String, String> entry : values.entrySet()) {
            if (result.length() > 0) {
                result.append(',');
            }
            result.append(entry.getKey()).append('=').append(entry.getValue());
        }
        return result.toString();
    }

    private static List<String> tableColumns(Connection connection, String table) throws SQLException {
        List<String> columns = new ArrayList<>();
        try (ResultSet rs = connection.getMetaData().getColumns(connection.getCatalog(), null, table, null)) {
            while (rs.next()) {
                columns.add(rs.getString("COLUMN_NAME"));
            }
        }
        return columns;
    }

    private static List<String> splitValues(String values) {
        List<String> result = new ArrayList<>();
        StringBuilder value = new StringBuilder();
        boolean single = false;
        boolean dbl = false;
        int depth = 0;
        for (int i = 0; i < values.length(); i++) {
            char c = values.charAt(i);
            if (c == '\'' && !dbl && (i == 0 || values.charAt(i - 1) != '\\')) single = !single;
            else if (c == '"' && !single && (i == 0 || values.charAt(i - 1) != '\\')) dbl = !dbl;
            else if (c == '(' && !single && !dbl) depth++;
            else if (c == ')' && !single && !dbl) depth--;
            if (c == ',' && !single && !dbl && depth == 0) {
                result.add(value.toString().trim());
                value.setLength(0);
            } else {
                value.append(c);
            }
        }
        result.add(value.toString().trim());
        return result;
    }

    private static String unquote(String value) {
        String result=value.trim();
        if(result.length()>=2 && ((result.charAt(0)=='\'' && result.charAt(result.length()-1)=='\'')
                || (result.charAt(0)=='"' && result.charAt(result.length()-1)=='"'))){
            result=result.substring(1,result.length()-1);
        }
        return result.replace("\\'", "'").replace("\\\"", "\"");
    }

    private static int countPlaceholders(String sql, int end) {
        int count = 0;
        boolean single = false;
        boolean dbl = false;
        boolean backtick = false;
        for (int i = 0; i < end; i++) {
            char c = sql.charAt(i);
            if (c == '\'' && !dbl && !backtick) single = !single;
            else if (c == '"' && !single && !backtick) dbl = !dbl;
            else if (c == '`' && !single && !dbl) backtick = !backtick;
            else if (c == '?' && !single && !dbl && !backtick) count++;
        }
        return count;
    }

    private static boolean containsIgnoreCase(List<String> values, String value) {
        for (String item : values) {
            if (item.equalsIgnoreCase(value)) {
                return true;
            }
        }
        return false;
    }

    private static String value(Object value) {
        if (value == null) {
            return "NULL";
        }
        String result = value.toString().replace("|", "/").replace("\r", " ").replace("\n", " ");
        return result.length() > 160 ? result.substring(0, 160) : result;
    }

    private static void writeAudit(Connection connection, Write write, String sql,
            Map<Integer, Object> parameters) throws SQLException {
        String actor = akses.getkode();
        if (actor == null || actor.trim().isEmpty()) {
            actor = "UNKNOWN";
        }
        String event = "AUDIT|" + write.action + "|" + write.table + "|"
                + identity(write, sql, parameters, connection);
        if (event.length() > 60000) {
            event = event.substring(0, 60000);
        }
        try (PreparedStatement ps = connection.prepareStatement("insert into trackersql values(now(),?,?)")) {
            ps.setString(1, event);
            ps.setString(2, actor);
            ps.executeUpdate();
        }
    }

    private static final class Write {
        private final String action;
        private final String table;
        private final List<String> keys;

        private Write(String action, String table, List<String> keys) {
            this.action = action;
            this.table = table;
            this.keys = keys;
        }
    }

    private static final class ConnectionHandler implements InvocationHandler {
        private volatile Connection connection;

        private ConnectionHandler(Connection connection) {
            this.connection = connection;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            Connection current = koneksiDB.currentConnection();
            if (current != null && current != connection) {
                connection = current;
            }
            if("getConnection".equals(method.getName())){
                return wrap(connection);
            }
            try {
                Object result = method.invoke(connection, args);
                if (result instanceof PreparedStatement) {
                    return wrapStatement((Statement) result, (String) args[0], connection);
                }
                if (result instanceof Statement) {
                    return wrapStatement((Statement) result, null, connection);
                }
                return result;
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
        }
    }

    private static Statement wrapStatement(Statement statement, String preparedSql, Connection connection) {
        Class<?> type = statement instanceof CallableStatement ? CallableStatement.class
                : statement instanceof PreparedStatement ? PreparedStatement.class : Statement.class;
        return (Statement) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                new StatementHandler(statement, preparedSql, connection));
    }

    private static final class StatementHandler implements InvocationHandler {
        private final Statement statement;
        private final String preparedSql;
        private final Connection connection;
        private final Map<Integer, Object> parameters = new HashMap<>();
        private final List<Map<Integer, Object>> batchParameters = new ArrayList<>();
        private final List<String> batchStatements = new ArrayList<>();

        private StatementHandler(Statement statement, String preparedSql, Connection connection) {
            this.statement = statement;
            this.preparedSql = preparedSql;
            this.connection = connection;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if (isExecutionMethod(method.getName())) {
                synchronized (connection) {
                    return invokeStatement(method, args);
                }
            }
            return invokeStatement(method, args);
        }

        private Object invokeStatement(Method method, Object[] args) throws Throwable {
            String name = method.getName();
            if (name.startsWith("set") && args != null && args.length >= 2 && args[0] instanceof Integer) {
                parameters.put((Integer) args[0], "setNull".equals(name)?null:args[1]);
            } else if ("clearParameters".equals(name)) {
                parameters.clear();
            } else if ("addBatch".equals(name)) {
                batchParameters.add(new HashMap<>(parameters));
                if(args!=null && args.length>0 && args[0] instanceof String){
                    batchStatements.add((String)args[0]);
                }
            } else if("clearBatch".equals(name)){
                batchParameters.clear();
                batchStatements.clear();
            }

            String sql = preparedSql;
            if (args != null && args.length > 0 && args[0] instanceof String
                    && ("execute".equals(name) || "executeUpdate".equals(name) || "executeLargeUpdate".equals(name)
                    || "addBatch".equals(name))) {
                sql = (String) args[0];
            }
            if ("executeBatch".equals(name) || "executeLargeBatch".equals(name)) {
                return executeBatch(method, args);
            }
            if (!("execute".equals(name) || "executeUpdate".equals(name) || "executeLargeUpdate".equals(name))) {
                try {
                    return method.invoke(statement, args);
                } catch (InvocationTargetException e) {
                    throw e.getCause();
                }
            }
            Write write = describe(connection, sql);
            if (write == null) {
                try {
                    return method.invoke(statement, args);
                } catch (InvocationTargetException e) {
                    throw e.getCause();
                }
            }
            return executeAudited(method, args, write, sql, parameters);
        }

        private boolean isExecutionMethod(String name) {
            return "execute".equals(name) || "executeUpdate".equals(name)
                    || "executeLargeUpdate".equals(name) || "executeBatch".equals(name)
                    || "executeLargeBatch".equals(name);
        }

        private Object executeBatch(Method method, Object[] args) throws Throwable {
            List<String> statements = new ArrayList<>();
            if(preparedSql!=null){
                for(int i=0;i<batchParameters.size();i++){
                    statements.add(preparedSql);
                }
            }else{
                statements.addAll(batchStatements);
            }
            List<Write> writes = new ArrayList<>();
            for(String sql:statements){
                writes.add(describe(connection,sql));
            }
            boolean hasClinicalWrite=false;
            for(Write write:writes){
                hasClinicalWrite|=write!=null;
            }
            if (!hasClinicalWrite) {
                try {
                    return method.invoke(statement, args);
                } catch (InvocationTargetException e) {
                    throw e.getCause();
                }
            }
            boolean ownTransaction = connection.getAutoCommit();
            if (ownTransaction) connection.setAutoCommit(false);
            try {
                Object result = method.invoke(statement, args);
                for (int i=0;i<writes.size();i++) {
                    Write write=writes.get(i);
                    if(write!=null){
                        Map<Integer,Object> values=i<batchParameters.size()?batchParameters.get(i):Collections.emptyMap();
                        writeAudit(connection,write,statements.get(i),values);
                    }
                }
                if (ownTransaction) connection.commit();
                batchParameters.clear();
                batchStatements.clear();
                return result;
            } catch (InvocationTargetException e) {
                if (ownTransaction) connection.rollback();
                throw e.getCause();
            } catch (SQLException e) {
                if (ownTransaction) connection.rollback();
                throw e;
            } finally {
                if (ownTransaction) connection.setAutoCommit(true);
            }
        }

        private Object executeAudited(Method method, Object[] args, Write write,
                String sql, Map<Integer, Object> values) throws Throwable {
            boolean ownTransaction = connection.getAutoCommit();
            if (ownTransaction) connection.setAutoCommit(false);
            try {
                Object result = method.invoke(statement, args);
                writeAudit(connection, write, sql, values);
                if (ownTransaction) connection.commit();
                return result;
            } catch (InvocationTargetException e) {
                if (ownTransaction) connection.rollback();
                throw e.getCause();
            } catch (SQLException e) {
                if (ownTransaction) connection.rollback();
                throw e;
            } finally {
                if (ownTransaction) connection.setAutoCommit(true);
            }
        }
    }
}
