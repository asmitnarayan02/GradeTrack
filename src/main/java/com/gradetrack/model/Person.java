package com.gradetrack.model;

public abstract class Person {
    private String name;

    protected Person(String name) {
        setName(name);
    }

    public String getName() { return name; }
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Name is required");
        this.name = name.trim();
    }

    public abstract String getSummary();
}
