package uniaccounts.state;

import uniaccounts.model.StudentAccount;

/** Pattern: State. Role: ConcreteState (closed account, final state). */
public class ClosedState implements AccountState {
    public String getName() { return "CLOSED"; }
    public boolean canLogin() { return false; }

    public void activate(StudentAccount a) {
        throw new IllegalStateException("Compte CLOSED: aucune operation possible");
    }
    public void suspend(StudentAccount a) {
        throw new IllegalStateException("Compte CLOSED: aucune operation possible");
    }
    public void close(StudentAccount a) {
        throw new IllegalStateException("Le compte est deja CLOSED");
    }
}