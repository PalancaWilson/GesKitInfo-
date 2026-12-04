package com.palancawilson.geskitinfo.data;

public class Equipment {
    public final String code;
    public final String name;
    public final String type;
    public final String brand;
    public final String condition;
    public final String notes;

    public Equipment(String code, String name, String type, String brand, String condition, String notes) {
        this.code = code;
        this.name = name;
        this.type = type;
        this.brand = brand;
        this.condition = condition;
        this.notes = notes;
    }
}
