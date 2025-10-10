package com.smartcard.digitalbusinesscard.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import com.smartcard.digitalbusinesscard.entity.Profile;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Service class for PDF generation operations
 */
@Service
public class PDFService {

    private static final Logger log = LoggerFactory.getLogger(PDFService.class);

    /**
     * Generate PDF resume from profile
     */
    public byte[] generatePDF(Profile profile) throws DocumentException, IOException {
        log.info("Generating PDF for profile: {}", profile.getName());

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);

        try {
            PdfWriter.getInstance(document, outputStream);
            document.open();

            // Add Title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 24, Font.BOLD);
            Paragraph title = new Paragraph(profile.getName(), titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            // Add Designation
            if (profile.getDesignation() != null) {
                Font designationFont = FontFactory.getFont(FontFactory.HELVETICA, 14, Font.ITALIC);
                Paragraph designation = new Paragraph(profile.getDesignation(), designationFont);
                designation.setAlignment(Element.ALIGN_CENTER);
                document.add(designation);
            }

            document.add(new Paragraph("\n"));

            // Add Contact Information
            Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, Font.BOLD);
            Paragraph contactSection = new Paragraph("Contact Information", sectionFont);
            document.add(contactSection);
            document.add(new Paragraph("\n"));

            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 12);
            document.add(new Paragraph("Email: " + profile.getEmail(), normalFont));

            if (profile.getPhone() != null) {
                document.add(new Paragraph("Phone: " + profile.getPhone(), normalFont));
            }

            document.add(new Paragraph("\n"));

            // Add About Section
            if (profile.getAbout() != null && !profile.getAbout().isEmpty()) {
                Paragraph aboutSection = new Paragraph("About", sectionFont);
                document.add(aboutSection);
                document.add(new Paragraph("\n"));
                document.add(new Paragraph(profile.getAbout(), normalFont));
                document.add(new Paragraph("\n"));
            }

            // Add Skills Section
            if (profile.getSkills() != null && !profile.getSkills().isEmpty()) {
                Paragraph skillsSection = new Paragraph("Skills", sectionFont);
                document.add(skillsSection);
                document.add(new Paragraph("\n"));
                document.add(new Paragraph(profile.getSkills(), normalFont));
                document.add(new Paragraph("\n"));
            }

            // Add Social Links
            Paragraph socialSection = new Paragraph("Professional Links", sectionFont);
            document.add(socialSection);
            document.add(new Paragraph("\n"));

            if (profile.getLinkedin() != null) {
                document.add(new Paragraph("LinkedIn: " + profile.getLinkedin(), normalFont));
            }
            if (profile.getGithub() != null) {
                document.add(new Paragraph("GitHub: " + profile.getGithub(), normalFont));
            }
            if (profile.getPortfolio() != null) {
                document.add(new Paragraph("Portfolio: " + profile.getPortfolio(), normalFont));
            }

            log.debug("PDF generated successfully for profile: {}", profile.getName());

        } catch (Exception e) {
            log.error("Error generating PDF for profile: {}", profile.getName(), e);
            throw e;
        } finally {
            document.close();
        }

        return outputStream.toByteArray();
    }

    /**
     * Generate contextual PDF based on audience
     */
    public byte[] generateContextualPDF(Profile profile, String context) throws DocumentException, IOException {
        log.info("Generating contextual PDF for profile: {} with context: {}", profile.getName(), context);

        try {
            // For now, use the same PDF generation
            // In future, customize based on context
            return generatePDF(profile);
        } catch (Exception e) {
            log.error("Error generating contextual PDF", e);
            throw e;
        }
    }
}
