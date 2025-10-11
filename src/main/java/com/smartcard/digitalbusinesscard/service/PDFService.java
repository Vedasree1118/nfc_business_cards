package com.smartcard.digitalbusinesscard.service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;

import org.springframework.stereotype.Service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.smartcard.digitalbusinesscard.entity.Profile;

/**
 * Service class for PDF generation operations
 */
@Service
public class PDFService {

    /**
     * Generate PDF resume with mode-specific bio
     */
    public byte[] generatePDF(Profile profile) throws DocumentException {
        Document document = new Document(PageSize.A4, 50, 50, 50, 50);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, outputStream);
            document.open();

            // Title
            Font titleFont = new Font(Font.HELVETICA, 24, Font.BOLD, new Color(102, 126, 234));
            Paragraph title = new Paragraph(profile.getName(), titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            // Designation
            Font subtitleFont = new Font(Font.HELVETICA, 14, Font.ITALIC);
            Paragraph subtitle = new Paragraph(profile.getDesignation() != null ? profile.getDesignation() : "Professional", subtitleFont);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(20);
            document.add(subtitle);

            // ✅ Show active mode badge
            String defaultMode = profile.getDefaultMode();
            if (defaultMode != null && !defaultMode.equals("general")) {
                Font modeFont = new Font(Font.HELVETICA, 10, Font.BOLD, Color.WHITE);
                Paragraph modeBadge = new Paragraph("MODE: " + defaultMode.toUpperCase(), modeFont);
                modeBadge.setAlignment(Element.ALIGN_CENTER);

                // Add colored background based on mode
                PdfPCell cell = new PdfPCell(new Phrase(modeBadge));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(5);

                Color badgeColor = switch (defaultMode.toLowerCase()) {
                    case "recruiter" ->
                        new Color(40, 167, 69);   // Green
                    case "client" ->
                        new Color(0, 123, 255);      // Blue
                    case "professor" ->
                        new Color(111, 66, 193);  // Purple
                    default ->
                        new Color(108, 117, 125);          // Gray
                };
                cell.setBackgroundColor(badgeColor);

                PdfPTable badgeTable = new PdfPTable(1);
                badgeTable.setWidthPercentage(30);
                badgeTable.setHorizontalAlignment(Element.ALIGN_CENTER);
                badgeTable.setSpacingAfter(15);
                badgeTable.addCell(cell);
                document.add(badgeTable);
            }

            document.add(new Paragraph(" ")); // Spacing

            // Contact Information
            Font sectionFont = new Font(Font.HELVETICA, 16, Font.BOLD, new Color(102, 126, 234));
            Paragraph contactHeader = new Paragraph("Contact Information", sectionFont);
            contactHeader.setSpacingBefore(10);
            contactHeader.setSpacingAfter(10);
            document.add(contactHeader);

            Font normalFont = new Font(Font.HELVETICA, 11);
            document.add(new Paragraph("Email: " + profile.getEmail(), normalFont));
            if (profile.getPhone() != null) {
                document.add(new Paragraph("Phone: " + profile.getPhone(), normalFont));
            }
            if (profile.getLinkedin() != null) {
                document.add(new Paragraph("LinkedIn: " + profile.getLinkedin(), normalFont));
            }
            if (profile.getGithub() != null) {
                document.add(new Paragraph("GitHub: " + profile.getGithub(), normalFont));
            }
            if (profile.getPortfolio() != null) {
                document.add(new Paragraph("Portfolio: " + profile.getPortfolio(), normalFont));
            }

            document.add(new Paragraph(" ")); // Spacing

            // ✅ Dynamic Bio Section based on defaultMode
            String bioTitle = getBioTitle(defaultMode);
            String bio = getContextualBio(profile);

            Paragraph bioHeader = new Paragraph(bioTitle, sectionFont);
            bioHeader.setSpacingBefore(10);
            bioHeader.setSpacingAfter(10);
            document.add(bioHeader);

            Paragraph bioContent = new Paragraph(bio, normalFont);
            bioContent.setAlignment(Element.ALIGN_JUSTIFIED);
            bioContent.setSpacingAfter(15);
            document.add(bioContent);

            // Skills
            if (profile.getSkills() != null && !profile.getSkills().isEmpty()) {
                Paragraph skillsHeader = new Paragraph("Skills & Expertise", sectionFont);
                skillsHeader.setSpacingBefore(10);
                skillsHeader.setSpacingAfter(10);
                document.add(skillsHeader);

                String[] skills = profile.getSkills().split(",");
                for (String skill : skills) {
                    document.add(new Paragraph("• " + skill.trim(), normalFont));
                }
            }

            // Footer
            document.add(new Paragraph(" "));
            Font footerFont = new Font(Font.HELVETICA, 8, Font.ITALIC, Color.GRAY);
            Paragraph footer = new Paragraph("Generated from Digital Business Card", footerFont);
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

        } finally {
            document.close();
        }

        return outputStream.toByteArray();
    }

    /**
     * Get bio title based on mode
     */
    private String getBioTitle(String mode) {
        return switch (mode != null ? mode.toLowerCase() : "general") {
            case "recruiter" ->
                "Why Recruiters Should Hire Me";
            case "client" ->
                "How I Can Help Your Business";
            case "professor" ->
                "Academic & Research Profile";
            default ->
                "About Me";
        };
    }

    /**
     * Get bio based on profile's default mode
     */
    private String getContextualBio(Profile profile) {
        String defaultMode = profile.getDefaultMode();

        return switch (defaultMode != null ? defaultMode.toLowerCase() : "general") {
            case "recruiter" ->
                profile.getRecruiterBio() != null && !profile.getRecruiterBio().isEmpty()
                ? profile.getRecruiterBio()
                : profile.getAbout();
            case "client" ->
                profile.getClientBio() != null && !profile.getClientBio().isEmpty()
                ? profile.getClientBio()
                : profile.getAbout();
            case "professor" ->
                profile.getProfessorBio() != null && !profile.getProfessorBio().isEmpty()
                ? profile.getProfessorBio()
                : profile.getAbout();
            default ->
                profile.getAbout();
        };
    }
}
