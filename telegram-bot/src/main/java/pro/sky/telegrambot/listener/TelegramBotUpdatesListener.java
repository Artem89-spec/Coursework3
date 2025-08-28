package pro.sky.telegrambot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.service.NotificationService;

import javax.annotation.PostConstruct;
import java.util.List;

@Service
public class TelegramBotUpdatesListener implements UpdatesListener {

    private static final String START_MESSAGE = "/start";
    private static final String WELCOME_MESSAGE = "Приветствую! Добро пожаловать в наш телеграмм-бот!";

    @Autowired
    private NotificationService notificationService;

    private Logger logger = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);

    @Autowired
    private TelegramBot telegramBot;

    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
    }

    @Override
    public int process(List<Update> updates) {
        updates.forEach(update -> {
            logger.info("Processing update: {}", update);
            if (update.message() != null) {
                String textMessage = update.message().text();
                long idChat = update.message().chat().id();

                try {
                    if (textMessage.equals(START_MESSAGE)) {
                        logger.info("Получена команда /start от чата {}", idChat);
                        notificationService.sendNotification(idChat, WELCOME_MESSAGE);
                    } else {
                        logger.info("{Сообщение неверного формата}");
                        notificationService.saveNotificationMessageInDatabase(textMessage, idChat);
                    }
                } catch (RuntimeException e) {
                    logger.error("Ошибка при обработке сообщения");
                    notificationService.sendNotification(idChat, "Произошла ошибка при обработке сообщения");

                }
            }
        });
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }
}
