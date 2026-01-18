package com.shopstack.notification_service.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.shopstack.notification_service.dto.OrderCreatedEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class MailService {
    private final JavaMailSender mailSender;

    @Value("${spring.mail.from}")
    private String from;

    @Value("${spring.mail.to}")
    private String to;


    public void sendOrderCreatedEmail(OrderCreatedEvent event){
        var msg = new SimpleMailMessage();
        msg.setFrom(from);
        msg.setTo(to);
        msg.setSubject("Order Created: #"+ event.orderId());
        
msg.setText("""
        Your order has been created.

        Order ID: %d
        SKU: %s
        Quantity: %d
        Unit Price: %s
        Total: %s
        Status: %s
        Created At: %s

        Thank you for shopping with ShopStack!
        """.formatted(
        event.orderId(), event.sku(), event.quantity(),
        event.unitPrice(), event.totalPrice(), event.status(), event.createdAt()
    ));

    mailSender.send(msg);
    log.info("Email dispatched for orderId={}",event.orderId());
    }
}
