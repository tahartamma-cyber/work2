package uniaccounts;

import uniaccounts.model.StudentAccount;
import uniaccounts.observer.AccountEventManager;
import uniaccounts.observer.AuditObserver;
import uniaccounts.repository.AccountRepository;
import uniaccounts.util.AuditLogger;

/**
 * Demo for the report screenshots: shows that invalid data is rejected.
 * Run it with: java -cp "out;lib\mysql-connector-j-26.10.0.jar" uniaccounts.ValidationDemo
 */
public class ValidationDemo {

    public static void main(String[] args) {
        AccountRepository repo = AccountRepository.getInstance();
        repo.deleteAll();
        AuditLogger.getInstance().clear();

        // Observer: the audit observer writes the events in the audit log
        AccountEventManager.getInstance().subscribe(new AuditObserver());

        // 1) Builder rejects an email without "@"
        try {
            new StudentAccount.Builder("201", "Test One", "test.univ.dz").build();
        } catch (IllegalStateException e) {
            System.out.println("Builder  -> " + e.getMessage());
        }

        // 2) Builder rejects an unknown level
        try {
            new StudentAccount.Builder("202", "Test Two", "two@univ.dz").level("L9").build();
        } catch (IllegalStateException e) {
            System.out.println("Builder  -> " + e.getMessage());
        }

        // 3) Singleton repository rejects a duplicate id
        StudentAccount first = new StudentAccount.Builder("101", "Amine Ben", "amine@univ.dz").build();
        StudentAccount dup = new StudentAccount.Builder("101", "Other Student", "other@univ.dz").build();
        repo.add(first);
        try {
            repo.add(dup);
        } catch (IllegalStateException e) {
            System.out.println("Singleton -> " + e.getMessage());
        }

        // 4) State rejects an illegal transition (PENDING cannot be suspended)
        try {
            first.suspend();
        } catch (IllegalStateException e) {
            System.out.println("State    -> " + e.getMessage());
        }

        AuditLogger.getInstance().printAll();
    }
}