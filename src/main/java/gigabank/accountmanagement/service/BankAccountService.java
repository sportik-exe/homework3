package gigabank.accountmanagement.service;

import gigabank.accountmanagement.entity.BankAccount;
import gigabank.accountmanagement.entity.Transaction;
import gigabank.accountmanagement.entity.User;
import gigabank.accountmanagement.notification.NotificationService;
import gigabank.accountmanagement.service.strategy.PaymentStrategy;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Сервис отвечает за управление счетами, включая создание, удаление и пополнение
 */
public class BankAccountService {

    private final NotificationService notificationService;
    private Map<User, List<BankAccount>> userAccounts;

    public BankAccountService(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public Transaction processCardPayment(BankAccount account, BigDecimal amount, String cardNumber, String merchantName) {
        Transaction transaction = Transaction.builder()
                .bankAccount(account)
                .value(amount)
                .cardNumber(cardNumber)
                .merchantName(merchantName)
                .build();

        account.setBalance(account.getBalance().subtract(amount));

        notificationService.notify(account.getOwner(), "Оплата картой на сумму: " + amount);
        return transaction;
    }

    public Transaction processBankTransfer(BankAccount account, BigDecimal amount, String bankName) {
        Transaction transaction = Transaction.builder()
                .bankAccount(account)
                .value(amount)
                .bankName(bankName)
                .build();

        account.setBalance(account.getBalance().subtract(amount));

        notificationService.notify(account.getOwner(), "Банковский перевод на сумму: " + amount);
        return transaction;
    }

    public Transaction processWalletPayment(BankAccount account, BigDecimal amount, String walletId) {
        Transaction transaction = Transaction.builder()
                .bankAccount(account)
                .value(amount)
                .digitalWalletId(walletId)
                .build();

        account.setBalance(account.getBalance().subtract(amount));

        notificationService.notify(account.getOwner(), "Оплата через кошелёк на сумму: " + amount);
        return transaction;
    }

    public void processPayment(BankAccount account, BigDecimal amount,
                               PaymentStrategy strategy,
                               Map<String,String> details) {
        strategy.process(account, amount, details);
    }
}
