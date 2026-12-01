package uniaccounts.facade;
//  الواجهه الموحده للنظام
import uniaccounts.adapter.AccountSource;
import uniaccounts.adapter.LegacyAccountAdapter;
import uniaccounts.decorator.BasicService;
import uniaccounts.decorator.InternetService;
import uniaccounts.decorator.LibraryService;
import uniaccounts.decorator.RestaurantService;
import uniaccounts.decorator.StudentService;
import uniaccounts.legacy.LegacyStudentSystem;
import uniaccounts.model.StudentAccount;
import uniaccounts.observer.AccountEventManager;
import uniaccounts.observer.AdminDashboard;
import uniaccounts.observer.AuditObserver;
import uniaccounts.observer.EmailNotifier;
import uniaccounts.repository.AccountRepository;
import uniaccounts.strategy.AccountExporter;
import uniaccounts.strategy.CsvExport;
import uniaccounts.strategy.JsonExport;
import uniaccounts.util.AuditLogger;
//  يمثل نقطة دخول النظام ويخفي التعامل المباشر مع المكونات الداخليه
/**
 * Pattern: Facade.
 * Role: Facade (one simple entry point that hides the repository, the observers,
 * the exporter, the adapter and the decorators from the client).
 */
public class UniAccountsFacade {

    private final AccountRepository repo = AccountRepository.getInstance();
    private final AdminDashboard dashboard = new AdminDashboard();
    private final AccountExporter exporter = new AccountExporter(new CsvExport());

    // Registers the three observers without deleting persistent database data.
    public UniAccountsFacade() {
        AccountEventManager events = AccountEventManager.getInstance();// مدير الاحداث الدي يخزن المراقبين ويرسل لهم الاحداث
        events.subscribe(new AuditObserver());
        events.subscribe(new EmailNotifier());
        events.subscribe(dashboard);
    }

    private StudentAccount requireAccount(String id) { // تبحث عن حساب طالب موجود ولالا
        StudentAccount account = repo.findById(id);
        if (account == null) {
            throw new IllegalArgumentException("Compte introuvable: " + id);
        }
        return account;
    }

    public void createAccount(StudentAccount account) { //  انشاء حساب طالب جديد
        repo.add(account);
    }

    public StudentAccount find(String id) { // البحث عن حساب طالب موجود ولالا
        return repo.findById(id);
    }

    public int count() {//  كم حساب موجود في النظام
        return repo.count();
    }
//  يتم تطبيق الانتقالات بين الحالات ثم حفظ الحاله الجديده
    // State: the transition is applied and the new status is saved
    public void activate(String id) {
        StudentAccount a = requireAccount(id);
        a.activate();
        repo.updateStatus(a);
    }

    public void suspend(String id) {
        StudentAccount a = requireAccount(id);
        a.suspend();
        repo.updateStatus(a);
    }

    public void close(String id) {
        StudentAccount a = requireAccount(id);
        a.close();
        repo.updateStatus(a);
    }

    // Strategy: "csv" or "json"
    public String export(String format) {
        if (format.equalsIgnoreCase("json")) {
            exporter.setStrategy(new JsonExport());
        } else {
            exporter.setStrategy(new CsvExport());
        }
        return exporter.export(repo.findAll());
    }

    // Adapter: imports the old accounts, returns how many were imported
    public int importFromLegacy() {
        AccountSource source = new LegacyAccountAdapter(new LegacyStudentSystem());
        int imported = 0;
        for (StudentAccount old : source.loadAccounts()) {
            try {
                repo.add(old, "IMPORTED");
                imported++;
            } catch (IllegalStateException e) {
                System.out.println("Import -> " + e.getMessage());
            }
        }
        return imported;
    }

    // Decorator: services = "library", "restaurant", "internet" (any combination)
    public StudentService withServices(String id, String... services) {
        StudentService s = new BasicService(requireAccount(id));
        for (String name : services) {
            switch (name.toLowerCase()) {// التحويل الي حروف صغيره
                case "library"    -> s = new LibraryService(s);
                case "restaurant" -> s = new RestaurantService(s);
                case "internet"   -> s = new InternetService(s);
                default -> throw new IllegalArgumentException("Service inconnu: " + name);
            }
        }
        return s; // كاين مغلف
    }

    // Observer + Singleton: dashboard and audit log
    public void printReport() {
        dashboard.print();
        AuditLogger.getInstance().printAll();
    }
}