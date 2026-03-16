package pro.sky.telegrambot.model;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notification_task")  // Таблица
public class NotificationTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Параметр, БД сама генерирует уникальное значение при вставке новой записи
    private Long id;

    @Column(name = "chat_id", nullable = false)     // Обращение к колонке "chat_id" -> nullable = false (NOT NULL) - Параметр колонки, Обязательно для заполнения
    private Long chatId;                            // Id - чата

    @Column(name = "message_text", nullable = false)
    private String message;                         // Текст сообщения

    @Column(name = "notification_date_time", nullable = false)
    private LocalDateTime dateTime;                 // Формат хранения значений времени

    // Конструктор
    public NotificationTask() {
    }

    public NotificationTask(Long chatId, String message, LocalDateTime dateTime) {
        this.chatId = chatId;
        this.message = message;
        this.dateTime = dateTime;
    }

    // Гетеры и Сетеры
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getChatId() {
        return chatId;
    }

    public void setChatId(Long chatId) {
        this.chatId = chatId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }
}