package com.marketplace.service;

import com.marketplace.dto.request.ProductCreateRequest;
import com.marketplace.dto.response.ProductResponse;
import com.marketplace.entity.Category;
import com.marketplace.entity.Product;
import com.marketplace.entity.Shop;
import com.marketplace.exception.ResourceNotFoundException;
import com.marketplace.mapper.ProductMapper;
import com.marketplace.repository.CategoryRepository;
import com.marketplace.repository.ProductRepository;
import com.marketplace.repository.ShopRepository;
import org.springframework.stereotype.Service;
import com.marketplace.entity.User;
import com.marketplace.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import com.marketplace.dto.request.ProductUpdateRequest;
import com.marketplace.specification.ProductSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import java.math.BigDecimal;
import com.marketplace.dto.request.ProductStatusUpdateRequest;
import com.marketplace.dto.request.ProductStockUpdateRequest;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final ShopRepository shopRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public ProductService(
            ProductRepository productRepository,
            ProductMapper productMapper,
            ShopRepository shopRepository,
            CategoryRepository categoryRepository,
            UserRepository userRepository) {

        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.shopRepository = shopRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    public ProductResponse createProduct(ProductCreateRequest request) {

        // Validate seller and shop ownership
        Shop shop = validateSellerShop(request.getShopId());

        // Find category
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        // Create product
        Product newProduct = Product.builder()
                .shop(shop)
                .sku(request.getSku())
                .stockQuantity(request.getStockQuantity())
                .category(category)
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .isActive(true)
                .build();

        Product savedProduct = productRepository.save(newProduct);

        return productMapper.toResponse(savedProduct);
    }

    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return productMapper.toResponse(product);
    }

    public List<ProductResponse> getAllProducts() {
        return productMapper.toResponse(productRepository.findAll());
    }

    public List<ProductResponse> getActiveProducts() {
        return productMapper.toResponse(productRepository.findByIsActiveTrue());
    }

    public List<ProductResponse> getProductsByShop(Long shopId) {
        return productMapper.toResponse(productRepository.findByShopId(shopId));
    }

    public List<ProductResponse> getProductsByCategory(Long categoryId) {
        return productMapper.toResponse(productRepository.findByCategoryId(categoryId));
    }

    public List<ProductResponse> searchProducts(String keyword) {
        return productMapper.toResponse(productRepository.findByNameContainingIgnoreCase(keyword));
    }

    private User getLoggedInUser() {
        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Logged-in user not found"));
    }

    private Shop validateSellerShop(Long shopId) {

        User loggedInUser = getLoggedInUser();

        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found"));

        if (!shop.getOwner().getId().equals(loggedInUser.getId())) {
            throw new AccessDeniedException(
                    "You are not authorized to manage this shop");
        }

        if (!shop.isVerified()) {
            throw new AccessDeniedException(
                    "Your shop is not verified by admin yet");
        }

        return shop;
    }

    public ProductResponse updateProduct(
            Long productId,
            ProductUpdateRequest request) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        // Check ownership and verification of the original shop
        validateSellerShop(product.getShop().getId());

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setSku(request.getSku());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setCategory(category);

        Product updatedProduct = productRepository.save(product);

        return productMapper.toResponse(updatedProduct);
    }

    public void deleteProduct(Long productId) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        // Only the owner of a verified shop can delete its product
        validateSellerShop(product.getShop().getId());

        productRepository.delete(product);
    }

    public Page<ProductResponse> getActiveProducts(
            Pageable pageable) {

        return productRepository
                .findByIsActiveTrue(pageable)
                .map(productMapper::toResponse);
    }

    public Page<ProductResponse> filterProducts(
            Long categoryId,
            Long shopId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String keyword,
            Pageable pageable) {

        // Validate price range
        if (minPrice != null && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException(
                    "Minimum price cannot be greater than maximum price");
        }

        // Build dynamic filtering conditions
        Specification<Product> specification = ProductSpecification.filterProducts(
                categoryId,
                shopId,
                minPrice,
                maxPrice,
                keyword);

        // Execute database query with pagination
        Page<Product> products = productRepository.findAll(specification, pageable);

        // Convert Product entities into ProductResponse DTOs
        return products.map(productMapper::toResponse);
    }

    public ProductResponse updateProductStatus(
            Long productId,
            ProductStatusUpdateRequest request) {

        // Find the product
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        // Check whether the logged-in seller owns
        // this product and has a verified shop
        validateSellerShop(product.getShop().getId());

        // Update product visibility
        product.setActive(request.getActive());

        // Save changes
        Product updatedProduct = productRepository.save(product);

        return productMapper.toResponse(updatedProduct);
    }

    public ProductResponse updateProductStock(Long productId, ProductStockUpdateRequest request) {
        // Find the product
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        // 2. Verify seller ownership and shop verification
        validateSellerShop(product.getShop().getId());

        // 3. Update stock quantity
        product.setStockQuantity(request.getStockQuantity());

        // 4. Save updated product
        Product updatedProduct = productRepository.save(product);
        // 5. Return updated product details
        return productMapper.toResponse(updatedProduct);

    }

}
