package id.ac.pnb.siakad.user.application.exceptions;

import id.ac.pnb.siakad.shared.domain.exception.BusinessException;

public class UserEmailNotFoundException extends BusinessException {

  public UserEmailNotFoundException(String email) {
    super("User with email " + email + " not found");
  }
}
