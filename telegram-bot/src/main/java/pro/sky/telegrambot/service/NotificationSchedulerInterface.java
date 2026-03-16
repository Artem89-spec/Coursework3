package pro.sky.telegrambot.service;

import pro.sky.telegrambot.model.NotificationTask;

/**
 * Интерфейс для сервисного класса NotificationScheduler, отвечающего за запуск периодической задачи по проверке и отправке запланированных уведомлений.
 */
public interface NotificationSchedulerInterface {

    /**
     * Метод запускает проверку поиска уведомлений каждую минуту с 0 секунды и отправляет найденные уведомления в чат.
     */
    void checkAndSendNotifications();

    /**
     * @param task Внутренний метод для обработки и отправки одного уведомления.
     */
   void processingNotification(NotificationTask task);
}
