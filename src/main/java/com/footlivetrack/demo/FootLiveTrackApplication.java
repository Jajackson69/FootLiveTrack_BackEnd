package com.footlivetrack.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

@SpringBootApplication
public class FootLiveTrackApplication {

	@Autowired
	private JavaMailSender mailSender;

	public static void main(String[] args) {
		SpringApplication.run(FootLiveTrackApplication.class, args);
	}

	@EventListener(ApplicationReadyEvent.class)
	public void testEmail() {
		try {
			SimpleMailMessage message = new SimpleMailMessage();
			message.setFrom("footlivetrack.app@gmail.com");
			message.setTo("footlivetrack.app@gmail.com");
			message.setSubject("Test Email");
			message.setText("Ceci est un email de test pour vérifier la configuration SMTP");

			mailSender.send(message);

			System.out.println("========================================");
			System.out.println("Email de test envoyé avec succès!");
			System.out.println("========================================");
		} catch (Exception e) {
			System.out.println("========================================");
			System.out.println("Erreur lors de l'envoi du mail de test: " + e.getMessage());
			e.printStackTrace();
			System.out.println("========================================");
		}
	}
}