package uniaccounts.state;

import uniaccounts.model.StudentAccount;

/** Pattern: State. Role: ConcreteState (suspended account, no login). */
public class SuspendedState implements AccountState {
    public String getName() { return "SUSPENDED"; }
    public boolean canLogin() { return false; }

    public void activate(StudentAccount a) { a.setState(new ActiveState()); }
    public void suspend(StudentAccount a) {
        throw new IllegalStateException("Le compte est deja SUSPENDED");
    }
    public void close(StudentAccount a) { a.setState(new ClosedState()); }
}