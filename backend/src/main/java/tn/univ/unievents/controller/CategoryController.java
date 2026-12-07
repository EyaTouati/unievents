package tn.univ.unievents.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.univ.unievents.dto.category.CategoryRequest;
import tn.univ.unievents.dto.category.CategoryResponse;
import tn.univ.unievents.dto.event.EventResponse;
import tn.univ.unievents.service.CategoryService;
import tn.univ.unievents.service.EventService;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;
    private final EventService eventService;

    public CategoryController(CategoryService categoryService, EventService eventService) {
        this.categoryService = categoryService;
        this.eventService = eventService;
    }

    @GetMapping
    public List<CategoryResponse> list() {
        return categoryService.list().stream().map(CategoryResponse::from).toList();
    }

    @GetMapping("/{id}")
    public CategoryResponse get(@PathVariable Long id) {
        return CategoryResponse.from(categoryService.findById(id));
    }

    /** Événements d'une catégorie (endpoint qui exploite l'association bidirectionnelle). */
    @GetMapping("/{id}/events")
    public List<EventResponse> events(@PathVariable Long id) {
        return categoryService.eventsOf(id).stream()
                .map(e -> EventResponse.from(e, eventService.takenPlaces(e.getId())))
                .toList();
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> create(@RequestParam Long userId, @Valid @RequestBody CategoryRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CategoryResponse.from(categoryService.create(userId, req)));
    }

    @PutMapping("/{id}")
    public CategoryResponse update(@RequestParam Long userId, @PathVariable Long id,
                                   @Valid @RequestBody CategoryRequest req) {
        return CategoryResponse.from(categoryService.update(userId, id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@RequestParam Long userId, @PathVariable Long id) {
        categoryService.delete(userId, id);
        return ResponseEntity.noContent().build();
    }
}
