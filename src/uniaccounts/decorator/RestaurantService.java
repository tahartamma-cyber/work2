package uniaccounts.decorator;

/** Pattern: Decorator. Role: ConcreteDecorator (adds the restaurant service). */
public class RestaurantService extends ServiceDecorator {
    public RestaurantService(StudentService wrapped) { super(wrapped); }

    @Override
    public String getDescription() { return wrapped.getDescription() + " + Restaurant"; }

    @Override
    public double getCost() { return wrapped.getCost() + 3000; }
}