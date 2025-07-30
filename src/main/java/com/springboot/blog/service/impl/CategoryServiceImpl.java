package com.springboot.blog.service.impl;

import com.springboot.blog.dto.*;
import com.springboot.blog.entity.Category;
import com.springboot.blog.exception.ResourceNotFoundException;
import com.springboot.blog.repository.CategoryRepository;
import com.springboot.blog.service.CategoryService;
import com.springboot.blog.service.GenericService;
import com.springboot.blog.util.*;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.*;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final GenericService genericService;
    private final Logger logger = LogManager.getLogger(CategoryServiceImpl.class);

    @Override
    public ApiResponse createCategory(CategoryReqDto dto) {
        try {
            Category category = genericService.toCategoryEntity(dto);
            category.setActive(true);
            categoryRepository.save(category);
            return ApiResponseUtil.success("Category created", null);
        } catch (Exception e) {
            UtilServices.programLog(logger, LogTypes.ERROR, "createCategory()", PrintTypes.REQUEST, e.toString());
            return ApiResponseUtil.error("Error creating category: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse getAllCategories() {
        try {
            List<Category> categories = categoryRepository.findByIsActiveTrue();
            List<CategoryResDto> resDtos = categories.stream()
                    .map(genericService::toCategoryDto).toList();
            return ApiResponseUtil.success("Categories fetched", resDtos);
        } catch (Exception e) {
            UtilServices.programLog(logger, LogTypes.ERROR, "getAllCategories()", PrintTypes.REQUEST, e.toString());
            return ApiResponseUtil.error("Error fetching categories: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse getCategoryById(Long id) {
        try {
            Category category = categoryRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
            return ApiResponseUtil.success("Category found", genericService.toCategoryDto(category));
        } catch (Exception e) {
            UtilServices.programLog(logger, LogTypes.ERROR, "getCategoryById()", PrintTypes.REQUEST, e.toString());
            return ApiResponseUtil.error("Error fetching category: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse updateCategory(CategoryReqDto dto, Long id) {
        try {
            Category category = categoryRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
            category.setName(dto.getName());
            category.setDescription(dto.getDescription());
            category.setUpdatedBy(dto.getUpdatedBy());
            categoryRepository.save(category);
            return ApiResponseUtil.success("Category updated", null);
        } catch (Exception e) {
            UtilServices.programLog(logger, LogTypes.ERROR, "updateCategory()", PrintTypes.REQUEST, e.toString());
            return ApiResponseUtil.error("Error updating category: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse deleteCategoryById(Long id) {
        try {
            Category category = categoryRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
            category.setActive(false);
            categoryRepository.save(category);
            return ApiResponseUtil.success("Category deleted", null);
        } catch (Exception e) {
            UtilServices.programLog(logger, LogTypes.ERROR, "deleteCategoryById()", PrintTypes.REQUEST, e.toString());
            return ApiResponseUtil.error("Error deleting category: " + e.getMessage());
        }
    }
}
