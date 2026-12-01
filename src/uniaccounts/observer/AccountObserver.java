package uniaccounts.observer;

import uniaccounts.model.StudentAccount;

/** Pattern: Observer. Role: Observer (interface). */ // واجهة المراقب
public interface AccountObserver {
    void update(String event, StudentAccount account);
}
