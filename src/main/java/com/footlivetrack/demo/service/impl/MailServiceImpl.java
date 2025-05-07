package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.dto.MailDTO;
import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.service.interfaces.MailService;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class MailServiceImpl implements MailService {

    private final JavaMailSender mailSender;

    public MailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendVerificationEmail(User user) throws MessagingException {
        String subject = "Verification of your account";
        String content = "Click on this link to verify your account: http://localhost:8080/users/verify/" + user.getVerificationToken();

        MailDTO mailDTO = new MailDTO("footlivetrack.app@gmail.com", user.getEmail(), subject, content);
        sendEmail(mailDTO);
    }

    public void sendEmail(MailDTO mailDTO) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message);
        helper.setFrom("footlivetrack.app@gmail.com");
        helper.setTo(mailDTO.getTo());
        helper.setSubject(mailDTO.getSubject());
        helper.setText(mailDTO.getContent(), true);
        mailSender.send(message);
    }
}
