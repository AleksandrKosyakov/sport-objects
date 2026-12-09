package ru.urfu.sport.csv;

import ru.urfu.sport.model.Region;
import ru.urfu.sport.model.SportObject;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SportObjectCsvReader {
    private static final Charset CSV_CHARSET = Charset.forName("windows-1251");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    // дата в конце строки: ,"17.11.2011"
    private static final Pattern DATE_AT_END = Pattern.compile(",\"(\\d{2}\\.\\d{2}\\.\\d{4})\"$");
    // "название","регион","адрес" (регион может быть пустым)
    private static final Pattern FIELDS = Pattern.compile("^\"(.*)\",(?:\"([^\"]*)\"|),\"(.*)\"$");

    private final Map<String, Region> regions = new LinkedHashMap<>();
    private int skipped = 0;

    public List<SportObject> read(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path, CSV_CHARSET);
        List<SportObject> result = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) { // строка 0 - заголовок
            SportObject obj = parseLine(lines.get(i));
            if (obj == null) {
                skipped++;
            } else {
                result.add(obj);
            }
        }
        return result;
    }

    private SportObject parseLine(String line) {
        int firstComma = line.indexOf(',');
        if (firstComma < 0) {
            return null;
        }
        int number;
        try {
            number = Integer.parseInt(line.substring(0, firstComma).trim());
        } catch (NumberFormatException e) {
            return null;
        }

        String rest = line.substring(firstComma + 1);
        LocalDate date = null;
        Matcher dateMatcher = DATE_AT_END.matcher(rest);
        if (dateMatcher.find()) {
            try {
                date = LocalDate.parse(dateMatcher.group(1), DATE_FORMAT);
            } catch (DateTimeParseException e) {
                date = null;
            }
            rest = rest.substring(0, dateMatcher.start());
        } else if (rest.endsWith(",")) {
            rest = rest.substring(0, rest.length() - 1); // дата пустая
        } else {
            return null;
        }

        Matcher fields = FIELDS.matcher(rest);
        if (!fields.matches()) {
            return null;
        }
        String name = fields.group(1).trim();
        String regionName = normalizeRegion(fields.group(2));
        String address = fields.group(3).trim();
        if (name.isEmpty() || regionName.isEmpty()) {
            return null;
        }

        Region region = regions.computeIfAbsent(regionName, n -> new Region(regions.size() + 1, n));
        return new SportObject(number, name, region, address, date);
    }

    private String normalizeRegion(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.trim();
        if (s.startsWith("г. ")) {
            s = s.substring(3).trim();
        }
        return s;
    }

    public Collection<Region> getRegions() { return regions.values(); }
    public int getSkipped() { return skipped; }
}