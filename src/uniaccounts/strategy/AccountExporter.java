package uniaccounts.strategy;
 // هو يلي يحدد اي الطريقتان سنختر
import java.util.List;
import uniaccounts.model.StudentAccount;
 //  الملف المسوول عن استخدام طريقة التصدير المختاره
/** Pattern: Strategy. Role: Context (uses the strategy it was given). */
public class AccountExporter {
    private ExportStrategy strategy; // يحمل كاين من نوع 

    public AccountExporter(ExportStrategy strategy) { this.strategy = strategy; }

    public void setStrategy(ExportStrategy strategy) { this.strategy = strategy; }

    public String export(List<StudentAccount> accounts) {
        return strategy.export(accounts);
    }
} //  هو يلي من خلاله تختار طريقة التصدير