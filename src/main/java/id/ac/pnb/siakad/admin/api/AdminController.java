// package id.ac.pnb.siakad.admin.api;
//
// import java.security.Principal;
//
// import org.springframework.http.HttpStatus;
// import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.RequestBody;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;
//
// import id.ac.pnb.siakad.admin.api.dto.AdminRegisterUserRequest;
// import id.ac.pnb.siakad.admin.api.dto.AdminRegisterUserResponse;
// import id.ac.pnb.siakad.admin.application.RegisterUserUseCase;
// import jakarta.validation.Valid;
// import lombok.RequiredArgsConstructor;
// import lombok.extern.slf4j.Slf4j;
//
// @RestController
// @RequestMapping("/api/admin/users")
// @RequiredArgsConstructor
// @Slf4j
// public class AdminController {
//
// private final RegisterUserUseCase registerUserUseCase;
//
// @PostMapping
// public ResponseEntity<AdminRegisterUserResponse> registerUser(
// Principal principal,
// @Valid @RequestBody AdminRegisterUserRequest request) {
// log.info("Admin registering user: {}", request.email());
//
// RegisterUserUseCase.RegisterUserResult result = registerUserUseCase.execute(
// new RegisterUserUseCase.RegisterUserCommand(
// principal.getName(),
// request.email(),
// request.role()));
//
// return ResponseEntity.status(HttpStatus.CREATED).body(
// new AdminRegisterUserResponse(
// result.status(),
// result.email(),
// result.role(),
// result.enrollmentId(),
// result.credentialDispatchStatus(),
// result.message()));
// }
// }
