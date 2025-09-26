package dto;
import java.math.BigDecimal;
import java.util.Set;



public record ProductInput(Long id, String title, Integer quantity, String desc, BigDecimal price, Long userId, Set<Long> categoryIds) {}