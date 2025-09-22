package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class FinservApplication implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(FinservApplication.class, args);
    }

    @Override
    public void run(String... args) {
        System.out.println("Application starting... Beginning assessment process.");

        RestTemplate restTemplate = new RestTemplate();

        // Step 1: Generate the Webhook and get the access token
        Map<String, Object> webhookResponse = generateWebhook(restTemplate);

        if (webhookResponse == null) {
            System.err.println("Failed to generate webhook. Aborting.");
            return;
        }

        System.out.println("Successfully generated webhook.");
        String accessToken = (String) webhookResponse.get("accessToken");
        String webhookUrl = (String) webhookResponse.get("webhook");

        System.out.println("Access Token: " + accessToken);
        System.out.println("Webhook URL: " + webhookUrl);

        // Step 2: Put your final SQL query here
        String finalQuery = "YOUR_FINAL_SQL_QUERY_GOES_HERE";

        submitSolution(restTemplate, webhookUrl, accessToken, finalQuery);

        System.out.println("Assessment process finished. Application will now exit.");
    }


    private Map<String, Object> generateWebhook(RestTemplate restTemplate) {
        String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";


        Map<String, String> userInfo = new HashMap<>();
        userInfo.put("name", "John Doe");
        userInfo.put("regNo", "REG12347");
        userInfo.put("email", "john.doe@example.com");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(userInfo, headers);

        try {
            System.out.println("Sending request to generate webhook...");
            ResponseEntity<Map> response = restTemplate.postForEntity(url, requestEntity, Map.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            } else {
                System.err.println("Error generating webhook. Status code: " + response.getStatusCode());
                System.err.println("Response Body: " + response.getBody());
                return null;
            }
        } catch (Exception e) {
            System.err.println("An exception occurred while generating the webhook: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }


    private void submitSolution(RestTemplate restTemplate, String webhookUrl, String accessToken, String sqlQuery) {

        Map<String, String> solution = new HashMap<>();
        solution.put("name", "John Doe");
        solution.put("regNo", "REG12347");
        solution.put("email", "john@example.com");


        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);

        HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(solution, headers);

        try {
            System.out.println("Submitting final SQL query...");
            ResponseEntity<String> response = restTemplate.postForEntity(webhookUrl, requestEntity, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                System.out.println("Successfully submitted solution!");
                System.out.println("Response: " + response.getBody());
            } else {
                System.err.println("Error submitting solution. Status code: " + response.getStatusCode());
                System.err.println("Response Body: " + response.getBody());
            }
        } catch (Exception e) {
            System.err.println("An exception occurred while submitting the solution: " + e.getMessage());
            e.printStackTrace();
        }
    }

}
