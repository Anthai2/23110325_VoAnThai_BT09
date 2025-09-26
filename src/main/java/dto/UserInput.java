package dto;
import java.math.BigDecimal;
import java.util.Set;


public record UserInput(Long id, String fullname, String email, String password, String phone, Set<Long> categoryIds) {}