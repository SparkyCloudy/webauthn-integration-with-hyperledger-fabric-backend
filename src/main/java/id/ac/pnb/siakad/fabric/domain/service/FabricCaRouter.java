package id.ac.pnb.siakad.fabric.domain.service;

import id.ac.pnb.siakad.fabric.domain.model.FabricCaRoute;

public class FabricCaRouter {

  public FabricCaRoute route(String role) {
    if (role == null || role.isBlank()) {
      throw new IllegalArgumentException("User role cannot be empty for Fabric CA routing");
    }

    return switch (role.toUpperCase()) {
      case "STUDENT" -> new FabricCaRoute("JTI", "jti");
      case "LECTURER" -> new FabricCaRoute("JTI", "jti");
      case "ADMIN" -> new FabricCaRoute("Puskom", "puskom");
      default -> throw new IllegalArgumentException("Unsupported user role for Fabric CA routing: " + role);
    };
  }
}
