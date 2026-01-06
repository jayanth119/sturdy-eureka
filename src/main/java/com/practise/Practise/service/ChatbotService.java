package com.practise.Practise.service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import org.springframework.stereotype.Service;

@Service
public class ChatbotService {

    public String getAiResponse(String query) {

        try {
            System.out.println("1");
            // Create client with API key
            Client client = Client.builder()
                    .apiKey("AIzaSyB_h5uBB6CmfxQhQRWpq0tZ7E5t6z1qLZo") // <-- PUT API KEY AS STRING
                    .build();
            System.out.println("2");
            // Call the Gemini model
            System.out.println(query);
            GenerateContentResponse response = client.models.generateContent("gemini-2.5-flash", query , null);
            System.out.println("3");
            System.out.println(response.text());
            System.out.println("4");
            // Return the response text
            return response.text();
        }
        catch (Exception e) {

            return "error: " + e.getMessage();
        }
    }
}
