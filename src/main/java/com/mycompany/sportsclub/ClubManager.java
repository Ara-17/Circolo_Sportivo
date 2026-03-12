package com.mycompany.sportsclub;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class ClubManager {
    private List<Person> users;
    private List<Activity> activities;
    private StringBuilder logBuffer;
    private Person currentUser;

    // Regex per validare formato email
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

    public ClubManager() {
        this.users = new ArrayList<>();
        this.activities = new ArrayList<>();
        this.logBuffer = new StringBuilder();

        // BOOTSTRAP: Admin predefinito
        Admin admin = new Admin("Mario", "Rossi", "admin@club.it", "admin123");
        users.add(admin);

        // Attività di esempio
        activities.add(new Race("Maratona Invernale"));
        activities.add(new Course("Corso Nuoto"));
    }

    // --- REGISTRAZIONE ROBUSTA ---
    public String registerPerson(String name, String surname, String email, String password) {
        // Controllo campi vuoti
        if (name.isEmpty() || surname.isEmpty() || email.isEmpty() || password.isEmpty()) {
            return "Errore: Tutti i campi sono obbligatori.";
        }
        // Controllo formato email
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            return "Errore: Formato email non valido.";
        }
        // Controllo lunghezza password
        if (password.length() < 4) {
            return "Errore: La password deve essere di almeno 4 caratteri.";
        }
        // Controllo unicità email (evita doppi account)
        for (Person p : users) {
            if (p.getEmail().equalsIgnoreCase(email)) {
                return "Errore: Email già registrata nel sistema.";
            }
        }

        Member newMember = new Member(name, surname, email, password);
        addPerson(newMember);
        return "Successo";
    }

    public Person login(String email, String password) {
        for (Person p : users) {
            if (p.getEmail().equalsIgnoreCase(email) && p.getPassword().equals(password)) {
                currentUser = p;
                return p;
            }
        }
        return null;
    }

    public void logout() { currentUser = null; }
    public Person getCurrentUser() { return currentUser; }
    public List<Activity> getActivities() { return activities; }
    public List<Person> getUsers() { return users; }

    public void addPerson(Person p) {
        users.add(p);
        log("REGISTRAZIONE: Nuova persona aggiunta -> " + p);
    }

    public void removeActivity(Activity a) {
        if(currentUser instanceof Admin) {
            activities.remove(a);
            log("ADMIN: Rimossa attività " + a.getName());
        }
    }

    public void addActivity(Activity a) {
        activities.add(a);
        log("ADMIN: Aggiunta nuova attività -> " + a);
    }

    // --- ISCRIZIONE / DISISCRIZIONE ---

    public String subscribeUserToActivity(Member m, Activity a) {
        boolean success = m.subscribe(a);
        if (success) {
            log("ISCRIZIONE: " + m.getName() + " si è iscritto a " + a.getName());
            return "Iscrizione avvenuta con successo!";
        } else {
            return "Attenzione: Utente già iscritto a questa attività.";
        }
    }

    public String unsubscribeUserFromActivity(Member m, Activity a) {
        boolean success = m.unsubscribe(a);
        if (success) {
            log("DISISCRIZIONE: " + m.getName() + " ha lasciato " + a.getName());
            return "Disiscrizione completata.";
        } else {
            return "Attenzione: Utente non era iscritto a questa attività.";
        }
    }

    // --- LOGGING ---
    private void log(String message) {
        System.out.println(message);
        logBuffer.append(message).append("\n");
        saveLogToFile();
    }

    private void saveLogToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("simulazione.txt", true))) {
            writer.write(logBuffer.toString());
            logBuffer.setLength(0);
        } catch (IOException e) {
            System.err.println("Errore scrittura file: " + e.getMessage());
        }
    }

    public String runAutoDemo() {
        StringBuilder sb = new StringBuilder();
        sb.append("--- AVVIO DEMO AUTOMATICA ---\n");

        Member demoUser = new Member("Demo", "User", "demo@test.it", "pass");
        addPerson(demoUser);
        sb.append("Creato utente demo.\n");

        Activity act = activities.get(0);
        String resSub = subscribeUserToActivity(demoUser, act);
        sb.append("Tentativo iscrizione: ").append(resSub).append("\n");

        // Riprova iscrizione per testare il controllo duplicati
        String resSub2 = subscribeUserToActivity(demoUser, act);
        sb.append("Tentativo doppia iscrizione: ").append(resSub2).append("\n");

        String resUnsub = unsubscribeUserFromActivity(demoUser, act);
        sb.append("Tentativo disiscrizione: ").append(resUnsub).append("\n");

        sb.append("Demo completata.\n");
        return sb.toString();
    }
}