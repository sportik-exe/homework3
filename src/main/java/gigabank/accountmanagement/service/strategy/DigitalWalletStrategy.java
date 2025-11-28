package gigabank.accountmanagement.service.strategy;

import gigabank.accountmanagement.entity.BankAccount;
import gigabank.accountmanagement.entity.Transaction;
import gigabank.accountmanagement.service.BankAccountService;

import java.math.BigDecimal;
import java.util.Map;

public class DigitalWalletStrategy implements PaymentStrategy{
    private final BankAccountService bankAccountService;

    public DigitalWalletStrategy(BankAccountService bankAccountService) {
        this.bankAccountService = bankAccountService;
    }

    @Override
    public void process(BankAccount account, BigDecimal amount, Map<String, String> details) {
        String walletId = details.get("walletId");

        Transaction transaction = bankAccountService.processWalletPayment(account, amount, walletId);
        account.getTransactions().add(transaction);
    }
}
