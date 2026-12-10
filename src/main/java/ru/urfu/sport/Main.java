package ru.urfu.sport;

import ru.urfu.sport.csv.SportObjectCsvReader;
import ru.urfu.sport.db.Database;
import ru.urfu.sport.db.SportObjectRepository;
import ru.urfu.sport.db.SportQueries;
import ru.urfu.sport.model.RegionCount;
import ru.urfu.sport.model.SportObject;
import ru.urfu.sport.chart.RegionChartBuilder;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        SportObjectCsvReader reader = new SportObjectCsvReader();
        List<SportObject> objects = reader.read(Paths.get("data", "sport_objects.csv"));
        System.out.println("Прочитано объектов: " + objects.size());
        System.out.println("Пропущено строк: " + reader.getSkipped());
        System.out.println("Регионов: " + reader.getRegions().size());

        try (Connection conn = Database.getConnection()) {
            SportObjectRepository repo = new SportObjectRepository(conn);
            repo.createTables();
            repo.saveAll(reader.getRegions(), objects);
            System.out.println("Данные сохранены в БД");

            SportQueries queries = new SportQueries(conn);

            System.out.println();
            System.out.println("=== Запрос 1: объекты спорта по регионам (Москва и МО объединены) ===");
            List<RegionCount> byRegion = queries.countByRegionMergedMoscow();
            for (RegionCount rc : byRegion) {
                System.out.printf("%-40s %d%n", rc.getRegionName(), rc.getCount());
            }

            System.out.println();
            System.out.println("=== Запрос 2: среднее количество объектов в регионе ===");
            System.out.printf("%.2f%n", queries.averagePerRegion());

            System.out.println();
            System.out.println("=== Запрос 3: 3 региона с наибольшим количеством объектов ===");
            int place = 1;
            for (RegionCount rc : queries.topRegions(3)) {
                System.out.printf("%d. %-30s %d%n", place++, rc.getRegionName(), rc.getCount());
            }
            System.out.println();
            RegionChartBuilder.saveAllRegions(byRegion, Paths.get("screenshots", "chart_all_regions.png"));
            RegionChartBuilder.saveTopRegions(byRegion, 15, Paths.get("screenshots", "chart_top15.png"));
        }
    }
}