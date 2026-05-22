package id.ac.pnb.siakad.shared.api;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
@Slf4j
@Validated
public class TestController {

  @GetMapping
  public String testEndpoint() {
    log.info("Test endpoint accessed");
    return "Hello, this is a test endpoint!";
  }
}
