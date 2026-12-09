package ru.urfu.sport.model;

import java.time.LocalDate;

public class SportObject {
    private final int number;
    private final String name;
    private final Region region;
    private final String address;
    private final LocalDate registrationDate; // может быть null

    public SportObject(int number, String name, Region region,
                       String address, LocalDate registrationDate) {
        this.number = number;
        this.name = name;
        this.region = region;
        this.address = address;
        this.registrationDate = registrationDate;
    }

    public int getNumber() { return number; }
    public String getName() { return name; }
    public Region getRegion() { return region; }
    public String getAddress() { return address; }
    public LocalDate getRegistrationDate() { return registrationDate; }

    @Override
    public String toString() {
        return "№" + number + " | " + name + " | " + region + " | " + registrationDate;
    }
}