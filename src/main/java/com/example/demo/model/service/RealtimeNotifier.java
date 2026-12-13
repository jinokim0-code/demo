package com.example.demo.model.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import com.example.demo.model.dto.Notification;
import com.example.demo.model.dto.SeatMessage;

@Component // [12주차] 트랜잭션이 커밋된 뒤에 실시간 메시지를 보낸다
public class RealtimeNotifier {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @TransactionalEventListener // 기본 = AFTER_COMMIT : 롤백되면 보내지 않는다
    public void sendSeats(SeatMessage message) {
        messagingTemplate.convertAndSend("/topic/seats", message);
    }

    @TransactionalEventListener
    public void sendNotification(Notification notification) {
        messagingTemplate.convertAndSendToUser(notification.to(), "/queue/notifications", notification);
    }
}
