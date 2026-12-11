package com.example.BlogApplication.service;

import com.example.BlogApplication.dto.CategoryRequest;
import com.example.BlogApplication.dto.CategoryResponse;
import com.example.BlogApplication.entity.Category;
import com.example.BlogApplication.exception.CategoryInUseException;
import com.example.BlogApplication.exception.DuplicateNameException;
import com.example.BlogApplication.exception.ResourceNotFoundException;
import com.example.BlogApplication.repository.BlogRepository;
import com.example.BlogApplication.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final BlogRepository blogRepository;
    private final ModelMapper mapper;
    private Category getById(UUID id){
       return categoryRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Category not Found"+id));
    }
    public CategoryResponse createCategory(CategoryRequest request){
        if (categoryRepository.existsByName(request.getName())) {
            throw new DuplicateNameException("Category already exists");
        }
        Category category = new Category();
        category.setName(request.getName());
        Category cat = categoryRepository.save(category);
        return response(cat);
    }
    public Page<CategoryResponse> getAllCategories(Pageable pageable){
        Page<Category> cat = categoryRepository.findAll(pageable);
        return cat.map(this::response);
    }
    public CategoryResponse updateCategory(UUID id,CategoryRequest request){
        Category category = getById(id);
        if(!category.getName().equalsIgnoreCase(request.getName())&& categoryRepository.existsByName(request.getName())){
            throw new DuplicateNameException("category already exists");
        }
        category.setName(request.getName());
        Category category1 = categoryRepository.save(category);
        return response(category1);
    }
    public void deleteCategory (UUID id){
        Category category = getById(id);
        if (blogRepository.existsByCategory_Id(id)) {
            throw new CategoryInUseException("Cannot delete category because it is assigned to blogs");
        }
        categoryRepository.delete(category);
    }
    private CategoryResponse response(Category cat) {
        return mapper.map(cat,CategoryResponse.class);

    }
}
