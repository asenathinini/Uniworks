package za.ac.cput.uniworksbackend.repository;


import za.ac.cput.uniworksbackend.domain.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
