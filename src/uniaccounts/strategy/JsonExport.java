package uniaccounts.strategy;

import java.util.List;
import uniaccounts.model.StudentAccount;

/** Pattern: Strategy. Role: ConcreteStrategy (JSON format). */
public class JsonExport implements ExportStrategy {
    @Override
    public String export(List<StudentAccount> accounts) {
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < accounts.size(); i++) {
            StudentAccount a = accounts.get(i);
            sb.append("  {\"id\": \"").append(a.getId())
              .append("\", \"name\": \"").append(a.getFullName().replace("\"", "\\\""))
              .append("\", \"level\": \"").append(a.getLevel())
              .append("\", \"status\": \"").append(a.getStatus())
              .append("\"}");
            if (i < accounts.size() - 1) sb.append(","); // اذ لم نكن عند اول طالب ظيف , للطالي يلي قبله
            sb.append("\n");
        }
        sb.append("]");
        return sb.toString();
    }
}