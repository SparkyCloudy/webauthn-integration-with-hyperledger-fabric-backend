package id.ac.pnb.siakad.user.application.exceptions;

import id.ac.pnb.siakad.shared.domain.exception.BusinessException;

public class UserAlreadyExists extends BusinessException {

  public UserAlreadyExists() {
    super("User with this email already exists");
  }
}
