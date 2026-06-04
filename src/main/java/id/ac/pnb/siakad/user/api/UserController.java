package id.ac.pnb.siakad.user.api;

import java.security.Principal;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import id.ac.pnb.siakad.shared.api.dto.ApiResponse;
import id.ac.pnb.siakad.shared.application.port.LoggerGateway;
import id.ac.pnb.siakad.user.api.dto.UserRegisterRequest;
import id.ac.pnb.siakad.user.application.dto.UserProfile;
import id.ac.pnb.siakad.user.application.usecases.PreRegisterUserUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Validated
public class UserController {

  private final LoggerGateway loggerGateway;
  private final PreRegisterUserUseCase registerUserUseCase;

  @PostMapping
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<ApiResponse<UserProfile>> registerUser(Principal principal,
      @Valid @RequestBody UserRegisterRequest request) {
    loggerGateway.info("Admin registering user: {}", request.email());
    var result = registerUserUseCase.execute(request.email(), request.role());
    var response = new ApiResponse<>("User pre-registration successfully", result);

    return ResponseEntity.ok(response);
  }

  @GetMapping("/me")
  public ResponseEntity<?> getCurrentUser(Principal principal) {
    loggerGateway.info("Fetching current user info for: {}", principal.getName());
    // var user = userQueryDao.findByEmail(new UserEmail(principal.getName()))
    // .orElseThrow(() -> new RuntimeException("User not found"));
    // return ResponseEntity.ok(new UserResponse(user.getId(),
    // user.getEmail().getValue(), user.getRole().name()));
    return ResponseEntity.ok("Current user info");
  }

}
