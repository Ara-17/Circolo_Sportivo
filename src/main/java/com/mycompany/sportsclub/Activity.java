package com.mycompany.sportsclub;

import java.util.ArrayList;
import java.util.List;

public abstract class Activity {
    protected String name;
    protected String type;
    protected List<Member> participants;

    public Activity(String name, String type) {
        this.name = name;
        this.type = type;
        this.participants = new ArrayList<>();
    }

    // Ritorna true se aggiunto, false se già presente
    public boolean addParticipant(Member m) {
        if (!participants.contains(m)) {
            participants.add(m);
            return true;
        }
        return false;
    }

    // Ritorna true se rimosso, false se non era presente
    public boolean removeParticipant(Member m) {
        return participants.remove(m);
    }

    public List<Member> getParticipants() {
        return participants;
    }

    public String getName(){
        return this.name;
    }

    public String getDetails() {
        StringBuilder sb = new StringBuilder();
        sb.append(type).append(": ").append(name).append(" | Iscritti: ");
        if(participants.isEmpty()) sb.append("Nessuno");
        else for(Member m : participants) sb.append(m.getEmail()).append(", ");
        return sb.toString();
    }

    @Override
    public String toString() {
        return type + ": " + name;
    }
}

class Race extends Activity {
    public Race(String name) { super(name, "GARA"); }
}

class Course extends Activity {
    public Course(String name) { super(name, "CORSO"); }
}