package id.ac.pnb.siakad.user.application.dto;

import java.util.UUID;

public record UserProfile(
    UUID id,
    String email,
    String displayName,
    String picture,
    String role) {
}
