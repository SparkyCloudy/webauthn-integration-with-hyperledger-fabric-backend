package id.ac.pnb.siakad.auth.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RenamePasskeyRequest(
    @NotBlank(message = "device_label is required")
    @Size(max = 40, message = "device_label must not exceed 40 characters")
    String device_label
) {}
