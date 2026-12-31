package com.schwarz097.kezoumod.model;

import java.util.Locale;

public class City {

    private final int id;
    private final String name;
    private final String country;
    private final String admin1;
    private final String chineseName;
    private final String chineseAdmin1;
    private final double latitude;
    private final double longitude;
    private final long population;

    public City(int id, String name, String country,
                String admin1, double latitude,
                double longitude, long population) {
        this(id, name, country, admin1, latitude, longitude, population, "", "");
    }

    public City(int id, String name, String country,
                String admin1, double latitude,
                double longitude, long population,
                String chineseName, String chineseAdmin1) {

        this.id = id;
        this.name = name;
        this.country = country;
        this.admin1 = admin1;
        this.latitude = latitude;
        this.longitude = longitude;
        this.population = population;
        this.chineseName = chineseName;
        this.chineseAdmin1 = chineseAdmin1;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCountry() {
        return country;
    }

    public String getAdmin1() {
        return admin1;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public long getPopulation() {
        return population;
    }

    public String getDisplayName(boolean english) {
        if (english) {
            return toString();
        }

        String cityName = chineseName.isEmpty() ? name : chineseName;
        String regionName = chineseAdmin1.isEmpty() ? admin1 : chineseAdmin1;
        String countryName = new Locale("", country)
                .getDisplayCountry(Locale.SIMPLIFIED_CHINESE);

        if (countryName.isEmpty()) {
            countryName = country;
        }

        return cityName
                + (regionName.isEmpty() || regionName.equals(cityName)
                ? "" : "，" + regionName)
                + (countryName.equals(cityName) ? "" : "（" + countryName + "）");
    }

    @Override
    public String toString() {
        return name
                + (admin1.isEmpty() ? "" : ", " + admin1)
                + " (" + country + ")";
    }
}
