package pro.sky.telegrambot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import pro.sky.telegrambot.model.NotificationTask;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Класс, отвечающий за запуск периодической задачи по проверке и отправке запланированных уведомлений.
 */
@Configuration
@EnableScheduling
public class NotificationScheduler {

    private final NotificationService notificationService;

    private Logger logger = LoggerFactory.getLogger(NotificationScheduler.class);

    @Autowired
    public NotificationScheduler(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
     * Метод, запускаемый проверку поиска уведомлений каждую минуту с 0 секунды и отправляет найденные.
     */
    @Scheduled(cron = "0 * * * * *")
    public void checkAndSendNotifications() {
        LocalDateTime now = LocalDateTime.now(ZoneId.systemDefault());
        LocalDateTime startOfMinute = now.truncatedTo(ChronoUnit.MINUTES);
        LocalDateTime endOfMinute = startOfMinute.plusMinutes(1);

        List<NotificationTask> tasks = notificationService.getNotificationsTasksBetween(startOfMinute, endOfMinute);

        for (NotificationTask task : tasks) {
            processingNotification(task);
        }
    }

    /**
     * @param task
     * Внутренний метод для обработки и отправки одного уведомления.
     */
    private void processingNotification(NotificationTask task) {
        try {
            if (LocalDateTime.now().isBefore(task.getSendTime())){
                return;
            }
            logger.info("Уведомление для чата c ID {} и текстом ( {} ) успешно отправлено", task.getChat_id(), task.getMessage());
            notificationService.sendNotification(task.getChat_id(), task.getMessage());
            logger.info("Уведомление c ID {} успешно удалено", task.getId());
            notificationService.deleteNotification(task.getId());
        } catch (Exception e) {
            logger.error("Возникла ошибка {} при отправке уведомления {} для чата с ID {}", e, task.getMessage(), task.getChat_id());
        }
    }
}
