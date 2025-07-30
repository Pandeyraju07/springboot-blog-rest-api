package com.springboot.blog.service;

import com.springboot.blog.dto.ApiResponse;
import com.springboot.blog.dto.CategoryReqDto;

public interface CategoryService {

    ApiResponse createCategory(CategoryReqDto dto);

    ApiResponse getAllCategories();

    ApiResponse getCategoryById(Long id);

    ApiResponse updateCategory(CategoryReqDto dto, Long id);

    ApiResponse deleteCategoryById(Long id);
}
