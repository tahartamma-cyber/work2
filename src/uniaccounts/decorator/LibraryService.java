package uniaccounts.decorator;
// يضيف خدمة المكتبه
/** Pattern: Decorator. Role: ConcreteDecorator (adds the library service). */
public class LibraryService extends ServiceDecorator {
    public LibraryService(StudentService wrapped) { super(wrapped); } //  استدعاء الباني الخاص بل الكلاص الاب ويمررله خدمه

    @Override
    public String getDescription() { return wrapped.getDescription() + " + Bibliotheque"; }

    @Override
    public double getCost() { return wrapped.getCost() + 500; }
}