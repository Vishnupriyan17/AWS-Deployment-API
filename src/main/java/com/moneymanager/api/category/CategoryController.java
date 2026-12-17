package com.moneymanager.api.category;

import com.moneymanager.api.category.dto.CategoryRequest;
import com.moneymanager.api.util.CurrentUser;
import com.moneymanager.api.util.Response;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/category")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/get-all")
    public ResponseEntity<Response<List<CategoryEntity>>> getAll() {
        return Response.ok("Fetched categories successfully", categoryService.getAll(CurrentUser.id()));
    }

    @PostMapping("/create")
    public ResponseEntity<Response<CategoryEntity>> create(@Valid @RequestBody CategoryRequest request) {
        return Response.ok("Category created successfully", categoryService.create(CurrentUser.id(), request));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Response<CategoryEntity>> update(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        return Response.ok("Category updated successfully", categoryService.update(id, CurrentUser.id(), request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Response<Void>> delete(@PathVariable Long id) {
        categoryService.delete(id, CurrentUser.id());
        return Response.ok("Category deleted successfully", null);
    }
}
