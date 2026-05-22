package id.ac.pnb.siakad.auth.application.gateway;

import id.ac.pnb.siakad.auth.domain.GoogleProfile;

public interface GoogleTokenGateway {
  GoogleProfile verifyToken(String idTokenString);
}
