package com.practise.Practise.controller;

import com.practise.Practise.service.ChatbotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@CrossOrigin
@RestController
@RequestMapping("/v1/api/chat")
public class ChatBotController {


    @Autowired
    private ChatbotService chatbotService;

    @PostMapping("/reply")
    public ResponseEntity<String> reply( @RequestBody  String query){

        try{
            System.out.println(query);
            String aiResponse = chatbotService.getAiResponse(query);

            return ResponseEntity.ok(aiResponse);

        }
        catch (Exception e){
            return ResponseEntity.badRequest().build();
        }
    }


}
