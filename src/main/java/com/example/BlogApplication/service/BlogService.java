package com.example.BlogApplication.service;

import com.example.BlogApplication.dto.BlogRequest;
import com.example.BlogApplication.dto.BlogResponse;
import com.example.BlogApplication.dto.CachedBlogResponse;
import com.example.BlogApplication.dto.TagResponse;
import com.example.BlogApplication.entity.*;
import com.example.BlogApplication.exception.ResourceNotFoundException;
import com.example.BlogApplication.repository.*;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class BlogService {
    private final BlogRepository blogRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final ModelMapper mapper;
    private final UserRepository userRepository;
    private final FavouriteRepository favouriteRepository;
    private final BlogLikeRepository blogLikeRepository;
    private  final FileStorageService fileStorageService;
    private final BlogCacheService blogCacheService;

    private Blog findById(UUID id){
       return blogRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Blog not found: " + id));
    }
    private void checkBlogVisibility(Blog blog) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        boolean isAuthorOrAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equalsIgnoreCase("ROLE_AUTHOR") || authority.getAuthority().equalsIgnoreCase("ROLE_ADMIN"));
        boolean isOwner = email.equalsIgnoreCase(blog.getUser().getEmail());
        if (blog.getBlogStatus() != BlogStatus.PUBLISHED && !(isAuthorOrAdmin && isOwner)) {
            throw new AccessDeniedException("You are not allowed to view this blog");
        }
    }
    private Category getCategoriesName (String name){
        return categoryRepository.findByName(name).orElseThrow(()->new ResourceNotFoundException("Category not found: "+ name));
    }

    private Set<Tag> getTag(Set<UUID> tagId){
        Set<Tag> tags = new HashSet<>();
        if(tagId==null){
            return tags;
        }
        for(UUID id : tagId){
            tags.add(tagRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Tag not found: "+id)));
        }
       return tags;
    }
    private void checkBlogOwner(Blog blog) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        if(!email.equalsIgnoreCase(blog.getUser().getEmail())){
            throw new AccessDeniedException("You can only manage your own blogs");

        }
    }
    private BlogResponse populateDynamicFields(BlogResponse response, UUID id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        response.setFavCount(favouriteRepository.countByBlog_Id(id));
        response.setFav(favouriteRepository.existsByUser_IdAndBlog_Id(user.getId(), id));
        response.setLikes(blogLikeRepository.countByBlog_Id(id));
        response.setLiked(blogLikeRepository.existsByUser_IdAndBlog_Id(user.getId(), id));
        return response;
    }
    public BlogResponse response (Blog blog){
        BlogResponse blogResponse = mapper.map(blog,BlogResponse.class);
        blogResponse.setCategory(blog.getCategory().getName());
        blogResponse.setAuthor(blog.getUser().getName());
        blogResponse.setFavCount(favouriteRepository.countByBlog_Id(blog.getId()));
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        boolean isFav = favouriteRepository.existsByUser_IdAndBlog_Id(user.getId(), blog.getId());
        blogResponse.setFav(isFav);
        blogResponse.setTags(blog.getTags()
                .stream()
                .map(tag -> mapper.map(tag,TagResponse.class))
                .collect(Collectors.toSet()
                ));
        blogResponse.setLikes(blogLikeRepository.countByBlog_Id(blog.getId()));
        boolean user1 = blogLikeRepository.existsByUser_IdAndBlog_Id(user.getId(), blog.getId());
        blogResponse.setLiked(user1);
        return blogResponse;
    }

    public BlogResponse createBlog(BlogRequest request,String imageName){
        Blog blog = new Blog();
        blog.setTitle(request.getTitle());
        blog.setContent(request.getContent());
        blog.setCoverImagePath(imageName);
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user =userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("Email not found: "));
        blog.setUser(user);
        Category category = getCategoriesName(request.getCategory());
        blog.setCategory(category);
        if(request.getBlogStatus()==null){
            blog.setBlogStatus(BlogStatus.DRAFT);
        }
        else {
            blog.setBlogStatus(request.getBlogStatus());
        }
        blog.setTags(getTag(request.getTagIds()));
        Blog blog1 = blogRepository.save(blog);
        return response(blog1);
    }
    public Page<BlogResponse> getALLBlogsSort(Pageable pageable){
        Authentication authentication= SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        boolean isAuthorOrAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority->authority.getAuthority().equalsIgnoreCase("ROLE_AUTHOR")||authority.getAuthority().equalsIgnoreCase("ROLE_ADMIN"));
        Page<Blog> blog ;
        if(isAuthorOrAdmin){
            blog=blogRepository.findVisibleBlogsForAuthor(BlogStatus.PUBLISHED,BlogStatus.DRAFT,email,pageable);
        }else {
            blog = blogRepository.findByBlogStatus(BlogStatus.PUBLISHED,pageable);
        }
        return blog.map(this::response);
    }

    public BlogResponse getBlogById(UUID id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        BlogAccessInfo accessInfo = blogRepository.findAccessInfoById(id).orElseThrow(() -> new ResourceNotFoundException("Blog not found: " + id));
        if (accessInfo.getBlogStatus() != BlogStatus.PUBLISHED) {
            Blog blog = findById(id);
            checkBlogVisibility(blog);
            return response(blog);
        }
        boolean isOwner = email.equalsIgnoreCase(accessInfo.getOwnerEmail());
        if (!isOwner) {
            blogRepository.incrementViews(id);
            accessInfo = blogRepository.findAccessInfoById(id).orElseThrow(() -> new ResourceNotFoundException("Blog not found: " + id));
        }
        CachedBlogResponse cached = blogCacheService.getPublishedBlog(id);
        BlogResponse blogResponse = mapper.map(cached, BlogResponse.class);
        blogResponse.setViews(accessInfo.getViews());
        blogResponse.setBlogStatus(BlogStatus.PUBLISHED);
        return populateDynamicFields(blogResponse, id);
    }
    @CacheEvict (value = "publishedBlogs",key ="#id" )
    public BlogResponse updateBlog(UUID id, BlogRequest blogRequest, MultipartFile image) {
        Blog blog = findById(id);
        checkBlogOwner(blog);
        String oldImage = blog.getCoverImagePath();
        String imageName = null;
        if (image != null && !image.isEmpty()) {
            imageName = fileStorageService.store(image);
            blog.setCoverImagePath(imageName);
        }
        blog.setTitle(blogRequest.getTitle());
        blog.setContent(blogRequest.getContent());
        Category category = getCategoriesName(blogRequest.getCategory());
        blog.setCategory(category);
        if (blogRequest.getBlogStatus() != null) {
            blog.setBlogStatus(blogRequest.getBlogStatus());
        }
        blog.setTags(getTag(blogRequest.getTagIds()));
        Blog blog1 = blogRepository.save(blog);
        if (imageName != null && oldImage != null) {
            fileStorageService.delete(oldImage);
        }
        return response(blog1);
    }
    @CacheEvict(value = "publishedBlogs", key = "#id")
    public void deleteBlog(UUID id) {
        Blog blog = findById(id);
        checkBlogOwner(blog);
        String imageName = blog.getCoverImagePath();
        blogRepository.delete(blog);
        fileStorageService.delete(imageName);
    }
    public Page<BlogResponse> getByCategory(String name,Pageable pageable){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        boolean isAuthorOrAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equalsIgnoreCase("ROLE_AUTHOR") || authority.getAuthority().equalsIgnoreCase("ROLE_ADMIN"));
        Page<Blog> blog;
        if(isAuthorOrAdmin){
            blog=blogRepository.findVisibleBlogsByCategory(BlogStatus.PUBLISHED,BlogStatus.DRAFT,email,name,pageable);
        }else {
            blog = blogRepository.findByCategoryNameAndBlogStatus(name,BlogStatus.PUBLISHED,pageable);
        }
        return blog.map(this::response);
    }
    public Page<BlogResponse> getByStatus(BlogStatus blogStatus,Pageable pageable){
        Authentication authentication=SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        boolean isAuthorOrAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equalsIgnoreCase("ROLE_AUTHOR") || authority.getAuthority().equalsIgnoreCase("ROLE_ADMIN"));
        Page<Blog> blog ;
        if (blogStatus.equals(BlogStatus.PUBLISHED)) {
            blog = blogRepository.findByBlogStatus(blogStatus,pageable);
        }
        else if (blogStatus.equals(BlogStatus.DRAFT)&& isAuthorOrAdmin) {
            blog=blogRepository.findByBlogStatusAndUser_Email(blogStatus,email,pageable);
        }
        else {
            blog=Page.empty(pageable);
        }
        return blog.map(this::response);
    }
    public Page<BlogResponse> getByTag(String tagName,Pageable pageable){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        boolean isAuthorOrAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equalsIgnoreCase("ROLE_AUTHOR") || authority.getAuthority().equalsIgnoreCase("ROLE_ADMIN"));
        Page<Blog> blog;
        if(isAuthorOrAdmin){
            blog=blogRepository.findVisibleBlogsByTag(BlogStatus.PUBLISHED,BlogStatus.DRAFT,email,tagName,pageable);
        }else {
            blog = blogRepository.findByTags_NameAndBlogStatus(tagName,BlogStatus.PUBLISHED,pageable);
        }
        return blog.map(this::response);
    }
    public Page<BlogResponse> searchBlogs (String keyword,Pageable pageable) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        boolean isAuthorOrAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equalsIgnoreCase("ROLE_AUTHOR") || authority.getAuthority().equalsIgnoreCase("ROLE_ADMIN"));
        Page<Blog> blog;
        if(isAuthorOrAdmin){
            blog=blogRepository.searchVisibleBlogsForAuthor(BlogStatus.PUBLISHED,BlogStatus.DRAFT,email,keyword,pageable);
        }else {
            blog = blogRepository.searchPublishedBlogs(BlogStatus.PUBLISHED,keyword,pageable);
        }
        return blog.map(this::response) ;
    }

    public BlogResponse markFavBlogs (UUID id){
        Authentication authentication =SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        User user= userRepository.findByEmail(email).orElseThrow(()->new ResourceNotFoundException("User not found"));
        Blog blog =findById(id);
        checkBlogVisibility(blog);
        if(favouriteRepository.existsByUser_IdAndBlog_Id(user.getId(), blog.getId())){
            return response(blog);
        }
        Favourite favourite = new Favourite();
        favourite.setUser(user);
        favourite.setBlog(blog);
        favouriteRepository.save(favourite);
        return response(blog);
    }
    public BlogResponse removeFromFav(UUID id){
        Authentication authentication =SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        User user= userRepository.findByEmail(email).orElseThrow(()->new ResourceNotFoundException("User not found"));
        Blog blog =findById(id);
        Optional<Favourite> fav =favouriteRepository.findByUser_IdAndBlog_Id(user.getId(), blog.getId());
        Favourite favourite = fav.orElseThrow(()->new ResourceNotFoundException("Favourite not found"));
        favouriteRepository.delete(favourite);
        return response(blog);
    }

    public Page<BlogResponse> paginationGetFav (Pageable pageable){
        Authentication authentication =SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        User user= userRepository.findByEmail(email).orElseThrow(()->new ResourceNotFoundException("User not found"));
        boolean isAuthorOrAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equalsIgnoreCase("ROLE_AUTHOR") || authority.getAuthority().equalsIgnoreCase("ROLE_ADMIN"));
        Page<Favourite> favourites ;
        if(isAuthorOrAdmin){
            favourites=favouriteRepository.findVisibleFavouritesForAuthor(user.getId(),BlogStatus.PUBLISHED,BlogStatus.DRAFT,email,pageable);
        }
        else {
           favourites= favouriteRepository.findByUser_IdAndBlog_BlogStatus(user.getId(),BlogStatus.PUBLISHED,pageable);
        }
        return favourites.map(favourite -> response(favourite.getBlog()));    }

     public BlogResponse likeBlog(UUID id){
        Authentication authentication =SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        User user= userRepository.findByEmail(email).orElseThrow(()->new ResourceNotFoundException("User not found"));
        Blog blog = findById(id);
        checkBlogVisibility(blog);
        boolean alreadyLiked = blogLikeRepository.existsByUser_IdAndBlog_Id(user.getId(), blog.getId());
        if(!alreadyLiked){
            BlogLike blogLike = new BlogLike();
            blogLike.setUser(user);
            blogLike.setBlog(blog);
            blogLikeRepository.save(blogLike);
        }
        return response(blog);
     }
    public BlogResponse unlikeBlog(UUID id){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        User user= userRepository.findByEmail(email).orElseThrow(()->new ResourceNotFoundException("User not found"));
        Blog blog = findById(id);
        checkBlogVisibility(blog);
        Optional<BlogLike>inRecord = blogLikeRepository.findByUser_IdAndBlog_Id(user.getId(), blog.getId());
        BlogLike blogLike = inRecord.orElseThrow(()->new ResourceNotFoundException("You haven't liked this blog"));
        blogLikeRepository.delete(blogLike);
        return response(blog);
    }
    public Page<BlogResponse> getMyLikedBlogs(Pageable pageable){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElseThrow(()->new ResourceNotFoundException("User not found"));
        boolean isAuthorOrAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equalsIgnoreCase("ROLE_AUTHOR") || authority.getAuthority().equalsIgnoreCase("ROLE_ADMIN"));
        Page<BlogLike> likes ;
        if(isAuthorOrAdmin){
            likes=blogLikeRepository.findVisibleLikesForAuthorOrAdmin(user.getId(),BlogStatus.PUBLISHED,BlogStatus.DRAFT,email,pageable);
        }
        else {
            likes= blogLikeRepository.findByUser_IdAndBlog_BlogStatus(user.getId(),BlogStatus.PUBLISHED,pageable);
        }
        return likes.map(blogLike-> response(blogLike.getBlog()));
    }
    public Blog getBlogForPdf(UUID id) {
        Blog blog = findById(id);
        checkBlogVisibility(blog);
        return blog;
    }


}
