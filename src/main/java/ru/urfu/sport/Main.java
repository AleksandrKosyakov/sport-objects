package ru.urfu.sport;

import ru.urfu.sport.csv.SportObjectCsvReader;
import ru.urfu.sport.db.Database;
import ru.urfu.sport.db.SportObjectRepository;
import ru.urfu.sport.model.SportObject;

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
        }
    }
}