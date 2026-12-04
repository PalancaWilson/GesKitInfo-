package com.palancawilson.geskitinfo.data;

public class AppLocation {
    public final String name;
    public final String type; // "GPS" or "Wi-Fi"
    public final String details;
    public final String creator;

    public AppLocation(String name, String type, String details, String creator) {
        this.name = name;
        this.type = type;
        this.details = details;
        this.creator = creator;
    }
}
