package ru.urfu.sport.model;

public class RegionCount {
    private final String regionName;
    private final int count;

    public RegionCount(String regionName, int count) {
        this.regionName = regionName;
        this.count = count;
    }

    public String getRegionName() { return regionName; }
    public int getCount() { return count; }
}