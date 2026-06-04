package id.ac.pnb.siakad.auth.api.dto;

import java.time.Instant;

public record PasskeySummary(
    String credential_id,
    String device_label,
    Instant created_at,
    Instant last_used_at,
    boolean is_current_device,
    String aaguid
) {}
