package uniaccounts.adapter;
// يمثل محول  الدي ياخد بيانات الطلبه القدامه ويحولها الي كاينات يفهمها نظامنا الجديد
import java.util.ArrayList;
import java.util.List;
import uniaccounts.legacy.LegacyStudentSystem;
import uniaccounts.model.StudentAccount;

/**
 * Pattern: Adapter.
 * Role: Adapter (converts the text lines of the old system into StudentAccount objects).
 * Adaptee: LegacyStudentSystem (not modified).
 */
public class LegacyAccountAdapter implements AccountSource {

    private final LegacyStudentSystem legacy;

    public LegacyAccountAdapter(LegacyStudentSystem legacy) {
        this.legacy = legacy;
    }

    @Override
    public List<StudentAccount> loadAccounts() {
        List<StudentAccount> result = new ArrayList<>();
        for (String line : legacy.fetchRecords()) {
            try {
                result.add(convert(line));
            } catch (IllegalStateException | ArrayIndexOutOfBoundsException e) {
                System.out.println("Adapter -> ligne ignoree (" + e.getMessage() + "): " + line);
            }
        }
        return result;
    }

    // line format: ID;LASTNAME;FIRSTNAME;EMAIL;LEVEL
    private StudentAccount convert(String line) { // دالة التحويل
        String[] p = line.split(";");
        String id = p[0].trim();
        String lastName = p[1].trim();
        String firstName = p[2].trim();
        String email = p[3].replaceAll("\\s+", ""); // removes the spaces inside the email
        String level = p[4].trim();

        return new StudentAccount.Builder(id, firstName + " " + lastName, email)
                .level(level)
                .build();
    }
}