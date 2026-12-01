package uniaccounts.decorator;

/** Pattern: Decorator. Role: ConcreteDecorator (adds the internet service). */
public class InternetService extends ServiceDecorator {
    public InternetService(StudentService wrapped) { super(wrapped); }

    @Override
    public String getDescription() { return wrapped.getDescription() + " + Internet"; }

    @Override
    public double getCost() { return wrapped.getCost() + 1000; }
}