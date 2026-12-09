package ru.urfu.sport;

import ru.urfu.sport.csv.SportObjectCsvReader;
import ru.urfu.sport.db.Database;
import ru.urfu.sport.model.SportObject;

import java.sql.Connection;
import java.nio.file.Paths;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        try (Connection conn = Database.getConnection()) {
            System.out.println("БД: подключение успешно (" + conn.getCatalog() + ")");
        }

        SportObjectCsvReader reader = new SportObjectCsvReader();
        List<SportObject> objects = reader.read(Paths.get("data", "sport_objects.csv"));

        System.out.println("Прочитано объектов: " + objects.size());
        System.out.println("Пропущено строк: " + reader.getSkipped());
        System.out.println("Регионов: " + reader.getRegions().size());
        for (int i = 0; i < 3; i++) {
            System.out.println(objects.get(i));
        }
    }
}