package com.pos.models;

public abstract class Person {
    protected String nama;

    public Person() {}

    public Person(String nama) {
        this.nama = nama;
    }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    
    // Abstract method to demonstrate polymorphism
    public abstract String getRoleName();
}
