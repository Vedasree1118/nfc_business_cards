package com.smartcard.digitalbusinesscard.service;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import javax.imageio.ImageIO;

import org.springframework.stereotype.Service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import lombok.extern.slf4j.Slf4j;

/**
 * Service class for QR Code operations
 */
@Service
@Slf4j
public class QRService {

    private static final int QR_CODE_SIZE = 300;

    /**
     * Generate profile URL for QR code
     */
    public String generateProfileUrl(String baseUrl, Long profileId, String context) {
        String url = baseUrl + "/profile/" + profileId;
        if (context != null && !context.isEmpty()) {
            url += "?context=" + context;
        }
        log.info("Generated profile URL: {}", url);
        return url;
    }

    /**
     * Generate QR code image as byte array
     */
    public byte[] generateQRCode(String data) throws WriterException, IOException {
        log.info("Generating QR code for data: {}", data);

        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(data, BarcodeFormat.QR_CODE, QR_CODE_SIZE, QR_CODE_SIZE);

        BufferedImage image = new BufferedImage(QR_CODE_SIZE, QR_CODE_SIZE, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();

        graphics.setColor(Color.WHITE);
        graphics.fillRect(0, 0, QR_CODE_SIZE, QR_CODE_SIZE);
        graphics.setColor(Color.BLACK);

        for (int x = 0; x < QR_CODE_SIZE; x++) {
            for (int y = 0; y < QR_CODE_SIZE; y++) {
                if (bitMatrix.get(x, y)) {
                    graphics.fillRect(x, y, 1, 1);
                }
            }
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ImageIO.write(image, "PNG", outputStream);

        log.info("QR code generated successfully, size: {} bytes", outputStream.size());
        return outputStream.toByteArray();
    }

    /**
     * Generate QR code for profile (legacy method for backward compatibility)
     */
    public String generateQRCode(Long profileId) {
        log.info("Generating QR code for profile ID: {}", profileId);
        return "qr-code-data-for-profile-" + profileId;
    }
}
