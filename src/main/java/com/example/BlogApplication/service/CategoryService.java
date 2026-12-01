package com.example.BlogApplication.service;

import com.example.BlogApplication.dto.CategoryRequest;
import com.example.BlogApplication.dto.CategoryResponse;
import com.example.BlogApplication.entity.Category;
import com.example.BlogApplication.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    public CategoryResponse createCategory(CategoryRequest request){
        Category category = new Category();
        category.setName(request.getName());
        Category cat = categoryRepository.save(category);
        return response(cat);
    }
    public Page<CategoryResponse> getAllCategories(Pageable pageable){
        Page<Category> cat = categoryRepository.findAll(pageable);
        return cat.map(this::response);
    }
    private CategoryResponse response(Category cat) {
        CategoryResponse categoryResponse = new CategoryResponse();
        categoryResponse.setId(cat.getId());
        categoryResponse.setName(cat.getName());
        return categoryResponse;

    }
}
