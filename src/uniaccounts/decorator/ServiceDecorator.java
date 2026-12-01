package uniaccounts.decorator;
// يسمح بتغليف خدمة الطالب واضافة خدمات فوقها
/** Pattern: Decorator. Role: Decorator (wraps another StudentService). */ //  يقوم بتغليف خدمت طالب اخر
public abstract class ServiceDecorator implements StudentService { //لايمكن تكوين  نسخه من هدا الكلاس
    protected final StudentService wrapped;// يخزن خدمه نريد اضافة خدمه فوقها

    public ServiceDecorator(StudentService wrapped) { this.wrapped = wrapped; }

    @Override
    public String getDescription() { return wrapped.getDescription(); }

    @Override
    public double getCost() { return wrapped.getCost(); }
} //  قالب للكلاسات التي ترث منه