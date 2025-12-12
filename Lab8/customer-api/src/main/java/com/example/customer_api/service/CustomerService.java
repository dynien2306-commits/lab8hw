package com.example.customer_api.service;

import com.example.customer_api.dto.CustomerRequestDTO;
import com.example.customer_api.dto.CustomerResponseDTO;
import com.example.customer_api.dto.CustomerUpdateDTO;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort; 

public interface CustomerService {
    
    // BÀI TẬP 6.1: Thay đổi để hỗ trợ Phân trang (Pagination)
    Page<CustomerResponseDTO> getAllCustomers(int page, int size);
    
    // BÀI TẬP 6.2: Thêm phương thức chỉ sắp xếp (Sorting only)
    List<CustomerResponseDTO> getAllCustomers(Sort sort); 
    
    // BÀI TẬP 6.3: Thêm phương thức kết hợp Pagination và Sorting
    Page<CustomerResponseDTO> getAllCustomers(int page, int size, String sortBy, String sortDir);
    
    // Giữ nguyên các phương thức khác
    CustomerResponseDTO getCustomerById(Long id);
    CustomerResponseDTO createCustomer(CustomerRequestDTO requestDTO);
    CustomerResponseDTO updateCustomer(Long id, CustomerRequestDTO requestDTO);
    void deleteCustomer(Long id);

    // BÀI TẬP 7.2: Thêm phương thức cập nhật một phần (Partial Update/PATCH)
    CustomerResponseDTO partialUpdateCustomer(Long id, CustomerUpdateDTO updateDTO); 
    
    // Bài 5.1: Search
    List<CustomerResponseDTO> searchCustomers(String keyword);

    // BÀI TẬP 5.2: Thêm phương thức lọc theo trạng thái
    List<CustomerResponseDTO> getCustomersByStatus(String status); 

    // BÀI TẬP 5.3: Thêm phương thức tìm kiếm nâng cao
    List<CustomerResponseDTO> advancedSearch(String name, String email, String status);
}