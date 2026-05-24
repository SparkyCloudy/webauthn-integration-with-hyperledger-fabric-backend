package id.ac.pnb.siakad.shared.api.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public abstract class StandardResponse {

  private final String message;
}
