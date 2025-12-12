package com.example.customer_api.service;

import com.example.customer_api.dto.CustomerRequestDTO;
import com.example.customer_api.dto.CustomerResponseDTO;
// Cần import mới cho Bài 7.1/7.2
import com.example.customer_api.dto.CustomerUpdateDTO; 
import com.example.customer_api.entity.Customer;
import com.example.customer_api.entity.CustomerStatus;
import com.example.customer_api.exception.DuplicateResourceException;
import com.example.customer_api.exception.ResourceNotFoundException;
import com.example.customer_api.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
// Imports for Pagination
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
// Import for Sorting
import org.springframework.data.domain.Sort; 
import org.springframework.data.domain.Sort.Direction; 
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService { 

    private final CustomerRepository customerRepository; 

    @Autowired 
    public CustomerServiceImpl(CustomerRepository customerRepository) { 
        this.customerRepository = customerRepository; 
    } 

    // ======================================================================== 
    //                      HELPER METHODS 
    // ======================================================================== 
    private CustomerResponseDTO convertToDTO(Customer customer) { 
        return new CustomerResponseDTO( 
            customer.getId(), 
            customer.getCustomerCode(), 
            customer.getFullName(), 
            customer.getEmail(), 
            customer.getPhone(), 
            customer.getAddress(), 
            customer.getStatus().name(), 
            customer.getCreatedAt() 
        ); 
    } 


    private Customer convertToEntity(CustomerRequestDTO dto) { 
        CustomerStatus status = null; 
        if (dto.getStatus() != null && !dto.getStatus().trim().isEmpty()) { 
            try { 
                status = CustomerStatus.valueOf(dto.getStatus().toUpperCase()); 
            } catch (IllegalArgumentException e) { 
                status = CustomerStatus.ACTIVE; 
            } 
        } 

        return new Customer( 
            dto.getCustomerCode(), 
            dto.getFullName(), 
            dto.getEmail(), 
            dto.getPhone(), 
            dto.getAddress(), 
            status 
        ); 
    }

    // ==========================================================
    // CRUD Implementation
    // ==========================================================

    // EXERCISE 6.1: Update the getAllCustomers() method to support pagination
    @Override
    public Page<CustomerResponseDTO> getAllCustomers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Customer> customerPage = customerRepository.findAll(pageable);
        return customerPage.map(this::convertToDTO);
    } 

    // EXERCISE 6.2: Add getAllCustomers() method to support sorting only
    @Override
    public List<CustomerResponseDTO> getAllCustomers(Sort sort) {
        List<Customer> customers = customerRepository.findAll(sort);
        return customers.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }


    @Override 
    public CustomerResponseDTO getCustomerById(Long id) { 
        Customer customer = customerRepository.findById(id) 
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id)); 
        return convertToDTO(customer); 
    } 

    @Override 
    public CustomerResponseDTO createCustomer(CustomerRequestDTO requestDTO) { 
        if (customerRepository.existsByCustomerCode(requestDTO.getCustomerCode())) { 
            throw new DuplicateResourceException("Customer code '" + requestDTO.getCustomerCode() + "' already exists."); 
        } 
        if (customerRepository.existsByEmail(requestDTO.getEmail())) { 
            throw new DuplicateResourceException("Email '" + requestDTO.getEmail() + "' already exists."); 
        } 

        Customer customer = convertToEntity(requestDTO); 
        Customer savedCustomer = customerRepository.save(customer); 
        return convertToDTO(savedCustomer); 
    } 

    @Override 
    public CustomerResponseDTO updateCustomer(Long id, CustomerRequestDTO requestDTO) { 

        Customer existingCustomer = customerRepository.findById(id) 
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id)); 

        if (!existingCustomer.getEmail().equalsIgnoreCase(requestDTO.getEmail())) { 
            Optional<Customer> customerWithSameEmail = customerRepository.findByEmail(requestDTO.getEmail()); 
            if (customerWithSameEmail.isPresent() && !customerWithSameEmail.get().getId().equals(id)) { 
                throw new DuplicateResourceException("Email '" + requestDTO.getEmail() + "' is already in use by another customer."); 
            } 
        }
        existingCustomer.setFullName(requestDTO.getFullName()); 
        existingCustomer.setEmail(requestDTO.getEmail()); 
        existingCustomer.setPhone(requestDTO.getPhone()); 
        existingCustomer.setAddress(requestDTO.getAddress()); 

        if (requestDTO.getStatus() != null && !requestDTO.getStatus().trim().isEmpty()) { 
            existingCustomer.setStatus(CustomerStatus.valueOf(requestDTO.getStatus().toUpperCase())); 
        } 

        Customer updatedCustomer = customerRepository.save(existingCustomer); 
        return convertToDTO(updatedCustomer); 
    } 

    @Override 
    public void deleteCustomer(Long id) { 
        customerRepository.findById(id) 
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id)); 

        customerRepository.deleteById(id); 
    } 

    // ======================================================================== 
    //                       EXERCISE 5.1: SEARCH 
    // ======================================================================== 
    @Override 
    public List<CustomerResponseDTO> searchCustomers(String keyword) { 
        List<Customer> customers = customerRepository.searchCustomers(keyword); 

        return customers.stream() 
            .map(this::convertToDTO) 
            .collect(Collectors.toList()); 
    } 

    // ======================================================================== 
    //                       EXERCISE 5.2: FILTER BY STATUS 
    // ======================================================================== 
    @Override 
    public List<CustomerResponseDTO> getCustomersByStatus(String status) { 
        try { 
            CustomerStatus customerStatus = CustomerStatus.valueOf(status.toUpperCase()); 
            List<Customer> customers = customerRepository.findByStatus(customerStatus); 

            return customers.stream() 
                .map(this::convertToDTO) 
                .collect(Collectors.toList()); 

        } catch (IllegalArgumentException e) { 
            throw new ResourceNotFoundException("Invalid customer status: " + status + ". Status must be ACTIVE or INACTIVE."); 
        }

    }

    // ==========================================================
    //                 EXERCISE 5.3: ADVANCED SEARCH
    // ==========================================================
    @Override
    public List<CustomerResponseDTO> advancedSearch(String name, String email, String status) {
        String searchName = (name != null && !name.trim().isEmpty()) ? name : null; 
        String searchEmail = (email != null && !email.trim().isEmpty()) ? email : null;

        CustomerStatus searchStatus = null; 
        if (status != null && !status.trim().isEmpty()) { 
            try { 
                searchStatus = CustomerStatus.valueOf(status.toUpperCase()); 
            } catch (IllegalArgumentException e) { 
                throw new ResourceNotFoundException("Invalid customer status: " + status + ". Status must be ACTIVE or INACTIVE."); 
            } 
        } 

        List<Customer> customers = customerRepository.advancedSearch(searchName, searchEmail, searchStatus); 
        return customers.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList()); 

    }

    // ==========================================================
    //                 EXERCISE 6.3: COMBINE PAGING & SORTING
    // ==========================================================
    @Override
    public Page<CustomerResponseDTO> getAllCustomers(int page, int size, String sortBy, String sortDir) {
        Direction direction = sortDir.equalsIgnoreCase("desc") ? Direction.DESC : Direction.ASC;
        Sort sort = Sort.by(direction, sortBy);
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Customer> customerPage = customerRepository.findAll(pageable);
        
        return customerPage.map(this::convertToDTO);
    }
    
    // ==========================================================
    //                 EXERCISE 7.2: PARTIAL UPDATE (PATCH)
    // ==========================================================
    @Override
    public CustomerResponseDTO partialUpdateCustomer(Long id, CustomerUpdateDTO updateDTO) {
        
        // 1. Tìm khách hàng hiện tại
        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));
        
        // 2. Cập nhật các trường KHÔNG phải là null
        
        // Cập nhật FullName
        if (updateDTO.getFullName() != null) {
            customer.setFullName(updateDTO.getFullName());
        }
        
        // Cập nhật Email (Cần kiểm tra trùng lặp nếu email bị thay đổi)
        if (updateDTO.getEmail() != null) {
            if (!customer.getEmail().equalsIgnoreCase(updateDTO.getEmail())) {
                Optional<Customer> customerWithSameEmail = customerRepository.findByEmail(updateDTO.getEmail());
                // Kiểm tra xem email mới đã được sử dụng bởi người khác chưa
                if (customerWithSameEmail.isPresent() && !customerWithSameEmail.get().getId().equals(id)) {
                    throw new DuplicateResourceException("Email '" + updateDTO.getEmail() + "' is already in use by another customer.");
                }
            }
            customer.setEmail(updateDTO.getEmail());
        }
        
        // Cập nhật Phone
        if (updateDTO.getPhone() != null) {
            customer.setPhone(updateDTO.getPhone());
        }

        // Cập nhật Address
        if (updateDTO.getAddress() != null) {
            customer.setAddress(updateDTO.getAddress());
        }
        
        // Cập nhật Status (Cần chuyển đổi sang Enum)
        if (updateDTO.getStatus() != null && !updateDTO.getStatus().trim().isEmpty()) {
            try {
                CustomerStatus newStatus = CustomerStatus.valueOf(updateDTO.getStatus().toUpperCase());
                customer.setStatus(newStatus);
            } catch (IllegalArgumentException e) {
                throw new ResourceNotFoundException("Invalid customer status: " + updateDTO.getStatus() + ". Status must be ACTIVE or INACTIVE.");
            }
        }
        
        // 3. Lưu và trả về DTO
        Customer updatedCustomer = customerRepository.save(customer);
        return convertToDTO(updatedCustomer);
    }
}