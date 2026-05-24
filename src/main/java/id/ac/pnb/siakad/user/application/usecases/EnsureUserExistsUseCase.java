// package id.ac.pnb.siakad.user.application.usecases;
//
// import
// id.ac.pnb.siakad.user.application.exceptions.UserEmailNotFoundException;
// import id.ac.pnb.siakad.user.application.port.UserQueryGateway;
// import id.ac.pnb.siakad.user.domain.model.UserEmail;
// import id.ac.pnb.siakad.user.domain.model.UserModel;
// import lombok.RequiredArgsConstructor;
//
// @RequiredArgsConstructor
// public class EnsureUserExistsUseCase {
//
// private final UserQueryGateway userGateway;
//
// public UserModel execute(String email) {
// return userGateway.findByEmail(new UserEmail(email)).orElseThrow(() -> new
// UserEmailNotFoundException(email));
// }
// }
