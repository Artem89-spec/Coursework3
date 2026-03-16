package pro.sky.telegrambot.service;

import pro.sky.telegrambot.model.NotificationTask;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Интерфейс для сервисного класса NotificationService который работает с уведомлениями.
 */
public interface NotificationServiceInterface {

    /**
     * Проверяет формат входящего сообщения, если формат правильный — сохраняет сообщение в базу и отправляет подтверждение
     * или если формат неправильный — отправляет пользователю сообщение с подсказкой.
     * @param messageText текст сообщения
     * @param chat_id идентификатор чата
     */
    void saveNotificationMessageInDatabase(String messageText, Long chat_id);

    /**
     *
     * @param text Входящее сообщение для парсинга.
     * @return Optional, содержащий NotificationTask, если парсинг прошёл успешно, или пустой Optional, если извлечение не удалось.
     * Определяет шаблон для проверки формата входящего сообщения. Если сообщение соответствует шаблону, из него
     * парсятся дата, время и текст сообщения, затем дата и время преобразуются в объект LocalDateTime, и все полученные
     * данные записываются в новый объект NotificationTask для последующей сохранения в базу данных.
     * Если не соответствует или возникла ошибка, возвращает пустой Optional, сигнализируя о неправильном формате.
     */
    Optional<NotificationTask> parseMessage(String text);

    /**
     * Отправляет сообщение в указанный чат.
     * @param text текст сообщения
     * @param chat_id идентификатор чата
     */
    void sendNotification(Long chat_id, String text);

    /**
     * Удаляет уведомление по его ID после отправки.
     * @param id идентификатор уведомления
     */
    void deleteNotification(Integer id);

    /**
     * Получает все уведомления, запланированные на интервал времени [start, end].
     * Использует метод репозитория.
     * @param start начальное время интервала
     * @param end конечное время интервала
     * @return список уведомлений
     */
    List<NotificationTask> getNotificationsTasksBetween(LocalDateTime start, LocalDateTime end);
}
