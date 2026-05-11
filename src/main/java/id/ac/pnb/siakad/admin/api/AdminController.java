package id.ac.pnb.siakad.admin.api;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import id.ac.pnb.siakad.admin.api.dto.AdminRegisterRequest;
import id.ac.pnb.siakad.admin.application.RegisterLecturerUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/admin/lecturers")
@RequiredArgsConstructor
@Slf4j
public class AdminController {

  private final RegisterLecturerUseCase registerLecturerUseCase;

  @PostMapping("/register")
  public ResponseEntity<?> registerLecturer(@RequestBody AdminRegisterRequest request) {
    log.info("Admin is registering a new lecturer: {}", request.getNip());

    try {
      // TODO: should detect @pnb.ac.id domain from .getEmail() instead of hardcoded
      String email = request.getNip() + "@pnb.ac.id"; // Format from old controller
      registerLecturerUseCase.execute(new RegisterLecturerUseCase.RegisterLecturerCommand(
          request.getNip(),
          request.getName(),
          request.getRole(),
          email));

      return ResponseEntity.ok(Map.of(
          "message", "Lecturer registered successfully. Enrollment credentials sent to email.",
          "nip", request.getNip()));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
  }
}
