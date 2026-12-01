package uniaccounts.observer;

import java.util.ArrayList;
import java.util.List;
import uniaccounts.model.StudentAccount;
//  المدير الدي يحتفظ بكامل المراقبين ويرسل لهم الاحداث
/**
 * Patterns: Observer + Singleton.
 * Role: Subject (keeps the observers and notifies them). // الجهه التي تحتفظ بل المراقبين وتشعرهم بل لاحداث
 */
public class AccountEventManager {

    private static AccountEventManager instance;
    private final List<AccountObserver> observers = new ArrayList<>(); // قايمه تخزن المراقبين الثلاثه
 // شكل تخزين البيانات في لاقايمه الفعليه
    private AccountEventManager() { }

    public static AccountEventManager getInstance() {
        if (instance == null) {
            instance = new AccountEventManager();
        }
        return instance;
    }

    public void subscribe(AccountObserver o) {
        boolean alreadyRegistered = observers.stream() // اولري
                .anyMatch(existing -> existing.getClass().equals(o.getClass()));
        if (!alreadyRegistered) {
            observers.add(o);
        }
    }
    public void unsubscribe(AccountObserver o) { observers.remove(o); }

    public void publish(String event, StudentAccount account) { // ارسال حدث الي جميع المراقبين الموجودين في القايمه
        for (AccountObserver o : observers) {
            o.update(event, account);
        }
    }
}