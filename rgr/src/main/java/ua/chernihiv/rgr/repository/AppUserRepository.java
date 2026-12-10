package ua.chernihiv.rgr.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.chernihiv.rgr.model.AppUser;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsername(String username);
}
