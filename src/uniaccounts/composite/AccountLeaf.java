package uniaccounts.composite;
//  يمثل حساب طالب واحد داخل الهيكل الجامعي
import uniaccounts.model.StudentAccount;

/** Pattern: Composite. Role: Leaf (one student account, it has no children). */
public class AccountLeaf implements UniversityComponent {
    private final StudentAccount account;

    public AccountLeaf(StudentAccount account) { this.account = account; }

    @Override
    public String getName() { return account.getFullName(); }

    @Override
    public int countAccounts() { return 1; }

    @Override
    public void print(String indent) { //  المسافه التي نظيفها حتى يضهر الحساب في مكانه الصحيح
        System.out.println(indent + "- " + account.getId() + " " + account.getFullName()
                + " (" + account.getStatus() + ")");
    }
}