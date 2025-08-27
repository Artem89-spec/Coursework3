package pro.sky.telegrambot.service;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Сервис для работы с уведомлениями.
 */
@Service
public class NotificationService {

    private final NotificationTaskRepository repository;
    private final TelegramBot telegramBot;

    private Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @Autowired
    public NotificationService(NotificationTaskRepository repository, TelegramBot telegramBot) {
        this.repository = repository;
        this.telegramBot = telegramBot;
    }

    /**
     *
     * @param messageText
     * @param chat_id
     * Проверяет формат входящего сообщения, если формат правильный — сохраняет сообщение в базу и отправляет подтверждение
     * или если формат неправильный — отправляет пользователю сообщение с подсказкой
     */
    public void saveNotificationMessageInDatabase(String messageText, Long chat_id) {
        Optional<NotificationTask> taskOptional = parseMessage(messageText);

        taskOptional.ifPresentOrElse(
                task -> {
                    task.setChat_id(chat_id);
                    repository.save(task);
                    sendNotification(chat_id, "Сообщение успешно сохранено");
                },
                () -> sendNotification(chat_id, "Неверный формат сообщения. Пример: 01.01.2022 20:00 Сделать домашнюю работу")
        );
    }

    /**
     *
     * @param text
     * @return
     * Определяет шаблон для проверки формата входящего сообщения. Если сообщение соответствует шаблону, из него
     * парсятся дата, время и текст сообщения, затем дата и время преобразуются в объект LocalDateTime, и все полученные
     * данные записываются в новый объект NotificationTask для последующей сохранения в базу данных.
     * Если не соответствует или возникла ошибка, возвращает пустой Optional, сигнализируя о неправильном формате.
     */
    private Optional<NotificationTask> parseMessage(String text) {
        String patternString = "(\\d{2}\\.\\d{2}\\.\\d{4}\\s\\d{2}:\\d{2})(\\s+)(.+)";
        Pattern pattern = Pattern.compile(patternString);
        Matcher matcher = pattern.matcher(text);

        if (matcher.matches()) {
            String dateString = matcher.group(1);
            String message = matcher.group(3);

            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
                LocalDateTime sendTime = LocalDateTime.parse(dateString, formatter);
                return Optional.of(new NotificationTask(null, message, sendTime));
            } catch (Exception e) {
                logger.error("Ошибка при выделении даты из сообщения {}", text, e);
                return Optional.empty();
            }
        }
        logger.warn("Сообщение не соответствует формату: {}", text);
        return Optional.empty();
    }

    public void sendNotification(Long chat_id, String text) {
        telegramBot.execute(new SendMessage(chat_id, text));
    }

    /**
     * Удаляет уведомление по его ID после отправки.
     */
    public void deleteNotification(Integer id) {
        repository.deleteById(id);
    }

    /**
     * Получает все уведомления, запланированные на интервал времени [start, end].
     * Использует метод репозитория.
     */
    public List<NotificationTask> getNotificationsTasksBetween(LocalDateTime start, LocalDateTime end) {
        return repository.findAllMessageBySendTimeBetween(start, end);
    }
}



