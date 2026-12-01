package uniaccounts.strategy;

import java.util.List;
import uniaccounts.model.StudentAccount;
// مسوول عن تنفيد عملية تصدير بيانات الطلبه بصيغة csv
/** Pattern: Strategy. Role: ConcreteStrategy (CSV format). */ //  هو التطبيق الفعلي لي احد طرق التصدير
public class CsvExport implements ExportStrategy { //  يطبق
    @Override // نعيد كتابة داله موجوده اصلا في الواجهه
    public String export(List<StudentAccount> accounts) {
        StringBuilder sb = new StringBuilder("id,name,level,status\n");
        for (StudentAccount a : accounts) {
            sb.append(a.getId()).append(",")
              .append(a.getFullName()).append(",")
              .append(a.getLevel()).append(",")
              .append(a.getStatus()).append("\n");
        }
        return sb.toString(); //  تحويل محتوى الكاين الي نص من نوع string
    }
}