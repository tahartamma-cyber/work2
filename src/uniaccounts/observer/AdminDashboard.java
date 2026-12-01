package uniaccounts.observer;

import java.util.LinkedHashMap;
import java.util.Map;
import uniaccounts.model.StudentAccount;

/** Pattern: Observer. Role: ConcreteObserver (counts the events by type). */ // مهمته حساب عدد الاحداث
public class AdminDashboard implements AccountObserver {
    private final Map<String, Integer> counts = new LinkedHashMap<>();

    @Override
    public void update(String event, StudentAccount account) {
        counts.merge(event, 1, Integer::sum);
    }

    public void print() { // عرض الاحصايات
        System.out.println("--- Admin Dashboard ---");
        for (Map.Entry<String, Integer> e : counts.entrySet()) { // تجلب جميع الاجواز الموجودين في الخريطه
            System.out.println(e.getKey() + ": " + e.getValue());
        }
    }
}