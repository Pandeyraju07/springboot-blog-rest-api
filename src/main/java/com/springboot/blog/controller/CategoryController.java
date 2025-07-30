package com.springboot.blog.controller;

import com.springboot.blog.dto.*;
import com.springboot.blog.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping("/create")
    public ApiResponse create(@Valid @RequestBody CategoryReqDto dto) {
        return categoryService.createCategory(dto);
    }

    @GetMapping("/all")
    public ApiResponse getAll() {
        return categoryService.getAllCategories();
    }

    @GetMapping("/{id}")
    public ApiResponse getById(@PathVariable Long id) {
        return categoryService.getCategoryById(id);
    }

    @PutMapping("/update/{id}")
    public ApiResponse update(@PathVariable Long id, @Valid @RequestBody CategoryReqDto dto) {
        return categoryService.updateCategory(dto, id);
    }

    @DeleteMapping("/delete/{id}")
    public ApiResponse delete(@PathVariable Long id) {
        return categoryService.deleteCategoryById(id);
    }
}
