package id.ac.pnb.siakad.user.application.port;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import id.ac.pnb.siakad.user.application.dto.UserProfile;
import id.ac.pnb.siakad.user.domain.UserEmail;

public interface UserQueryGateway {

  UserProfile findById(UUID id);

  Optional<UserProfile> findByEmail(UserEmail email);

  Optional<List<UserProfile>> findAll(int page, int pageSize);
}
