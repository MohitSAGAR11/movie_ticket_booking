package strategy;

public class WalletGateway implements IPaymentGateway {
    @Override
    public boolean pay(double amount) {
        return true;
    }

    @Override
    public boolean refund(double amount) {
        return true;
    }
}
