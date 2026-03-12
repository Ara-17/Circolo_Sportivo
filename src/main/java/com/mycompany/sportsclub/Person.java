package com.mycompany.sportsclub;

import java.io.Serializable;

public abstract class Person implements Serializable {
    protected String name;
    protected String surname;
    protected String email;
    protected String password;

    public Person(String name, String surname, String email, String password) {
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.password = password;
    }

    // --- GETTERS AGGIUNTI PER RISOLVERE L'ERRORE ---
    public String getName() { return name; }
    public String getSurname() { return surname; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }

    @Override
    public String toString() {
        return name + " " + surname + " (" + email + ")";
    }
}