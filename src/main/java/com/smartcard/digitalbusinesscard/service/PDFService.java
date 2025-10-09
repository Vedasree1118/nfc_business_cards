package com.smartcard.digitalbusinesscard.service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;

import org.springframework.stereotype.Service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import com.smartcard.digitalbusinesscard.entity.Profile;

import lombok.extern.slf4j.Slf4j;

/**
 * Service class for PDF operations
 */
@Service
@Slf4j
public class PDFService {

    /**
     * Generate PDF resume for profile
     */
    public byte[] generateResumePDF(Profile profile) throws DocumentException {
        log.info("Generating PDF resume for profile: {}", profile.getName());

        Document document = new Document(PageSize.A4);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, outputStream);
            document.open();

            // Title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 24, Color.DARK_GRAY);
            Paragraph title = new Paragraph(profile.getName(), titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(10);
            document.add(title);

            // Designation
            if (profile.getDesignation() != null) {
                Font designationFont = FontFactory.getFont(FontFactory.HELVETICA, 16, Color.GRAY);
                Paragraph designation = new Paragraph(profile.getDesignation(), designationFont);
                designation.setAlignment(Element.ALIGN_CENTER);
                designation.setSpacingAfter(20);
                document.add(designation);
            }

            // Contact Information
            Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Color.BLACK);
            Font contentFont = FontFactory.getFont(FontFactory.HELVETICA, 12, Color.BLACK);

            Paragraph contactSection = new Paragraph("Contact Information", sectionFont);
            contactSection.setSpacingAfter(10);
            document.add(contactSection);

            if (profile.getEmail() != null) {
                document.add(new Paragraph("Email: " + profile.getEmail(), contentFont));
            }
            if (profile.getPhone() != null) {
                document.add(new Paragraph("Phone: " + profile.getPhone(), contentFont));
            }

            // About Section
            if (profile.getAbout() != null) {
                Paragraph aboutSection = new Paragraph("About", sectionFont);
                aboutSection.setSpacingBefore(20);
                aboutSection.setSpacingAfter(10);
                document.add(aboutSection);

                Paragraph about = new Paragraph(profile.getAbout(), contentFont);
                document.add(about);
            }

            // Skills Section
            if (profile.getSkills() != null) {
                Paragraph skillsSection = new Paragraph("Skills", sectionFont);
                skillsSection.setSpacingBefore(20);
                skillsSection.setSpacingAfter(10);
                document.add(skillsSection);

                Paragraph skills = new Paragraph(profile.getSkills(), contentFont);
                document.add(skills);
            }

            // Links Section
            boolean hasLinks = profile.getLinkedin() != null || profile.getGithub() != null || profile.getPortfolio() != null;
            if (hasLinks) {
                Paragraph linksSection = new Paragraph("Links", sectionFont);
                linksSection.setSpacingBefore(20);
                linksSection.setSpacingAfter(10);
                document.add(linksSection);

                if (profile.getLinkedin() != null) {
                    document.add(new Paragraph("LinkedIn: " + profile.getLinkedin(), contentFont));
                }
                if (profile.getGithub() != null) {
                    document.add(new Paragraph("GitHub: " + profile.getGithub(), contentFont));
                }
                if (profile.getPortfolio() != null) {
                    document.add(new Paragraph("Portfolio: " + profile.getPortfolio(), contentFont));
                }
            }

            document.close();
            log.info("PDF resume generated successfully for profile: {}", profile.getName());

        } catch (DocumentException e) {
            log.error("Document error generating PDF for profile: {}", profile.getName(), e);
            throw e;
        } catch (RuntimeException e) {
            log.error("Runtime error generating PDF for profile: {}", profile.getName(), e);
            throw new DocumentException("Failed to generate PDF: " + e.getMessage());
        }

        return outputStream.toByteArray();
    }

    /**
     * Generate PDF for profile (legacy method)
     */
    public byte[] generateProfilePDF(Profile profile) {
        log.info("Generating PDF for profile: {}", profile.getName());
        try {
            return generateResumePDF(profile);
        } catch (DocumentException e) {
            log.error("Error generating profile PDF", e);
            return new byte[0];
        }
    }
}
