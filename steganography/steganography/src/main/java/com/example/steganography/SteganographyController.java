package com.example.steganography;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

@Controller
public class SteganographyController {

    @Autowired
    private SteganographyService steganographyService;

    // Display the main landing page
    @GetMapping("/")
    public String index() {
        return "index"; // Serves templates/index.html
    }

    // Display the page with the encoding form
    @GetMapping("/encode-page")
    public String encodePage() {
        return "encode"; // Serves templates/encode.html
    }

    // Display the page with the decoding form
    @GetMapping("/decode-page")
    public String decodePage() {
        return "decode"; // Serves templates/decode.html
    }

    // Handle the encoding request (form submission)
    @PostMapping("/encode")
    public ResponseEntity<byte[]> encode(
            @RequestParam("coverImage") MultipartFile coverImage,
            @RequestParam("message") String message) {

        try {
            byte[] encodedImageBytes = steganographyService.encode(coverImage, message);
            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_PNG)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"encoded_image.png\"")
                    .body(encodedImageBytes);
        } catch (IOException e) {
            // A proper error handling mechanism should return a user-friendly error page
            return ResponseEntity.badRequest().build();
        }
    }

    // Handle the decoding request (form submission)
    @PostMapping("/decode")
    public String decode(
            @RequestParam("stegoImage") MultipartFile stegoImage,
            Model model) {

        try {
            String decodedMessage = steganographyService.decode(stegoImage);
            model.addAttribute("decodedMessage", decodedMessage);
        } catch (IOException e) {
            model.addAttribute("decodingError", "Error processing the image or no message found.");
        }

        return "decode"; // Return to the decode page to display the results
    }
}
