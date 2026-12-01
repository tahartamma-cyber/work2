package uniaccounts.observer;

import uniaccounts.model.StudentAccount; 

/** Pattern: Observer. Role: ConcreteObserver (prints an email to the student). */ //  وضيفته طباعة اشعار للطالب
public class EmailNotifier implements AccountObserver {
    @Override
    public void update(String event, StudentAccount account) {
        System.out.println("[EMAIL] To: " + account.getEmail()
                + " | Your account " + account.getId() + " is now: " + event);
    }
}