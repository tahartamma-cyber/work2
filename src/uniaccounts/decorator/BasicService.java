package uniaccounts.decorator;
// يمثل الخدمات التي يمكن تقديمها للطالب
import uniaccounts.model.StudentAccount;
// يمثل حساب الطالب دون اي ايضافه
// الخدمه الاساسيه للطالب
/** Pattern: Decorator. Role: ConcreteComponent (the basic student account, no extra service). */
public class BasicService implements StudentService {
    private final StudentAccount account;

    public BasicService(StudentAccount account) { this.account = account; }

    @Override
    public String getDescription() { return account.getId() + " " + account.getFullName(); }

    @Override
    public double getCost() { return 0; } //  الخدمات الاساسيه ليس لها تكلفه
}