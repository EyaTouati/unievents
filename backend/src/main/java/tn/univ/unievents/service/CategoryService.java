package tn.univ.unievents.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.univ.unievents.dto.category.CategoryRequest;
import tn.univ.unievents.model.Category;
import tn.univ.unievents.model.Event;
import tn.univ.unievents.model.Role;
import tn.univ.unievents.exception.BusinessException;
import tn.univ.unievents.exception.ResourceNotFoundException;
import tn.univ.unievents.repository.CategoryRepository;
import tn.univ.unievents.repository.EventRepository;

import java.util.ArrayList;
import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final EventRepository eventRepository;
    private final CurrentUserService currentUserService;

    public CategoryService(CategoryRepository categoryRepository, EventRepository eventRepository,
                           CurrentUserService currentUserService) {
        this.categoryRepository = categoryRepository;
        this.eventRepository = eventRepository;
        this.currentUserService = currentUserService;
    }

    public List<Category> list() {
        return categoryRepository.findAllByOrderByNameAsc();
    }

    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Catégorie introuvable"));
    }

    /**
     * Événements d'une catégorie : on parcourt l'association bidirectionnelle
     * category.getEvents() (côté @OneToMany(mappedBy = "category")).
     */
    @Transactional(readOnly = true)
    public List<Event> eventsOf(Long id) {
        Category c = findById(id);
        return new ArrayList<>(c.getEvents());
    }

    @Transactional
    public Category create(Long adminId, CategoryRequest req) {
        currentUserService.requireRole(adminId, Role.ADMIN);
        if (categoryRepository.existsByNameIgnoreCase(req.name().trim())) {
            throw new BusinessException("Cette catégorie existe déjà");
        }
        Category c = new Category();
        c.setName(req.name().trim());
        c.setDescription(req.description());
        return categoryRepository.save(c);
    }

    @Transactional
    public Category update(Long adminId, Long id, CategoryRequest req) {
        currentUserService.requireRole(adminId, Role.ADMIN);
        Category c = findById(id);
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(req.name().trim(), id)) {
            throw new BusinessException("Cette catégorie existe déjà");
        }
        c.setName(req.name().trim());
        c.setDescription(req.description());
        return categoryRepository.save(c);
    }

    /** Règle C1 : une catégorie utilisée ne peut pas être supprimée. */
    @Transactional
    public void delete(Long adminId, Long id) {
        currentUserService.requireRole(adminId, Role.ADMIN);
        Category c = findById(id);
        if (eventRepository.existsByCategoryId(id)) {
            throw new BusinessException("Cette catégorie est utilisée par des événements");   // C1
        }
        categoryRepository.delete(c);
    }
}
