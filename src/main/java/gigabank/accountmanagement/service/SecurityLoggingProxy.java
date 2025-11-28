package gigabank.accountmanagement.service;

import gigabank.accountmanagement.entity.BankAccount;
import gigabank.accountmanagement.entity.Transaction;

import java.math.BigDecimal;
import java.util.Random;

public class SecurityLoggingProxy {
    private final BankAccountService bankAccountService;
    private final Random random = new Random();

    public SecurityLoggingProxy(BankAccountService bankAccountService) {
        this.bankAccountService = bankAccountService;
    }

    public Transaction processCardPayment(BankAccount account, BigDecimal amount,
                                          String cardNumber, String merchantName) {
        System.out.println("Проверка доступа для выполнения операции...");
        if (random.nextBoolean()) {
            System.out.println("Доступ разрешён. Выполняем операцию...");
            return bankAccountService.processCardPayment(account, amount, cardNumber, merchantName);
        } else {
            System.out.println("Доступ запрещён. Операция отменена.");
            return null;
        }
    }
    public Transaction processBankTransfer(BankAccount account, BigDecimal amount,
                                          String bankName) {
        System.out.println("Проверка доступа для выполнения операции...");
        if (random.nextBoolean()) {
            System.out.println("Доступ разрешён. Выполняем операцию...");
            return bankAccountService.processBankTransfer(account, amount, bankName);
        } else {
            System.out.println("Доступ запрещён. Операция отменена.");
            return null;
        }
    }
    public Transaction processWalletPayment(BankAccount account, BigDecimal amount,
                                          String walletId) {
        System.out.println("Проверка доступа для выполнения операции...");
        if (random.nextBoolean()) {
            System.out.println("Доступ разрешён. Выполняем операцию...");
            return bankAccountService.processWalletPayment(account, amount, walletId);
        } else {
            System.out.println("Доступ запрещён. Операция отменена.");
            return null;
        }
    }
}
