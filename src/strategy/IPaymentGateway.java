package strategy;

public interface IPaymentGateway {
    boolean pay(double amount);
    boolean refund(double amount);
}
