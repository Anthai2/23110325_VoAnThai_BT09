package vn.iotstar.controller;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.graphql.data.method.annotation.QueryMapping;

import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.entity.User;
import vn.iotstar.graphql.input.CategoryInput;
import vn.iotstar.graphql.input.ProductInput;
import vn.iotstar.graphql.input.UserInput;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.repository.UserRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Controller
@RequiredArgsConstructor
public class GraphQLController {
    private final UserRepository userRepo;
    private final ProductRepository productRepo;
    private final CategoryRepository categoryRepo;

    @QueryMapping
    public List<Product> productsByPriceAsc() {
        return productRepo.findAllByOrderByPriceAsc();
    }

    @QueryMapping
    public List<Product> productsByCategory(@Argument Long categoryId) {
        return productRepo.findByCategoryId(categoryId);
    }

    @QueryMapping
    public List<User> users() { return userRepo.findAll(); }
    @QueryMapping
    public List<Product> products() { return productRepo.findAll(); }
    @QueryMapping
    public List<Category> categories() { return categoryRepo.findAll(); }

    @QueryMapping
    public User user(@Argument Long id) { return userRepo.findById(id).orElse(null); }
    @QueryMapping
    public Product product(@Argument Long id) { return productRepo.findById(id).orElse(null); }
    @QueryMapping
    public Category category(@Argument Long id) { return categoryRepo.findById(id).orElse(null); }

    @SchemaMapping(typeName = "Product", field = "owner")
    public User owner(Product product) { return product.getOwner(); }

    @SchemaMapping(typeName = "User", field = "products")
    public List<Product> userProducts(User user) {
        return productRepo.findAll().stream().filter(p -> p.getOwner()!=null && Objects.equals(p.getOwner().getId(), user.getId())).toList();
    }

    @MutationMapping
    @Transactional
    public User createUser(@Argument UserInput input) {
        User u = new User();
        u.setFullname(input.fullname());
        u.setEmail(input.email());
        u.setPassword(input.password());
        u.setPhone(input.phone());

        if (input.categoryIds() != null && !input.categoryIds().isEmpty()) {
            Set<Category> newCats = new HashSet<>(categoryRepo.findAllById(input.categoryIds()));
            u.getCategories().clear();
            u.getCategories().addAll(newCats);
        }
        return userRepo.save(u);
    }

    @MutationMapping
    @Transactional
    public User updateUser(@Argument Long id, @Argument UserInput input) {
        User u = userRepo.findById(id).orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("User not found: " + id));

        if (input.fullname() != null) u.setFullname(input.fullname());
        if (input.email() != null)    u.setEmail(input.email());
        if (input.password() != null) u.setPassword(input.password());
        if (input.phone() != null)    u.setPhone(input.phone());

        if (input.categoryIds() != null) {
            Set<Category> newCats = new HashSet<>(categoryRepo.findAllById(input.categoryIds()));
            u.getCategories().clear();
            u.getCategories().addAll(newCats);
        }

        return userRepo.save(u);
    }


    @MutationMapping
    @Transactional
    public Boolean deleteUser(@Argument Long id) {
        if (!userRepo.existsById(id)) return false;
        userRepo.deleteById(id);
        return true;
    }

    @MutationMapping
    @Transactional
    public Product createProduct(@Argument ProductInput input) {
        Product p = new Product();
        p.setTitle(input.title());
        p.setQuantity(input.quantity());
        p.setDesc(input.desc());
        p.setPrice(input.price());
        if (input.ownerId()!=null) {
            User owner = userRepo.findById(Long.valueOf(input.ownerId())).orElse(null);
            p.setOwner(owner);
        }
        Product saved = productRepo.save(p);

        if (input.categoryIds()!=null && !input.categoryIds().isEmpty()) {
            Set<Category> cats = new HashSet<>(categoryRepo.findAllById(
                    input.categoryIds().stream().map(Long::valueOf).toList()));
            cats.forEach(c -> c.getProducts().add(saved));
            categoryRepo.saveAll(cats);
        }
        return saved;
    }

    @MutationMapping
    @Transactional
    public Product updateProduct(@Argument Long id, @Argument ProductInput input) {
        Product p = productRepo.findById(id).orElseThrow();
        p.setTitle(input.title());
        p.setQuantity(input.quantity());
        p.setDesc(input.desc());
        p.setPrice(input.price());
        if (input.ownerId()!=null) {
            User owner = userRepo.findById(Long.valueOf(input.ownerId())).orElse(null);
            p.setOwner(owner);
        }
        if (input.categoryIds()!=null) {
            Set<Category> newCats = new HashSet<>(categoryRepo.findAllById(input.categoryIds().stream().map(Long::valueOf).toList()));
            categoryRepo.findAll().forEach(c -> c.getProducts().remove(p));
            newCats.forEach(c -> c.getProducts().add(p));
            categoryRepo.saveAll(newCats);
        }
        return productRepo.save(p);
    }

    @MutationMapping
    @Transactional
    public Boolean deleteProduct(@Argument Long id) {
        if (!productRepo.existsById(id)) return false;
        productRepo.deleteById(id);
        return true;
    }

    @MutationMapping
    @Transactional
    public Category createCategory(@Argument CategoryInput input) {
        Category c = new Category();
        c.setName(input.name());
        c.setImages(input.images());
        Category saved = categoryRepo.save(c);

        if (input.productIds()!=null && !input.productIds().isEmpty()) {
            Set<Product> ps = new HashSet<>(productRepo.findAllById(input.productIds().stream().map(Long::valueOf).toList()));
            ps.forEach(p -> p.getCategories().add(saved));
            productRepo.saveAll(ps);
        }
        if (input.userIds()!=null && !input.userIds().isEmpty()) {
            Set<User> us = new HashSet<>(userRepo.findAllById(input.userIds().stream().map(Long::valueOf).toList()));
            us.forEach(u -> u.getCategories().add(saved));
            userRepo.saveAll(us);
        }
        return saved;
    }

    @MutationMapping
    @Transactional
    public Category updateCategory(@Argument Long id, @Argument CategoryInput input) {
        Category c = categoryRepo.findById(id).orElseThrow();
        c.setName(input.name());
        c.setImages(input.images());

        if (input.productIds()!=null) {
            c.getProducts().clear();
            Set<Product> ps = new HashSet<>(productRepo.findAllById(
                    input.productIds().stream().map(Long::valueOf).toList()));
            c.getProducts().addAll(ps);
        }
        if (input.userIds()!=null) {
            c.getUsers().clear();
            Set<User> us = new HashSet<>(userRepo.findAllById(
                    input.userIds().stream().map(Long::valueOf).toList()));
            c.getUsers().addAll(us);
        }
        return categoryRepo.save(c);
    }

    @MutationMapping
    @Transactional
    public Boolean deleteCategory(@Argument Long id) {
        if (!categoryRepo.existsById(id)) return false;
        categoryRepo.deleteById(id);
        return true;
    }
}