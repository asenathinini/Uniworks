package za.ac.cput.uniworksbackend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import za.ac.cput.uniworksbackend.domain.Skill;

import java.util.Optional;

public interface SkillRepository extends JpaRepository<Skill, Long> {
    Optional<Skill> findBySkillNameIgnoreCase(String skillName);
}