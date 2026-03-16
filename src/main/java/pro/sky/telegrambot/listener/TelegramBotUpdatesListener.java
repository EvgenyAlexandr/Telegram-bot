package pro.sky.telegrambot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.SendResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class TelegramBotUpdatesListener implements UpdatesListener {

    private Logger logger = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);

    @Autowired
    private TelegramBot telegramBot;

    @Autowired
    private NotificationTaskRepository notificationTaskRepository;

    private final Pattern PATTERN = Pattern.compile("(\\d{2}\\.\\d{2}\\.\\d{4}\\s\\d{2}:\\d{2})(\\s+)(.+)");
    private final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
        logger.info("Зарегистрирован обработчик обновлений для Telegram‑бота");
    }


    @Override
    public int process(List<Update> updates) {
        updates.forEach(update -> {
            logger.info("Процесс обновлен: {}", update.updateId());

            // Обрабатываем только сообщения
            if (update.message() != null && update.message().text() != null) {
                Long chatId = update.message().chat().id();
                String messageText = update.message().text();

                logger.info("Получено сообщение из чата {}: {}", chatId, messageText);

                // Обработка команды /start
                if ("/start".equals(messageText)) {
                    sendWelcomeMessage(chatId);
                }
                // Обработка сообщений с напоминаниями
                else {
                    processNotificationMessage(chatId, messageText);
                }
            }
        });
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }

    private void sendWelcomeMessage(Long chatId) {
        String welcomeText = "Привет! Я бот для создания напоминаний.\n\n" +
                "Чтобы создать напоминание, отправьте сообщение в формате:\n" +
                "📅 ДД.ММ.ГГГГ ЧЧ:ММ Текст напоминания\n\n" +
                "Например: 15.03.2026 15:30 Позвонить Маме\n\n" +
                "⚠️ Важно: дата и время должны быть в будущем!";

        SendMessage message = new SendMessage(chatId, welcomeText);
        SendResponse response = telegramBot.execute(message);

        if (response.isOk()) {
            logger.info("Приветственное сообщение, отправленное в чат {}", chatId);
        } else {
            logger.error("Ошибка при отправке приветственного сообщения в чат {}: {}", chatId, response.errorCode());
        }
    }

    private void processNotificationMessage(Long chatId, String messageText) {
        Matcher matcher = PATTERN.matcher(messageText);

        if (matcher.matches()) {
            String dateTimeString   = matcher.group(1);
            String notificationText = matcher.group(3);

            try {
                LocalDateTime notificationDateTime = LocalDateTime.parse(dateTimeString, DATE_TIME_FORMATTER);
                LocalDateTime now = LocalDateTime.now();

                logger.info("Проанализированная дата/время: {}, Текущее время: {}", notificationDateTime, now);

                // Проверяем, что время не в прошлом
                if (notificationDateTime.isBefore(now)) {
                    sendErrorMessage(chatId, "Нельзя создать напоминание на прошедшее время!\n" +
                            "Текущее время: " + now.format(DATE_TIME_FORMATTER));
                    return;
                }

                // Создаем и сохраняем задачу
                NotificationTask task = new NotificationTask();
                task.setChatId(chatId);
                task.setMessage(notificationText);
                task.setDateTime(notificationDateTime);

                notificationTaskRepository.save(task);

                // Отправляем подтверждение
                String confirmationText = String.format("✅ Напоминание создано!\n\n" +
                                "📝 Текст: %s\n" +
                                "⏰ Время: %s\n\n" +
                                "Я напомню вам об этом в указанное время.",
                        notificationText, dateTimeString);

                SendMessage message = new SendMessage(chatId, confirmationText);
                telegramBot.execute(message);

                logger.info("Напоминание сохранено для чата {} время {}", chatId, notificationDateTime);

            } catch (Exception e) {
                logger.error("Ошибка при анализе даты/времени: {}", dateTimeString, e);

                sendErrorMessage(chatId, "Ошибка при обработке даты и времени. Проверьте формат!\n" +
                        "Используйте: ДД.ММ.ГГГГ ЧЧ:ММ");
            }
        } else {
            sendErrorMessage(chatId, "❌ Неверный формат сообщения!\n\n" +
                    "Используйте: ДД.ММ.ГГГГ ЧЧ:ММ Текст напоминания\n" +
                    "Например: 15.03.2026 15:30 Позвонить Маме");
        }
    }

    private void sendErrorMessage(Long chatId, String errorText) {
        SendMessage message = new SendMessage(chatId, "❌ " + errorText);
        telegramBot.execute(message);
        logger.info("Сообщение об ошибке, отправленное в чат {}: {}", chatId, errorText);

    }
}