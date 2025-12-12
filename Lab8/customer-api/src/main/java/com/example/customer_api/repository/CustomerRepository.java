package com.example.customer_api.repository;

import com.example.customer_api.entity.Customer;
import com.example.customer_api.entity.CustomerStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // ==========================================================
    // BÀI TẬP 3.1: CÁC PHƯƠNG THỨC CƠ BẢN VÀ KIỂM TRA DUPLICATE
    // ==========================================================
    
    Optional<Customer> findByEmail(String email);
    boolean existsByCustomerCode(String customerCode);
    boolean existsByEmail(String email);
    List<Customer> findByStatus(CustomerStatus status);


    // ==========================================================
    // BÀI TẬP 5.1: Phương thức tìm kiếm theo từ khóa
    // ==========================================================
    @Query("SELECT c FROM Customer c WHERE " +
           "LOWER(c.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.customerCode) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Customer> searchCustomers(@Param("keyword") String keyword);

    // ==========================================================
    // BÀI TẬP 5.3: Thêm phương thức tìm kiếm nâng cao (Advanced Search)
    // ==========================================================
    @Query("SELECT c FROM Customer c WHERE " +
           "(:name IS NULL OR LOWER(c.fullName) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:email IS NULL OR LOWER(c.email) LIKE LOWER(CONCAT('%', :email, '%'))) AND " +
           "(:status IS NULL OR c.status = :status)")
    List<Customer> advancedSearch(@Param("name") String name, 
                                  @Param("email") String email, 
                                  @Param("status") CustomerStatus status);
}