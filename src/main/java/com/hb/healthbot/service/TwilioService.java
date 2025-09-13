package com.hb.healthbot.service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TwilioService {

    @Value("${twilio.account-sid}")
    private String accountSid;

    @Value("${twilio.auth-token}")
    private String authToken;

    @Value("${twilio.whatsapp-from}")
    private String fromNumber;

    private boolean initialized = false;

    private void initializeTwilio() {

        if (!initialized) {
            Twilio.init(accountSid, authToken);
            initialized = true;
        }
    }

    public String sendWhatsAppMessage(String to, String text) {
        initializeTwilio();
        Message message = Message.creator(
                new com.twilio.type.PhoneNumber("whatsapp:" + to),
                new com.twilio.type.PhoneNumber(fromNumber),
                text
        ).create();
        return message.getSid();
    }

}
