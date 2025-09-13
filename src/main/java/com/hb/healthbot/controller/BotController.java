package com.hb.healthbot.controller;

import com.hb.healthbot.model.UserQuery;
import com.hb.healthbot.model.UsersData;
import com.hb.healthbot.service.BotService;
import com.hb.healthbot.service.ResponseService;
import com.hb.healthbot.service.TwilioService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


@RestController
public class BotController {

    @Autowired
    private BotService botService;

    @Autowired
    private ResponseService responseService;

    @Autowired
    private TwilioService twilioService;

//    @Autowired
//    UserQuery userQuery;

    @GetMapping("/")
    public String getMessage() {
        return "Hello World";
    }

    @GetMapping("/users")
    public ResponseEntity<List<UsersData>> getUsers() {
        return botService.getUserData();
    }

    @PostMapping("/queryResponse")
    public ResponseEntity<String> queryResponse(@RequestBody UserQuery userQuery) {
            String response= responseService.generateQueryResponse(userQuery);

            return ResponseEntity.ok(response);
    }

    @PostMapping("/whatsapp/send")
    public String sendWhatsApp(@RequestBody Map<String, String> body) {
        String to = body.get("to"); // format: +911234567890
        String message = body.get("message");
        return twilioService.sendWhatsAppMessage(to, message);
    }

//    @PostMapping("/whatsapp/webhook")
//    public String receiveWhatsAppMessage(@RequestParam Map<String, String> body) {
//        return "Connected";
//    }

    @PostMapping(value = "/whatsapp/webhook", produces = MediaType.APPLICATION_XML_VALUE)
    public String receiveWhatsAppMessage(@RequestParam Map<String, String> params) {
        String userMessage = params.get("Body");
        UserQuery userQuery = new UserQuery();
        userQuery.setQuery(userMessage);

        String geminiReply = responseService.generateQueryResponse(userQuery);

        // Optionally truncate if Gemini response is too long (Twilio WhatsApp max is ~1600 chars)
        if (geminiReply.length() > 1500) {
            geminiReply = geminiReply.substring(0, 1500) + "...";
        }

        return "<Response><Message>" + geminiReply + "</Message></Response>";
    }

}
