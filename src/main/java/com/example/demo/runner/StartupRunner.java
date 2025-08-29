package com.example.demo.runner;

import java.util.Map;

import org.springframework.boot.CommandLineRunner;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.example.demo.model.GenWebhookResponse;

@Component
public class StartupRunner implements CommandLineRunner {

    @Override
    public void run(String... args) {
        RestTemplate restTemplate = new RestTemplate();

        String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
        Map<String, String> requestBody = Map.of(
                "name", "John Doe",
                "regNo", "REG12330",
                "email", "john@example.com"
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> entity = new HttpEntity<>(requestBody, headers);

        GenWebhookResponse response =
                restTemplate.postForObject(url, entity, GenWebhookResponse.class);

        assert response != null;
        String webhookUrl = response.getWebhook();
        String token = response.getAccessToken();

        // 2. SQL query for Question 2
        String finalQuery =
                "SELECT e.EMP_ID, e.FIRST_NAME, e.LAST_NAME, d.DEPARTMENT_NAME, " +
                        "COUNT(CASE WHEN e2.DOB > e.DOB THEN 1 END) AS YOUNGER_EMPLOYEES_COUNT " +
                        "FROM EMPLOYEE e " +
                        "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
                        "LEFT JOIN EMPLOYEE e2 ON e.DEPARTMENT = e2.DEPARTMENT AND e2.DOB > e.DOB " +
                        "GROUP BY e.EMP_ID, e.FIRST_NAME, e.LAST_NAME, d.DEPARTMENT_NAME " +
                        "ORDER BY e.EMP_ID DESC;";

        // 3. Submit solution
        HttpHeaders headers2 = new HttpHeaders();
        headers2.setContentType(MediaType.APPLICATION_JSON);
        headers2.setBearerAuth(token);

        HttpEntity<Map<String, String>> entity2 =
                new HttpEntity<>(Map.of("finalQuery", finalQuery), headers2);

        String result = restTemplate.postForObject(webhookUrl, entity2, String.class);

        System.out.println("Submission Response: " + result);
    }
}
