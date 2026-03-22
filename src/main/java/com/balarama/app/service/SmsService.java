package com.balarama.app.service;

public interface SmsService {
    void send(String phoneNumber, String message);
}