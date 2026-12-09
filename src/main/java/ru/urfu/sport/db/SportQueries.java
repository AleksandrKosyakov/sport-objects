package ru.urfu.sport.db;

import ru.urfu.sport.model.RegionCount;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SportQueries {
    private static final String MOSCOW = "Москва";
    private static final String MOSCOW_REGION = "Московская область";
    private static final String MOSCOW_MERGED = "Москва и Московская область";

    private final Connection conn;

    public SportQueries(Connection conn) {
        this.conn = conn;
    }

    /** Запрос 1: число объектов по регионам, Москва и Московская область объединены. */
    public List<RegionCount> countByRegionMergedMoscow() throws SQLException {
        String sql = "SELECT region_name, COUNT(*) AS cnt FROM ("
                + "SELECT CASE WHEN r.name IN (?, ?) THEN ? ELSE r.name END AS region_name "
                + "FROM dbo.sport_object o JOIN dbo.region r ON r.id = o.region_id) t "
                + "GROUP BY region_name "
                + "ORDER BY cnt DESC, region_name";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, MOSCOW);
            ps.setString(2, MOSCOW_REGION);
            ps.setString(3, MOSCOW_MERGED);
            try (ResultSet rs = ps.executeQuery()) {
                return readRegionCounts(rs);
            }
        }
    }

    /** Запрос 2: среднее число объектов на один регион. */
    public double averagePerRegion() throws SQLException {
        String sql = "SELECT AVG(CAST(cnt AS FLOAT)) FROM ("
                + "SELECT COUNT(*) AS cnt FROM dbo.sport_object GROUP BY region_id) t";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getDouble(1);
        }
    }

    /** Запрос 3: регионы с наибольшим числом объектов (первые n). */
    public List<RegionCount> topRegions(int n) throws SQLException {
        String sql = "SELECT TOP (?) r.name AS region_name, COUNT(*) AS cnt "
                + "FROM dbo.sport_object o JOIN dbo.region r ON r.id = o.region_id "
                + "GROUP BY r.name "
                + "ORDER BY cnt DESC, r.name";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, n);
            try (ResultSet rs = ps.executeQuery()) {
                return readRegionCounts(rs);
            }
        }
    }

    private List<RegionCount> readRegionCounts(ResultSet rs) throws SQLException {
        List<RegionCount> list = new ArrayList<>();
        while (rs.next()) {
            list.add(new RegionCount(rs.getString("region_name"), rs.getInt("cnt")));
        }
        return list;
    }
}