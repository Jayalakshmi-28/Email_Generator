package com.emailgenerator.service;

import com.emailgenerator.model.ScheduleEmailRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.util.Date;

@Service
public class EmailSchedulerService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private ThreadPoolTaskScheduler taskScheduler;

    public void scheduleEmail(ScheduleEmailRequest request) {

        Runnable task = () -> {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(request.getToEmail());
            message.setSubject(request.getSubject());
            message.setText(request.getBody());

            mailSender.send(message);
        };

        Date scheduleDate = Date.from(
                request.getSendAt()
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
        );

        taskScheduler.schedule(task, scheduleDate);
    }
}