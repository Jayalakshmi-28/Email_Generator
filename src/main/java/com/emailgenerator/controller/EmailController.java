package com.emailgenerator.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.emailgenerator.repository.EmailRepository;
import com.emailgenerator.entity.Email;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.emailgenerator.model.AIEmailRequest;
import com.emailgenerator.service.EmailService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.emailgenerator.service.EmailSchedulerService;
import com.emailgenerator.model.ScheduleEmailRequest;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class EmailController {

    private final EmailService emailService;
    private final EmailSchedulerService emailSchedulerService;
    private final EmailRepository emailRepository;

    public EmailController(EmailService emailService,
            EmailSchedulerService emailSchedulerService,
            EmailRepository emailRepository) {
this.emailService = emailService;
this.emailSchedulerService = emailSchedulerService;
this.emailRepository = emailRepository;
}

    // =========================
    // FORM MODE (Generate & Save)
    // =========================
    @PostMapping("/generate-form-email")
    public String generateFormEmail(@RequestBody AIEmailRequest request) {

        // Generate email and save to database (handled in service)
        return emailService.generateFormAIEmail(request);
    }

    // =========================
    // RESUME MODE (Generate & Save)
    // =========================
   
    @PostMapping("/generate-resume-email")
    public String generateResumeEmail(
            @RequestParam("file") MultipartFile file,
            @RequestParam String emailType,
            @RequestParam String tone,
            @RequestParam String recipientName,
            @RequestParam String senderName,
            @RequestParam String subject,
            @RequestParam String purpose
    ) throws Exception {

        AIEmailRequest request = new AIEmailRequest();

        request.setEmailType(emailType);
        request.setTone(tone);
        request.setRecipientName(recipientName);
        request.setSenderName(senderName);
        request.setSubject(subject);
        request.setPurpose(purpose);

        return emailService.generateEmailFromResumeAndDetails(file, request);
    }
    
 // =========================
 // SCHEDULE EMAIL
 // =========================
 @PostMapping("/schedule-email")
 public String scheduleEmail(@RequestBody ScheduleEmailRequest request) {

     emailSchedulerService.scheduleEmail(request);

     return "Email scheduled successfully!";
 }
 
 @DeleteMapping("/email/{id}")
 public void deleteEmail(@PathVariable Long id) {
     emailRepository.deleteById(id);
 }
    
    
 // =========================
 // HISTORY (Fetch Saved Emails)
 // =========================
 @GetMapping("/history")
 public List<Email> getEmailHistory() {
     return emailRepository.findAllByOrderByCreatedAtDesc();
 }
}

