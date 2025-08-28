package com.example.numberprocessor.controller;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class NumberController {

    private static final Random random = new Random();
    private static final int MAX_VALUE = 1000000;

    @GetMapping("/generate")
    public ResponseEntity<Resource> generateNumberFile(
            @RequestParam(defaultValue = "100") int count) {
        
        StringBuilder content = new StringBuilder();
        for (int i = 0; i < count; i++) {
            int randomNumber = random.nextInt(MAX_VALUE) + 1; // Positive integers only
            content.append(randomNumber).append("\n");
        }
        
        byte[] data = content.toString().getBytes(StandardCharsets.UTF_8);
        ByteArrayResource resource = new ByteArrayResource(data);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"random_numbers.txt\"")
                .contentType(MediaType.TEXT_PLAIN)
                .contentLength(data.length)
                .body(resource);
    }

    @PostMapping("/sort-top10")
    public ResponseEntity<?> sortAndGetTop10(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", "File is empty"));
        }

        if (!isTextFile(file)) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", "Only text files are supported"));
        }

        try {
            List<Integer> numbers = new ArrayList<>();
            
            // Read file and parse numbers
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
                
                String line;
                int lineNumber = 0;
                while ((line = reader.readLine()) != null) {
                    lineNumber++;
                    line = line.trim();
                    if (!line.isEmpty()) {
                        try {
                            int number = Integer.parseInt(line);
                            if (number > 0) {  // Only positive integers
                                numbers.add(number);
                            }
                        } catch (NumberFormatException e) {
                            // Skip invalid lines
                            System.err.println("Skipping invalid number at line " + lineNumber + ": " + line);
                        }
                    }
                }
            }

            if (numbers.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Collections.singletonMap("error", "No valid positive integers found in file"));
            }

            // Sort in descending order and get top 10
            List<Integer> top10 = numbers.stream()
                    .sorted(Collections.reverseOrder())
                    .limit(10)
                    .collect(Collectors.toList());

            // Create response
            Map<String, Object> response = new HashMap<>();
            response.put("totalNumbers", numbers.size());
            response.put("top10", top10);
            response.put("message", "Successfully processed " + numbers.size() + " numbers");

            return ResponseEntity.ok(response);

        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(Collections.singletonMap("error", "Error reading file: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Collections.singletonMap("error", "Unexpected error: " + e.getMessage()));
        }
    }

    private boolean isTextFile(MultipartFile file) {
        String contentType = file.getContentType();
        String filename = file.getOriginalFilename();
        
        return (contentType != null && contentType.startsWith("text/")) ||
               (filename != null && filename.toLowerCase().endsWith(".txt"));
    }
}