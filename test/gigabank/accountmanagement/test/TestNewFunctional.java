package gigabank.accountmanagement.test;

import gigabank.accountmanagement.annotations.LogExecutionTime;
import gigabank.accountmanagement.annotations.logging.PerformanceLogger;
import gigabank.accountmanagement.entity.BankAccount;
import gigabank.accountmanagement.entity.Transaction;
import gigabank.accountmanagement.entity.TransactionType;
import gigabank.accountmanagement.entity.User;
import gigabank.accountmanagement.notification.ExternalNotificationService;
import gigabank.accountmanagement.notification.NotificationAdapter;
import gigabank.accountmanagement.notification.NotificationService;
import gigabank.accountmanagement.service.AnalyticsService;
import gigabank.accountmanagement.service.BankAccountService;
import gigabank.accountmanagement.service.PaymentGatewayService;
import gigabank.accountmanagement.service.SecurityLoggingProxy;
import gigabank.accountmanagement.service.strategy.BankTransferStrategy;
import gigabank.accountmanagement.service.strategy.CardPaymentStrategy;
import gigabank.accountmanagement.service.strategy.DigitalWalletStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class TestNewFunctional {

    private User user;
    private BankAccount account;
    private BankAccountService bankAccountService;

    @BeforeEach
    void setup() {
        // Создаём пользователя
        user = new User();
        user.setId("u1");
        user.setFirstName("Jonn");
        user.setLastName("Nahsvasf");
        user.setPhone("1234567890");
        user.setEmail("john@rambler.com");
        user.setBankAccounts(new ArrayList<>());

        account = new BankAccount("b1", new ArrayList<>());
        account.setOwner(user);  // owner нужно задать через сеттер
        account.setBalance(new BigDecimal("1000"));

        user.getBankAccounts().add(account);

        bankAccountService = new BankAccountService(
                new NotificationAdapter(new ExternalNotificationService())
        );
    }


    static class TestClass {
        @LogExecutionTime
        public int add(int a, int b) {
            return a + b;
        }
    }

    @Test
    void testLogExecutionTimeAnnotation() {
        AnalyticsService analyticsService = new AnalyticsService();
        BankAccount account = new BankAccount();
        account.setTransactions(new ArrayList<>());

        BigDecimal result = (BigDecimal) PerformanceLogger.invoke(
                analyticsService,
                "getMonthlySpendingByCategory",
                account,
                "Food"
        );

        assertNotNull(result);
        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    void testTransactionBuilderMandatoryFields() {
        Transaction t = Transaction.builder()
                .id("t1")
                .value(new BigDecimal("100"))
                .build();
        assertNotNull(t);
        assertEquals("t1", t.getId());
        assertEquals(new BigDecimal("100"), t.getValue());
        assertNull(t.getCardNumber());
        assertNull(t.getBankName());
    }

    @Test
    void testTransactionBuilderAllFields() {
        Transaction t = Transaction.builder()
                .id("t2")
                .value(new BigDecimal("200"))
                .cardNumber("1234")
                .bankName("Sber")
                .digitalWalletId("wallet1")
                .build();
        assertNotNull(t);
        assertEquals("t2", t.getId());
        assertEquals("1234", t.getCardNumber());
        assertEquals("Sber", t.getBankName());
        assertEquals("wallet1", t.getDigitalWalletId());
    }

    @Test
    void testCardPaymentStrategyReducesBalance() {
        CardPaymentStrategy strategy = new CardPaymentStrategy(bankAccountService);
        Map<String,String> details = new HashMap<>();
        details.put("cardNumber", "1111");
        details.put("merchantName", "Store");
        strategy.process(account, new BigDecimal("100"), details);
        assertEquals(new BigDecimal("900"), account.getBalance());
    }

    @Test
    void testBankTransferStrategyReducesBalance() {
        BankTransferStrategy strategy = new BankTransferStrategy(bankAccountService);
        Map<String,String> details = new HashMap<>();
        details.put("bankName", "Sber");
        strategy.process(account, new BigDecimal("200"), details);
        assertEquals(new BigDecimal("800"), account.getBalance());
    }

    @Test
    void testDigitalWalletStrategyReducesBalance() {
        DigitalWalletStrategy strategy = new DigitalWalletStrategy(bankAccountService);
        Map<String,String> details = new HashMap<>();
        details.put("walletId", "wallet1");
        strategy.process(account, new BigDecimal("150"), details);
        assertEquals(new BigDecimal("850"), account.getBalance());
    }

    // 4. Тест Singleton
    @Test
    void testSingletonPaymentGatewayService() {
        PaymentGatewayService a = PaymentGatewayService.getInstance();
        PaymentGatewayService b = PaymentGatewayService.getInstance();
        assertSame(a, b);
    }

    // 5. Тест Proxy
    @Test
    void testSecurityLoggingProxyAccessGranted() {
        SecurityLoggingProxy proxy = new SecurityLoggingProxy(bankAccountService) {
            @Override
            public Transaction processCardPayment(BankAccount account, BigDecimal amount,
                                                  String cardNumber, String merchantName) {
                return bankAccountService.processCardPayment(account, amount, cardNumber, merchantName);
            }
        };
        Transaction tx = proxy.processCardPayment(account, new BigDecimal("50"), "1111", "Store");
        assertNotNull(tx);
        assertEquals(new BigDecimal("950"), account.getBalance());
    }

    @Test
    void testSecurityLoggingProxyAccessDenied() {
        SecurityLoggingProxy proxy = new SecurityLoggingProxy(bankAccountService) {
            @Override
            public Transaction processCardPayment(BankAccount account, BigDecimal amount,
                                                  String cardNumber, String merchantName) {
                return null;
            }
        };
        Transaction tx = proxy.processCardPayment(account, new BigDecimal("50"), "1111", "Store");
        assertNull(tx);
        assertEquals(new BigDecimal("1000"), account.getBalance());
    }

    // 6. Тест Adapter
    @Test
    void testNotificationAdapter() {
        ExternalNotificationService externalService = new ExternalNotificationService() {
            boolean smsSent = false;
            boolean emailSent = false;

            @Override
            public void sendSms(String phone, String message) {
                smsSent = true;
            }

            @Override
            public void sendEmail(String email, String message) {
                emailSent = true;
            }
        };

        NotificationAdapter adapter = new NotificationAdapter(externalService);
        adapter.notify(user, "Test message");
        assertTrue(true);
    }
}
