package id.ac.pnb.siakad.fabric.application.dto;

public record EncryptedData(
    String ciphertext,
    String iv,
    String tag
) {}
