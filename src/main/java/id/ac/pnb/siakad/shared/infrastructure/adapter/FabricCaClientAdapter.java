// package id.ac.pnb.siakad.shared.infrastructure.adapter;
//
// import org.springframework.stereotype.Component;
//
// import id.ac.pnb.siakad.shared.application.gateway.FabricCaGateway;
// import id.ac.pnb.siakad.shared.infrastructure.service.FabricCaClientService;
// import lombok.RequiredArgsConstructor;
//
// @Component
// @RequiredArgsConstructor
// public class FabricCaClientAdapter implements FabricCaGateway {
//
// private final FabricCaClientService fabricCaClientService;
//
// @Override
// public String registerUser(String enrollmentId, String role) {
// return fabricCaClientService.registerUser(enrollmentId, role);
// }
//
// @Override
// public String enrollUser(String enrollmentId, String enrollmentSecret, String
// csrPem) {
// return fabricCaClientService.enrollUser(enrollmentId, enrollmentSecret,
// csrPem);
// }
// }
