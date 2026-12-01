package uniaccounts.state;

import uniaccounts.model.StudentAccount;

/** Pattern: State. Role: ConcreteState (new account, waiting for activation). */
public class PendingState implements AccountState {
    public String getName() { return "PENDING"; }
    public boolean canLogin() { return false; }

    public void activate(StudentAccount a) { a.setState(new ActiveState()); }
    public void suspend(StudentAccount a) {
        throw new IllegalStateException("Impossible de suspendre un compte PENDING");
    }
    public void close(StudentAccount a) { a.setState(new ClosedState()); }
}