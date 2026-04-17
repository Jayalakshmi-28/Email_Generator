package com.emailgenerator.service;

import com.emailgenerator.model.AIEmailRequest;
import java.time.format.DateTimeFormatter;
import com.emailgenerator.entity.Email;
import com.emailgenerator.repository.EmailRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

import java.io.InputStream;
import java.time.LocalDateTime;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private EmailRepository emailRepository;

    @Autowired
    private GeminiService geminiService;

    // =========================================================
    // ✅ 1️⃣ FORM-BASED AI EMAIL GENERATION
    // =========================================================
    public String generateFormAIEmail(AIEmailRequest request) {

        // 1️⃣ Generate current timestamp once
        LocalDateTime now = LocalDateTime.now();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd MMMM yyyy, hh:mm a");

        String formattedDate = now.format(formatter);

        // 2️⃣ Build AI Prompt
        String prompt = """
                Generate a complete professional email.

                Email Type: %s
                Tone: %s
                Recipient Name: %s
                Sender Name: %s
                Subject: %s
                Purpose: %s
                Additional Details: %s

                Requirements:
                - Proper subject line
                - Professional greeting
                - Clear structured paragraphs
                - Strong and polite closing
                - Do not include placeholders
                """
                .formatted(
                        request.getEmailType(),
                        request.getTone(),
                        request.getRecipientName(),
                        request.getSenderName(),
                        request.getSubject(),
                        request.getPurpose(),
                        request.getAdditionalDetails()
                );

        // 3️⃣ Generate AI Email
        String generatedEmail = geminiService.generateEmail(prompt);

        // 4️⃣ Manually add generation date at top (safe method)
        String finalEmail = "Date: " + formattedDate + "\n\n" + generatedEmail;

        // 5️⃣ Save to Database
        Email email = new Email();
        email.setEmailType(request.getEmailType());
        email.setTone(request.getTone());
        email.setRecipientName(request.getRecipientName());
        email.setSenderName(request.getSenderName());
        email.setSubject(request.getSubject());
        email.setPurpose(request.getPurpose());
        email.setAdditionalDetails(request.getAdditionalDetails());
        email.setBody(finalEmail);
        email.setToEmail(request.getRecipientName()); // Better: use request.getToEmail() if available
        email.setCreatedAt(now);

        emailRepository.save(email);

        return finalEmail;
    }
    // =========================================================
    // ✅ 2️⃣ RESUME-BASED AI EMAIL GENERATION
    // =========================================================
    public String generateEmailFromResumeAndDetails(MultipartFile file, AIEmailRequest request) throws Exception {

        String resumeText = extractResumeText(file);

        String prompt = """
                Generate a professional email using the following details.

                Email Type: %s
                Tone: %s
                Recipient Name: %s
                Sender Name: %s
                Subject: %s
                Purpose: %s

                Use the resume content below to personalize the email.
                Highlight relevant skills and experience where appropriate.

                Resume Content:
                %s

                Requirements:
                - Professional greeting
                - Structured paragraphs
                - Mention relevant resume skills
                - Strong closing
                - No placeholders
                """
                .formatted(
                        request.getEmailType(),
                        request.getTone(),
                        request.getRecipientName(),
                        request.getSenderName(),
                        request.getSubject(),
                        request.getPurpose(),
                        resumeText
                );

        String generatedEmail = geminiService.generateEmail(prompt);
        //String generatedEmail = "This is resume-based test email.";

        // ✅ Save in database
        Email email = new Email();
        email.setEmailType(request.getEmailType());
        email.setTone(request.getTone());
        email.setRecipientName(request.getRecipientName());
        email.setSenderName(request.getSenderName());
        email.setSubject(request.getSubject());
        email.setPurpose(request.getPurpose());
        email.setBody(generatedEmail);
        email.setToEmail(request.getRecipientName());
        email.setCreatedAt(LocalDateTime.now());

        emailRepository.save(email);

        return generatedEmail;
    }

    // =========================================================
    // ✅ 3️⃣ RESUME TEXT EXTRACTION
    // =========================================================
    private String extractResumeText(MultipartFile file) throws Exception {

        String filename = file.getOriginalFilename();

        if (filename == null) {
            throw new Exception("Invalid file.");
        }

        if (filename.endsWith(".pdf")) {

            try (PDDocument document = PDDocument.load(file.getInputStream())) {
                PDFTextStripper stripper = new PDFTextStripper();
                return stripper.getText(document);
            }

        } else if (filename.endsWith(".docx")) {

            try (InputStream is = file.getInputStream();
                 XWPFDocument doc = new XWPFDocument(is)) {

                StringBuilder sb = new StringBuilder();
                doc.getParagraphs()
                        .forEach(p -> sb.append(p.getText()).append("\n"));

                return sb.toString();
            }

        } else {
            throw new Exception("Unsupported file type. Please upload PDF or DOCX.");
        }
    }

    // =========================================================
    // ✅ 4️⃣ SEND & SAVE EMAIL (Manual Send)
    // =========================================================
    public String sendAndSaveEmail(String to,
            String subject,
            String body,
            String emailType,
            String tone,
            String recipientName,
            String senderName,
            String purpose,
            String additionalDetails) {

// Send Email
SimpleMailMessage message = new SimpleMailMessage();
message.setTo(to);
message.setSubject(subject);
message.setText(body);

mailSender.send(message);

// Save in Database
Email email = new Email();
email.setToEmail(to);
email.setSubject(subject);
email.setBody(body);

email.setEmailType(emailType);
email.setTone(tone);
email.setRecipientName(recipientName);
email.setSenderName(senderName);
email.setPurpose(purpose);
email.setAdditionalDetails(additionalDetails);

email.setCreatedAt(LocalDateTime.now());

emailRepository.save(email);

return "✅ Email Sent and Saved Successfully!";
}
}