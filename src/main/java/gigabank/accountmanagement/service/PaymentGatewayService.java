package gigabank.accountmanagement.service;

public class PaymentGatewayService {

    private static PaymentGatewayService instance;

    private PaymentGatewayService() {
        System.out.println("Соединение с платёжным шлюзом установленно");
    }

    public static synchronized PaymentGatewayService getInstance() {
        if (instance == null) {
            instance = new PaymentGatewayService();
        }
        return instance;
    }

    public void charge(double amount) {
        System.out.println("Списано: " + amount);
    }

    public void refund(double amount) {
        System.out.println("Возвращено: " + amount);
    }
}
