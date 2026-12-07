package tn.univ.unievents.dto.category;

import tn.univ.unievents.model.Category;

public record CategoryResponse(Long id, String name, String description) {

    public static CategoryResponse from(Category c) {
        return new CategoryResponse(c.getId(), c.getName(), c.getDescription());
    }
}
