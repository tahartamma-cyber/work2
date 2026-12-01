package uniaccounts.state;

import uniaccounts.model.StudentAccount;

/**
 * Pattern: State.
 * Role: State (the interface shared by all the states).
 */
public interface AccountState {
    String getName();
    boolean canLogin();
    void activate(StudentAccount account);
    void suspend(StudentAccount account);
    void close(StudentAccount account);

    // rebuilds a state from its name (used when loading from the database)
    static AccountState of(String name) {
        switch (name) {
            case "ACTIVE":    return new ActiveState();
            case "SUSPENDED": return new SuspendedState();
            case "CLOSED":    return new ClosedState();
            default:          return new PendingState();
        }
    }
}