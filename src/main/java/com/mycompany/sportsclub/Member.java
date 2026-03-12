package com.mycompany.sportsclub;

public class Member extends Person {
    public Member(String name, String surname, String email, String password) {
        super(name, surname, email, password);
    }

    public boolean subscribe(Activity activity) {
        return activity.addParticipant(this);
    }

    public boolean unsubscribe(Activity activity) {
        return activity.removeParticipant(this);
    }
}

class Admin extends Member {
    public Admin(String name, String surname, String email, String password) {
        super(name, surname, email, password);
    }
}