package za.ac.cput.uniworksbackend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import za.ac.cput.uniworksbackend.domain.ResidentialArea;
import java.util.List;
import java.util.Optional;

public interface ResidentialAreaRepository extends JpaRepository<ResidentialArea, Long> {
    List<ResidentialArea> findByActiveTrueAndCityOrderByAreaNameAsc(String city);
    Optional<ResidentialArea> findByAreaIdAndActiveTrue(Long areaId);
    Optional<ResidentialArea> findByAreaNameIgnoreCaseAndCity(String areaName, String city);
}
