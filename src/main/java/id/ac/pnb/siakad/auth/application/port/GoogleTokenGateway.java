package id.ac.pnb.siakad.auth.application.port;

import id.ac.pnb.siakad.auth.domain.GoogleProfile;

public interface GoogleTokenGateway {
  GoogleProfile verifyToken(String idTokenString);
}
