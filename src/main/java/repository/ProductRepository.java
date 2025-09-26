package repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import entity.Product;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findAllByOrderByPriceAsc();
    @Query("select p from Product p join p.categories c where c.id = :categoryId")
    List<Product> findByCategoryId(@Param("categoryId") Long categoryId);
}