package gigabank.accountmanagement.service.strategy;

import gigabank.accountmanagement.entity.BankAccount;
import gigabank.accountmanagement.entity.Transaction;
import gigabank.accountmanagement.service.BankAccountService;

import java.math.BigDecimal;
import java.util.Map;

public class CardPaymentStrategy implements PaymentStrategy {

    private final BankAccountService bankAccountService;

    public CardPaymentStrategy(BankAccountService bankAccountService) {
        this.bankAccountService = bankAccountService;
    }

    @Override
    public void process(BankAccount account, BigDecimal amount, Map<String, String> details) {

        String cardNumber = details.get("cardNumber");
        String merchantName = details.get("merchantName");

        Transaction transaction = bankAccountService.processCardPayment(account, amount, cardNumber, merchantName);
        account.getTransactions().add(transaction);
    }
}
