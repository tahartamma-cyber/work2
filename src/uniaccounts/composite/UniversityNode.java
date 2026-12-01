package uniaccounts.composite;
//  يمثل العناصر الكبيره في هيكل الجامعه التي بداخلها عناصر اخرى
import java.util.ArrayList;
import java.util.List;
// node =  عنصر يحتوي تحته عناصر اخرى
/**
 * Pattern: Composite. // انشاء الهيكل الجامعي وتجميع العناصر التابعه له بختصار يبني شجرة الجامعه
 * Role: Composite (university, faculty, department or group: it contains other components).
 */
public class UniversityNode implements UniversityComponent {
    private final String type;
    private final String name;
    private final List<UniversityComponent> children = new ArrayList<>();

    public UniversityNode(String type, String name) {
        this.type = type;
        this.name = name;
    }

    public void add(UniversityComponent c) { children.add(c); } // اضافة عنصر للعقده
    public void remove(UniversityComponent c) { children.remove(c); }

    @Override
    public String getName() { return name; }

    // the node asks all its children and adds up the results
    @Override
    public int countAccounts() {
        int total = 0;
        for (UniversityComponent c : children) {
            total += c.countAccounts();
        }
        return total;
    }

    @Override
    public void print(String indent) {
        System.out.println(indent + "[" + type + "] " + name + " -> " + countAccounts() + " compte(s)");
        for (UniversityComponent c : children) {
            c.print(indent + "    ");
        }
    }
}