package com.antidev.be.serviceImpl;

import com.antidev.be.dto.request.community.CreateCategoryRequest;
import com.antidev.be.dto.request.community.UpdateCategoryRequest;
import com.antidev.be.dto.response.community.CategoryResponse;
import com.antidev.be.entity.Category;
import com.antidev.be.entity.User;
import com.antidev.be.exception.AppException;
import com.antidev.be.exception.ErrorCode;
import com.antidev.be.mapper.CommunityMapper;
import com.antidev.be.repository.CategoryRepository;
import com.antidev.be.repository.UserRepository;
import com.antidev.be.security.CustomUserDetails;
import com.antidev.be.security.SecurityUtils;
import com.antidev.be.service.CategoryService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CategoryServiceImpl implements CategoryService {

    CategoryRepository categoryRepository;
    UserRepository userRepository;
    CommunityMapper communityMapper;

    @Override
    @Transactional
    public CategoryResponse createCategory(CreateCategoryRequest request) {
        requireActiveAdmin();

        String name = normalizeRequiredName(request.getName());
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new AppException(ErrorCode.CATEGORY_ALREADY_EXISTS);
        }

        Category category = Category.builder()
                .name(name)
                .description(normalizeOptionalText(request.getDescription()))
                .build();

        return communityMapper.toCategoryResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(communityMapper::toCategoryResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(UUID categoryId) {
        Category category = getCategory(categoryId);
        return communityMapper.toCategoryResponse(category);
    }

    @Override
    @Transactional
    public CategoryResponse updateCategory(UUID categoryId, UpdateCategoryRequest request) {
        requireActiveAdmin();

        Category category = getCategory(categoryId);

        if (request.getName() != null) {
            String name = normalizeRequiredName(request.getName());
            categoryRepository.findByNameIgnoreCase(name)
                    .filter(existing -> !existing.getCategoryId().equals(categoryId))
                    .ifPresent(existing -> {
                        throw new AppException(ErrorCode.CATEGORY_ALREADY_EXISTS);
                    });
            category.setName(name);
        }

        if (request.getDescription() != null) {
            category.setDescription(normalizeOptionalText(request.getDescription()));
        }

        return communityMapper.toCategoryResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public void deleteCategory(UUID categoryId) {
        requireActiveAdmin();

        Category category = getCategory(categoryId);
        try {
            categoryRepository.delete(category);
            categoryRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }
    }

    private Category getCategory(UUID categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));
    }

    private String normalizeRequiredName(String name) {
        if (!StringUtils.hasText(name)) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }
        return name.trim();
    }

    private String normalizeOptionalText(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private User requireActiveAdmin() {
        CustomUserDetails currentUserDetails = SecurityUtils.requireCurrentUser();
        User currentUser = userRepository.findByUserId(currentUserDetails.getUserId());

        if (currentUser == null) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }
        if (!currentUser.isActive()) {
            throw new AppException(ErrorCode.ACCOUNT_INACTIVE);
        }
        if (currentUser.getRole() == null
                || !"ADMIN".equalsIgnoreCase(currentUser.getRole().getRoleName())) {
            throw new AppException(ErrorCode.FORBIDDEN);
        }
        return currentUser;
    }
}
