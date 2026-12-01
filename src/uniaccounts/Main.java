package uniaccounts;

import uniaccounts.composite.AccountLeaf;
import uniaccounts.composite.UniversityNode;
import uniaccounts.decorator.StudentService;
import uniaccounts.facade.UniAccountsFacade;
import uniaccounts.model.StudentAccount;

/**
 * Client of all the patterns.
 * Work 1: Builder, Prototype, Singleton.
 * Work 2: State, Observer, Strategy, Composite, Adapter, Decorator, Facade.
 * The client only talks to the Facade. // العميل يتعامل فقط مع الواجهه الموحده
 */
public class Main {
    public static void main(String[] args) {
        // Facade: the single entry point of the system // هي نقطة الدخول الوحيده للنظام
        UniAccountsFacade app = new UniAccountsFacade();

        // Builder: template for an L3 Informatique cohort (not added to the repository)
        StudentAccount template = new StudentAccount.Builder(
                "TEMPLATE", "Template", "template@univ.dz")
                .phone("0556565656")
                .level("L3").major("Informatique")
                .course("POO").course("BD").course("Reseaux")
                .build();

        // Prototype: three students by cloning, only the identity changes
        StudentAccount a = template.cloneFor("101", "Amine Ben", "amine@univ.dz");
        StudentAccount b = template.cloneFor("102", "Sara Kaci", "sara@univ.dz");
        StudentAccount c = template.cloneFor("103", "Yacine Omar", "yacine@univ.dz");

        
        b.addCourse("IA");
        // عرض تجريبي يحافظ على الحسابات في قاعدة البيانات
        if (app.find("101") == null) app.createAccount(a);
        if (app.find("102") == null) app.createAccount(b);
        if (app.find("103") == null) app.createAccount(c);

        // State: activate Amine only if he is still waiting for activation.//  تفعيل حساب امين في حالة انه ينتظر التفعيل
        if ("PENDING".equals(app.find("101").getStatus())) {
            app.activate("101");
        }
        System.out.println("101 -> " + app.find("101").getStatus()
                + " | login=" + app.find("101").canLogin());
        System.out.println("102 -> " + app.find("102").getStatus());

        // State: a PENDING account cannot be suspended //  الحساب الدي حالته قيد لايمكن ايقافه مؤقت
        try {
            if ("PENDING".equals(app.find("102").getStatus())) {
                app.suspend("102");
            } else {
                System.out.println("State demo skipped: account 102 is already "
                        + app.find("102").getStatus());// يتم تجاوز الحاله لان حساب ساره هوكدا
            }
        } catch (IllegalStateException e) {
            System.out.println("State -> " + e.getMessage());
        }

        System.out.println(app.find("101"));
        System.out.println(app.find("102")); 
        System.out.println(app.find("103"));
        System.out.println(template);
        System.out.println("Count = " + app.count());

        // Strategy (through the Facade): two export formats // تنسيقين لتصدير
        System.out.println("--- Export CSV ---");
        System.out.println(app.export("csv"));
        System.out.println("--- Export JSON ---");
        System.out.println(app.export("json"));
// المسوول عن انشاء عقده في شجرة الجامعه
        // Composite: university tree (university > faculty > department > group > accounts)
        UniversityNode univ = new UniversityNode("Universite", "Univ Alger");
        UniversityNode faculty = new UniversityNode("Faculte", "Sciences");
        UniversityNode info = new UniversityNode("Departement", "Informatique");
        UniversityNode maths = new UniversityNode("Departement", "Mathematiques");
        UniversityNode g1 = new UniversityNode("Groupe", "L3-G1");
        UniversityNode g2 = new UniversityNode("Groupe", "L3-G2");

        g1.add(new AccountLeaf(app.find("101"))); // نسخه عن الكلاس الدي يمثل حساب الطالب داخل الهيكل الجامعي
        g1.add(new AccountLeaf(app.find("102"))); // ايضافة عنصر للعقده
        g2.add(new AccountLeaf(app.find("103")));

        info.add(g1);
        info.add(g2);
        faculty.add(info);
        faculty.add(maths);   // empty department
        univ.add(faculty);

        System.out.println("--- Composite: university tree ---");
        univ.print("");
        System.out.println("Faculte Sciences: " + faculty.countAccounts() + " compte(s)");
        System.out.println("Groupe L3-G1: " + g1.countAccounts() + " compte(s)");

        // Decorator (through the Facade): different combinations of services
        System.out.println("--- Decorator: services ---");
        StudentService s1 = app.withServices("101", "library");
        StudentService s2 = app.withServices("102", "library", "restaurant", "internet");
        StudentService s3 = app.withServices("103");
        for (StudentService s : new StudentService[] { s1, s2, s3 }) {
            System.out.println(s.getDescription() + " -> " + s.getCost() + " DA");
        }

        // Adapter (through the Facade): import the accounts of the old system
        System.out.println("--- Adapter: import from the old system ---");
        int imported = app.importFromLegacy();
        System.out.println("Importes = " + imported);
        System.out.println("Count apres import = " + app.count());

        // Observer + Singleton: dashboard and audit log
        app.printReport();
    }
}