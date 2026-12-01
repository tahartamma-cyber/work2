package uniaccounts.composite;
// نمط التركيب
//  يحدد الطريقه الموحده للتعامل مع مكونات الجامعه
/** Pattern: Composite. Role: Component (common interface of leaves and nodes). */
public interface UniversityComponent {
    String getName();
    int countAccounts();
    void print(String indent);
} 