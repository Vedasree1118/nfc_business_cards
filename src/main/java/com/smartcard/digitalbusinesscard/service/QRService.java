package com.smartcard.digitalbusinesscard.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Service class for QR Code operations
 */
@Service
public class QRService {

    private static final Logger log = LoggerFactory.getLogger(QRService.class);
    private static final int QR_CODE_SIZE = 300;

    /**
     * Generate profile URL for QR code
     */
    public String generateProfileUrl(String baseUrl, Long profileId, String context) {
        String url = baseUrl + "/profile/" + profileId;
        if (context != null && !context.isEmpty()) {
            url += "?context=" + context;
        }
        return url;
    }

    /**
     * Generate QR code image as byte array
     */
    public byte[] generateQRCode(String data) throws WriterException, IOException {
        log.info("Generating QR code for data: {}", data);

        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(data, BarcodeFormat.QR_CODE, QR_CODE_SIZE, QR_CODE_SIZE);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);

        log.debug("QR code generated successfully");
        return outputStream.toByteArray();
    }

    /**
     * Generate QR code for profile (legacy method for backward compatibility)
     */
    public String generateQRCode(Long profileId) {
        return "/profile/" + profileId;
    }

    /**
     * Generate contextual QR code
     */
    public byte[] generateContextualQRCode(String baseUrl, Long profileId, String context)
            throws WriterException, IOException {
        String profileUrl = generateProfileUrl(baseUrl, profileId, context);
        log.info("Generating contextual QR code for profile {} with context: {}", profileId, context);
        return generateQRCode(profileUrl);
    }

    /**
     * Generate QR code with custom size
     */
    public byte[] generateQRCodeWithSize(String data, int width, int height)
            throws WriterException, IOException {
        log.info("Generating QR code with custom size: {}x{}", width, height);

        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(data, BarcodeFormat.QR_CODE, width, height);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);

        log.debug("Custom-sized QR code generated successfully");
        return outputStream.toByteArray();
    }
}
