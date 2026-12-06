package com.palancawilson.geskitinfo.data;

public class User {
    public final String id;
    public final String name;
    public final String email;
    public final String department;
    public final Role role;
    public String password;

    public enum Role { SOLICITANTE, TECNICO }

    public User(String id, String name, String email, String department, Role role) {
        this(id, name, email, department, role, "123456");
    }

    public User(String id, String name, String email, String department, Role role, String password) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.department = department;
        this.role = role;
        this.password = password;
    }
}
