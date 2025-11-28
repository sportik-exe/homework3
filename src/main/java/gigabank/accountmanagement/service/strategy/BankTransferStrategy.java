package gigabank.accountmanagement.service.strategy;

import gigabank.accountmanagement.entity.BankAccount;
import gigabank.accountmanagement.entity.Transaction;
import gigabank.accountmanagement.service.BankAccountService;

import java.math.BigDecimal;
import java.util.Map;

public class BankTransferStrategy implements PaymentStrategy{

    private final BankAccountService bankAccountService;

    public BankTransferStrategy(BankAccountService bankAccountService) {
        this.bankAccountService = bankAccountService;
    }

    @Override
    public void process(BankAccount account, BigDecimal amount, Map<String, String> details) {
        String bankName = details.get("bankName");

        Transaction transaction = bankAccountService.processBankTransfer(account, amount, bankName);
        account.getTransactions().add(transaction);
    }
}
