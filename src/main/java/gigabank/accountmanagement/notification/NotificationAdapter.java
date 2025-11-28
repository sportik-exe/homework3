package gigabank.accountmanagement.notification;

import gigabank.accountmanagement.entity.User;

public class NotificationAdapter implements NotificationService {

    private final ExternalNotificationService externalService;

    public NotificationAdapter(ExternalNotificationService externalService) {
        this.externalService = externalService;
    }

    @Override
    public void notify(User user, String message) {
        String phone = user.getPhone();
        String email = user.getEmail();

        externalService.sendEmail(email, message);
        externalService.sendSms(phone, message);
    }
}
