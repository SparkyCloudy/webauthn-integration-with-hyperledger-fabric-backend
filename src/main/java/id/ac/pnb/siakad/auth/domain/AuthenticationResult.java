package id.ac.pnb.siakad.auth.domain;

import java.util.Optional;

public record AuthenticationResult(
    boolean success,
    String userHandle,
    Optional<byte[]> entropy) {
}
