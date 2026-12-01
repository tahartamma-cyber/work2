package uniaccounts.decorator;
//  يحدد شكل الخدمه و المكون الاساسي
/** Pattern: Decorator. Role: Component (common interface of the account and its services). */
public interface StudentService {
    String getDescription();// احضار وصف الخدمه
    double getCost();// تكلفة الخدمه
} //  اي خدمه في النظام لازم توفر القواعد 