package pro.sky.telegrambot.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "notification_task")
public class NotificationTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "chat_id", nullable = false)
    private Long chat_id;

    @Column(name = "message", nullable = false)
    private String message;

    @Column(name = "send_time", nullable = false)
    private LocalDateTime sendTime;

    public NotificationTask() {
    }

    public NotificationTask(Long chat_id, String message, LocalDateTime sendTime) {
        this.chat_id = chat_id;
        this.message = message;
        this.sendTime = sendTime;
    }

    public Integer getId() {
        return id;
    }

    public Long getChat_id() {
        return chat_id;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getSendTime() {
        return sendTime;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setChat_id(Long chat_id) {
        this.chat_id = chat_id;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setSendTime(LocalDateTime sendTime) {
        this.sendTime = sendTime;
    }

    @Override
    public String toString() {
        return "id: " + id + " chat_id: " + chat_id + " message: " + message + " sendTime: " + sendTime;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        } else if (this == null || this.getClass() != other.getClass()) {
            return false;
        }
        NotificationTask object = (NotificationTask) other;
        return id == object.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
