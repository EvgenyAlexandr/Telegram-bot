package pro.sky.telegrambot.scheduler;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class NotificationScheduler {

    private Logger logger = LoggerFactory.getLogger(NotificationScheduler.class);

    @Autowired
    private TelegramBot telegramBot;

    @Autowired
    private NotificationTaskRepository notificationTaskRepository;

    @Scheduled(cron = "0 0/1 * * * *")
    public void sendNotifications() {
        LocalDateTime currentTime = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);

        logger.info("Проверка наличия уведомлений {}", currentTime);

        List<NotificationTask> tasksToSend = notificationTaskRepository.findByDateTime(currentTime);

        if (tasksToSend.isEmpty()) {
            logger.info("Нет уведомлений для отправки");
            return;
        }

        for (NotificationTask task : tasksToSend) {
            try {
                SendMessage message = new SendMessage(task.getChatId(), "🔔 НАПОМИНАНИЕ!!! 🔔\n\n" + task.getMessage());
                telegramBot.execute(message);

                notificationTaskRepository.delete(task);

                logger.info("Успешная отправка чат {}: {}", task.getChatId(), task.getMessage());
            } catch (Exception e) {
                logger.error("Ошибка отправки в чат {}: {}", task.getChatId(), e.getMessage());
            }
        }
    }
}