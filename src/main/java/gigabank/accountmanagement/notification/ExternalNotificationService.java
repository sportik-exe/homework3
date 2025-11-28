package gigabank.accountmanagement.notification;

public class ExternalNotificationService {

    public void sendEmail(String email, String text) {
        System.out.println("Письмо отправлено " + email + "с текстом :" + text);
    }

    public void sendSms(String phone, String text) {
        System.out.println("SMS отправлено " + phone + "с текстом :" + text);
    }
}
