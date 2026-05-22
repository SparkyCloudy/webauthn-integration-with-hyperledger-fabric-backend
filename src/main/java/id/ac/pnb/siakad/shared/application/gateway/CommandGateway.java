package id.ac.pnb.siakad.shared.application.gateway;

import java.util.UUID;

public interface CommandGateway<DomainModel> {

  void create(DomainModel model);

  void delete(UUID id);
}
