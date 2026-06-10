package com.antidev.be.service;

import com.antidev.be.dto.request.community.CreateCategoryRequest;
import com.antidev.be.dto.request.community.UpdateCategoryRequest;
import com.antidev.be.dto.response.community.CategoryResponse;

import java.util.List;
import java.util.UUID;

public interface CategoryService {

    CategoryResponse createCategory(CreateCategoryRequest request);

    List<CategoryResponse> getAllCategories();

    CategoryResponse getCategoryById(UUID categoryId);

    CategoryResponse updateCategory(UUID categoryId, UpdateCategoryRequest request);

    void deleteCategory(UUID categoryId);
}
