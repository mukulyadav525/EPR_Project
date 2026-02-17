package edu.univ.erp.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;

public final class DbConnectionPool {

    private static final HikariDataSource AUTH_DS;
    private static final HikariDataSource ERP_DS;

    static {
        try {
            String driverClass = "com.mysql.cj.jdbc.Driver";

            HikariConfig authCfg = new HikariConfig();
            authCfg.setDriverClassName(driverClass);
            authCfg.setJdbcUrl(DbConfig.get("auth.jdbc.url"));
            authCfg.setUsername(DbConfig.get("auth.db.user"));
            authCfg.setPassword(DbConfig.get("auth.db.pass"));

            authCfg.setPoolName("AuthPool");
            authCfg.setMaximumPoolSize(5);
            authCfg.setMinimumIdle(1);

            authCfg.setConnectionTimeout(30000);
            authCfg.setIdleTimeout(600000);
            authCfg.setMaxLifetime(1800000);

            AUTH_DS = new HikariDataSource(authCfg);


            HikariConfig erpCfg = new HikariConfig();
            erpCfg.setDriverClassName(driverClass);
            erpCfg.setJdbcUrl(DbConfig.get("erp.jdbc.url"));
            erpCfg.setUsername(DbConfig.get("erp.db.user"));
            erpCfg.setPassword(DbConfig.get("erp.db.pass"));

            erpCfg.setPoolName("ErpPool");
            erpCfg.setMaximumPoolSize(10);
            erpCfg.setMinimumIdle(2);

            erpCfg.setConnectionTimeout(30000);
            erpCfg.setIdleTimeout(600000);
            erpCfg.setMaxLifetime(1800000);

            ERP_DS = new HikariDataSource(erpCfg);

        } catch (Exception e) {
            throw new RuntimeException(
                    "❌ Failed to initialize database connection pools. " +
                            "Check db.properties and database credentials.",
                    e
            );
        }
    }

    private DbConnectionPool() {
    }

    public static DataSource authDataSource() {
        return AUTH_DS;
    }

    public static DataSource erpDataSource() {
        return ERP_DS;
    }

    public static void closeAll() {
        if (AUTH_DS != null) AUTH_DS.close();
        if (ERP_DS != null) ERP_DS.close();
    }
}
