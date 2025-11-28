package gigabank.accountmanagement.notification;

import gigabank.accountmanagement.entity.User;

public interface NotificationService {
    void notify(User user, String message);
}
