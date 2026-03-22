package com.balarama.app.service.implementation;

import com.balarama.app.service.SmsService;
import org.springframework.stereotype.Service;

@Service
public class ConsoleSmsService implements SmsService {
    @Override
    public void send(String phoneNumber, String message) {
        System.out.println("[SMS] to " + phoneNumber + ": " + message);
    }
}