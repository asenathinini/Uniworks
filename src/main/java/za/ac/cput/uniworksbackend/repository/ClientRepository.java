package za.ac.cput.uniworksbackend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import za.ac.cput.uniworksbackend.domain.Client;

public interface ClientRepository extends JpaRepository<Client, Long> {
}
