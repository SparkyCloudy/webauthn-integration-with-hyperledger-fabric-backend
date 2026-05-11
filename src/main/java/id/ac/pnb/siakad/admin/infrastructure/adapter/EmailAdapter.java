package id.ac.pnb.siakad.admin.infrastructure.adapter;

import org.springframework.stereotype.Component;

import id.ac.pnb.siakad.admin.application.port.EmailServicePort;
import id.ac.pnb.siakad.shared.infrastructure.service.EmailService;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class EmailAdapter implements EmailServicePort {

  private final EmailService emailService;

  @Override
  public void sendEnrollmentCredentials(String email, String enrollmentId, String enrollmentSecret) {
    emailService.sendEnrollmentCredentials(email, enrollmentId, enrollmentSecret);
  }
}
