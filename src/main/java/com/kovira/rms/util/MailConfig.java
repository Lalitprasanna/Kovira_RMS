package com.kovira.rms.util; // Adjust this package to match where you place the file

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;

@Configuration
public class MailConfig {

    @Bean
    public JavaMailSender javaMailSender() {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        
        // This acts as a reliable fallback link. Spring will overlay your application.properties settings on top!
        mailSender.setHost("smtp.gmail.com");
        mailSender.setPort(587);
        
        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.debug", "true"); // Helps monitor connection cycles inside your console logs
        
        return mailSender;
    }
}