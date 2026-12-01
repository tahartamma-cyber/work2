package uniaccounts.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import uniaccounts.state.AccountState;
import uniaccounts.state.PendingState;

/**
 * Student account.
 * Patterns: Builder (Product: built only through StudentAccount.Builder)
 *           Prototype (Prototype: cloneFor() copies a template and changes the identity)
 *           State (Context: the behaviour depends on the current AccountState).
 */
public class StudentAccount {
    private final String id;
    private final String fullName;
    private final String email;
    private final String phone;
    private final String level;
    private final String major;
    private final boolean scholarship;
    private final List<String> courses;

    // State: the current state of the account (a new account is PENDING) // يمثل الحاله الحاليه للحساب وانا اي حساب جديد يكون قيد الانتظار
    private AccountState state;

    // Builder: private constructor, so an account can only be created through the Builder
    private StudentAccount(Builder b) {
        this.id = b.id;
        this.fullName = b.fullName;
        this.email = b.email;
        this.phone = b.phone;
        this.level = b.level;
        this.major = b.major;
        this.scholarship = b.scholarship;
        this.courses = new ArrayList<>(b.courses);
        this.state = b.state;
    }

    public String getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getLevel() { return level; }
    public String getMajor() { return major; }
    public boolean isScholarship() { return scholarship; }
    public List<String> getCourses() { return Collections.unmodifiableList(courses); }

    public void addCourse(String course) { courses.add(course); }

    // State: the context delegates the behaviour to the current state
    public AccountState getState() { return state; }
    public void setState(AccountState state) { this.state = state; }
    public String getStatus() { return state.getName(); }
    public boolean canLogin() { return state.canLogin(); }
 
    public void activate() { state.activate(this); } // state  تخزن كاين الحاله
    public void suspend() { state.suspend(this); }
    public void close() { state.close(this); }

    // Prototype: copy the template and change only the identity (id, name, email)
    // The copy always starts PENDING (it is a brand new account).
    public StudentAccount cloneFor(String newId, String newFullName, String newEmail) {
        Builder b = new Builder(newId, newFullName, newEmail)
                .phone(this.phone)
                .level(this.level)
                .major(this.major)
                .scholarship(this.scholarship);
        // deep copy: courses are copied one by one into a new, independent list
        for (String c : this.courses) {
            b.course(c);
        }
        return b.build();
    }

    @Override
    public String toString() {
        return id + " | " + fullName + " | " + email
                + " | phone=" + phone
                + " | " + level + " | " + major
                + " | scholarship=" + scholarship + " | " + courses
                + " | " + state.getName();
    }

    // nested class
    public static class Builder {
        private final String id;
        private final String fullName;
        private final String email;
        private String phone = null;
        private String level = "L1";
        private String major;
        private boolean scholarship = false;
        private List<String> courses = new ArrayList<>();
        private AccountState state = new PendingState();

        public Builder(String id, String fullName, String email) {
            this.id = id;
            this.fullName = fullName;
            this.email = email;
        }

        public Builder phone(String phone) { this.phone = phone; return this; }
        public Builder level(String level) { this.level = level; return this; }
        public Builder major(String major) { this.major = major; return this; }
        public Builder scholarship(boolean s) { this.scholarship = s; return this; }
        public Builder course(String c) { this.courses.add(c); return this; }

        // used when rebuilding an account from the database
        public Builder status(String name) { this.state = AccountState.of(name); return this; }

        public StudentAccount build() {
            if (id == null || id.isBlank())
                throw new IllegalStateException("id obligatoire");
            if (fullName == null || fullName.isBlank())
                throw new IllegalStateException("fullName obligatoire");
            if (email == null || !email.contains("@"))
                throw new IllegalStateException("email invalide");
            if (!List.of("L1", "L2", "L3", "M1", "M2").contains(level))
                throw new IllegalStateException("level invalide");
            return new StudentAccount(this);
        }
    }
}