package ua.chernihiv.rgr.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.chernihiv.rgr.model.InitFlag;

public interface InitFlagRepository extends JpaRepository<InitFlag, Long> {
}
