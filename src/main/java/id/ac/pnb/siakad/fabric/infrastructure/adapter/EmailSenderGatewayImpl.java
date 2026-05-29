package id.ac.pnb.siakad.fabric.infrastructure.adapter;

import org.springframework.stereotype.Component;

import id.ac.pnb.siakad.fabric.application.port.EmailSenderGateway;
import id.ac.pnb.siakad.shared.application.port.LoggerGateway;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class EmailSenderGatewayImpl implements EmailSenderGateway {

  private final LoggerGateway log;

  @Override
  public void sendEnrollmentCredentials(String toEmail, String enrollmentId, String enrollmentSecret) {
    log.info("---------------- EMAIL DISPATCH START ----------------");
    log.info("Recipient: {}", toEmail);
    log.info("Subject: Hyperledger Fabric CA Enrollment Credentials");
    log.info("Body:");
    log.info("  Dear User,");
    log.info("  An administrator has registered your identity with the Hyperledger Fabric network.");
    log.info("  Your Enrollment Credentials are:");
    log.info("    - Enrollment ID:      {}", enrollmentId);
    log.info("    - Enrollment Secret:  {}", enrollmentSecret);
    log.info("  Please click the enrollment link in the portal to complete your biometrics binding.");
    log.info("----------------- EMAIL DISPATCH END -----------------");
  }
}
