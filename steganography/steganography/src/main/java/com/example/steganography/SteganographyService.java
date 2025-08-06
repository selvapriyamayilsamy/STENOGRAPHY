package com.example.steganography;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
@Service
public class SteganographyService {
    private static final String END_OF_MESSAGE_DELIMITER = "_EOF_";
    public byte[] encode(MultipartFile coverImageFile, String secretMessage) throws IOException {
        BufferedImage image = ImageIO.read(coverImageFile.getInputStream());
        String messageWithDelimiter = secretMessage + END_OF_MESSAGE_DELIMITER;
        byte[] messageBytes = messageWithDelimiter.getBytes(StandardCharsets.UTF_8);
        int messageBitIndex = 0;
        int messageByteIndex = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if (messageByteIndex >= messageBytes.length) {
                    // All message bytes embedded, save and return the new image
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    ImageIO.write(image, "PNG", baos);
                    return baos.toByteArray();
                }
                int pixel = image.getRGB(x, y);
                int currentMessageByte = messageBytes[messageByteIndex];
                // Get the bit to embed from the message
                int messageBit = (currentMessageByte >> (7 - messageBitIndex)) & 1;
                // Embed the bit into the LSB of the blue channel
                pixel = (pixel & 0xFFFFFFFE) | messageBit;
                image.setRGB(x, y, pixel);
                messageBitIndex++;
                if (messageBitIndex == 8) {
                    messageBitIndex = 0;
                    messageByteIndex++;
                }
            }
        }
        // Should not be reached if image is large enough
        throw new IOException("Image is not large enough to hold the message.");
    }
    /**
     * Decodes a secret message from a stego-image.
     */
    public String decode(MultipartFile stegoImageFile) throws IOException {
        BufferedImage image = ImageIO.read(stegoImageFile.getInputStream());
        StringBuilder extractedBits = new StringBuilder();
        StringBuilder messageBuilder = new StringBuilder();
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int pixel = image.getRGB(x, y);
                int lsb = pixel & 1; // Extract the LSB
                extractedBits.append(lsb);
                if (extractedBits.length() == 8) {
                    int byteValue = Integer.parseInt(extractedBits.toString(), 2);
                    messageBuilder.append((char) byteValue);
                    extractedBits.setLength(0); // Reset for the next byte
                    // Check if the delimiter is found
                    if (messageBuilder.toString().endsWith(END_OF_MESSAGE_DELIMITER)) {
                        return messageBuilder.substring(0, messageBuilder.length() - END_OF_MESSAGE_DELIMITER.length());
                    }
                }
            }
        }
        return "No secret message found.";
    }
}
