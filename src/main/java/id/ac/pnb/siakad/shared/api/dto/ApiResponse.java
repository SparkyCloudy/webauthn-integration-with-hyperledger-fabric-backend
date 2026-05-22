package id.ac.pnb.siakad.shared.api.dto;

import lombok.Getter;

@Getter
public class ApiResponse<T> extends StandardResponse {

  private final T data;

  public ApiResponse(String message, T data) {
    super(message);
    this.data = data;
  }
}
