package id.ac.pnb.siakad.shared.api.dto;

import java.util.List;

public record ErrorResponse(
    String message,
    int statusCode,
    List<String> errors) {
}
