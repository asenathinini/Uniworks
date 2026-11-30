package za.ac.cput.uniworksbackend.controller;

import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import za.ac.cput.uniworksbackend.domain.Category;
import za.ac.cput.uniworksbackend.domain.Skill;
import za.ac.cput.uniworksbackend.dto.Dtos.*;
import za.ac.cput.uniworksbackend.exception.ApiException;
import za.ac.cput.uniworksbackend.repository.CategoryRepository;
import za.ac.cput.uniworksbackend.repository.SkillRepository;
import za.ac.cput.uniworksbackend.security.AuthContext;
import za.ac.cput.uniworksbackend.service.DtoMapper;

import java.util.List;
import java.util.concurrent.TimeUnit;


@RestController
@RequestMapping("/uniworks")
public class CatalogController {

    private final CategoryRepository categories;
    private final SkillRepository skills;
    private final DtoMapper mapper;

    public CatalogController(CategoryRepository categories, SkillRepository skills, DtoMapper mapper) {
        this.categories = categories;
        this.skills = skills;
        this.mapper = mapper;
    }



    @GetMapping("/category")
    public ResponseEntity<List<CategoryDto>> categories() {
        // These lists change rarely: let the browser reuse them for a minute.
        return ResponseEntity.ok().cacheControl(CacheControl.maxAge(60, TimeUnit.SECONDS))
                .body(categories.findAll().stream().map(mapper::category).toList());
    }

    @PostMapping("/category")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryDto createCategory(@Valid @RequestBody NameRequest r) {
        AuthContext.requireAdmin();
        return mapper.category(categories.save(new Category.Builder()
                .setCategoryName(r.name().trim()).setDescription(r.description()).build()));
    }

    @PutMapping("/category/{id}")
    public CategoryDto updateCategory(@PathVariable Long id, @Valid @RequestBody NameRequest r) {
        AuthContext.requireAdmin();
        Category existing = categories.findById(id).orElseThrow(() -> ApiException.notFound("Category not found"));
        return mapper.category(categories.save(new Category.Builder().copy(existing)
                .setCategoryName(r.name().trim()).setDescription(r.description()).build()));
    }

    @DeleteMapping("/category/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable Long id) {
        AuthContext.requireAdmin();
        if (!categories.existsById(id)) {
            throw ApiException.notFound("Category not found");
        }
        categories.deleteById(id); // 409 via handler if still used by jobs/students
    }



    @GetMapping("/skill")
    public ResponseEntity<List<SkillDto>> skills() {
        return ResponseEntity.ok().cacheControl(CacheControl.maxAge(60, TimeUnit.SECONDS))
                .body(skills.findAll().stream().map(mapper::skill).toList());
    }

    @PostMapping("/skill")
    @ResponseStatus(HttpStatus.CREATED)
    public SkillDto createSkill(@Valid @RequestBody NameRequest r) {
        AuthContext.requireAdmin();
        return mapper.skill(skills.save(new Skill.Builder()
                .setSkillName(r.name().trim()).setDescription(r.description()).build()));
    }

    @PutMapping("/skill/{id}")
    public SkillDto updateSkill(@PathVariable Long id, @Valid @RequestBody NameRequest r) {
        AuthContext.requireAdmin();
        Skill existing = skills.findById(id).orElseThrow(() -> ApiException.notFound("Skill not found"));
        return mapper.skill(skills.save(new Skill.Builder().copy(existing)
                .setSkillName(r.name().trim()).setDescription(r.description()).build()));
    }

    @DeleteMapping("/skill/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSkill(@PathVariable Long id) {
        AuthContext.requireAdmin();
        if (!skills.existsById(id)) {
            throw ApiException.notFound("Skill not found");
        }
        skills.deleteById(id);
    }

    @PostMapping("/skill/suggest")
    @ResponseStatus(HttpStatus.CREATED)
    public SkillDto createSkillSuggestion(@Valid @RequestBody NameRequest r) {
        var auth = AuthContext.require();

        if (!auth.isClient()) {
            throw ApiException.forbidden("Only clients can add skills while posting jobs");
        }

        String name = r.name().trim();

        if (name.isEmpty()) {
            throw ApiException.badRequest("Skill name is required");
        }

        return mapper.skill(
                skills.findBySkillNameIgnoreCase(name)
                        .orElseGet(() -> {
                            try {
                                return skills.save(new Skill.Builder()
                                        .setSkillName(name)
                                        .setDescription(null)
                                        .build());
                            } catch (org.springframework.dao.DataIntegrityViolationException e) {
                                return skills.findBySkillNameIgnoreCase(name)
                                        .orElseThrow(() -> e);
                            }
                        })
        );
    }
}

