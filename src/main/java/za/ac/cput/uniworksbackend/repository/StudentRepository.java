package za.ac.cput.uniworksbackend.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import za.ac.cput.uniworksbackend.domain.Student;

public interface StudentRepository extends JpaRepository<Student, Long>, JpaSpecificationExecutor<Student> {

    /** Loads each student's user in the same query (instead of one extra query per student). */
    @Override
    @EntityGraph(attributePaths = {"user"})
    Page<Student> findAll(Specification<Student> spec, Pageable pageable);
}

