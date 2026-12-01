package uniaccounts.state;

import uniaccounts.model.StudentAccount;

/** Pattern: State. Role: ConcreteState (active account). */
public class ActiveState implements AccountState {
    public String getName() { return "ACTIVE"; }
    public boolean canLogin() { return true; }

    public void activate(StudentAccount a) {
        throw new IllegalStateException("Le compte est deja ACTIVE");
    }
    public void suspend(StudentAccount a) { a.setState(new SuspendedState()); }
    public void close(StudentAccount a) { a.setState(new ClosedState()); }
}