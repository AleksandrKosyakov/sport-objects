package ru.urfu.sport.db;

import ru.urfu.sport.model.Region;
import ru.urfu.sport.model.SportObject;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.Collection;
import java.util.List;

public class SportObjectRepository {
    private final Connection conn;

    public SportObjectRepository(Connection conn) {
        this.conn = conn;
    }

    /** Пересоздаёт таблицы, поэтому программу можно запускать повторно без дублей. */
    public void createTables() throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.execute("IF OBJECT_ID('dbo.sport_object', 'U') IS NOT NULL DROP TABLE dbo.sport_object");
            st.execute("IF OBJECT_ID('dbo.region', 'U') IS NOT NULL DROP TABLE dbo.region");
            st.execute("CREATE TABLE dbo.region ("
                    + "id INT NOT NULL PRIMARY KEY, "
                    + "name NVARCHAR(100) NOT NULL UNIQUE)");
            st.execute("CREATE TABLE dbo.sport_object ("
                    + "id INT NOT NULL PRIMARY KEY, "
                    + "name NVARCHAR(500) NOT NULL, "
                    + "region_id INT NOT NULL REFERENCES dbo.region(id), "
                    + "address NVARCHAR(500) NULL, "
                    + "registration_date DATE NULL)");
        }
    }

    public void saveAll(Collection<Region> regions, List<SportObject> objects) throws SQLException {
        boolean oldAutoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try {
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO dbo.region (id, name) VALUES (?, ?)")) {
                for (Region r : regions) {
                    ps.setInt(1, r.getId());
                    ps.setString(2, r.getName());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO dbo.sport_object (id, name, region_id, address, registration_date) "
                            + "VALUES (?, ?, ?, ?, ?)")) {
                for (SportObject o : objects) {
                    ps.setInt(1, o.getNumber());
                    ps.setString(2, o.getName());
                    ps.setInt(3, o.getRegion().getId());
                    ps.setString(4, o.getAddress());
                    if (o.getRegistrationDate() == null) {
                        ps.setNull(5, Types.DATE);
                    } else {
                        ps.setDate(5, Date.valueOf(o.getRegistrationDate()));
                    }
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(oldAutoCommit);
        }
    }
}