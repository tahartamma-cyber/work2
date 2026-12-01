package uniaccounts.observer;

import uniaccounts.model.StudentAccount;
import uniaccounts.util.AuditLogger;
 // تسجيل العمليات التي تحصل في النظام في سجل التدقيق
/** Pattern: Observer. Role: ConcreteObserver (writes in the audit log). */
public class AuditObserver implements AccountObserver {
    @Override
    public void update(String event, StudentAccount account) {
        AuditLogger.getInstance().log(event + " account " + account.getId());
    }
}