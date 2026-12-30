package io.github.tranvanmanh9325.todolist.auth;

import io.github.tranvanmanh9325.todolist.common.AppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class Mailer {

  private static final Logger log = LoggerFactory.getLogger(Mailer.class);

  private final JavaMailSender sender;
  private final AppProperties properties;

  Mailer(JavaMailSender sender, AppProperties properties) {
    this.sender = sender;
    this.properties = properties;
  }

  /** Asynchronous so response time does not reveal whether an account exists. */
  @Async
  public void sendResetCode(String to, String code) {
    SimpleMailMessage message = new SimpleMailMessage();
    message.setFrom(properties.mailFrom());
    message.setTo(to);
    message.setSubject("Your To-Do List password reset code");
    message.setText("Your verification code is " + code + "\nIt expires in 10 minutes. "
        + "If you did not ask for it, ignore this email.");
    try {
      sender.send(message);
    } catch (MailException e) {
      log.error("Could not send password reset email", e);
    }
  }
}
