package uniaccounts.strategy;
 // هي انا النظام يقدر ينفد نفس المهمه بطرق مختلفه
import java.util.List;
import uniaccounts.model.StudentAccount;
//  هي واجهه تحدد القاعده التي يجب ان تتبعها كل طريقه
/** Pattern: Strategy. Role: Strategy (interface of all the export formats). */
public interface ExportStrategy {
    String export(List<StudentAccount> accounts);
}