
package com.teamflow.service;

import com.teamflow.employee.dto.EmployeePageResponse;
import com.teamflow.entity.Employee;
import com.teamflow.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeService;

    private Employee employee;

    @BeforeEach
    void setUp() {

        employee = new Employee();
        employee.setId(1L);
        employee.setFirstName("Thanush");
        employee.setLastName("K");
        employee.setEmail("thanush@example.com");
        employee.setPhone("9876543210");
        employee.setDesignation("Java Developer");
    }

    @Test
    void createEmployeeShouldSaveEmployee() {

        when(employeeRepository.existsByEmail(employee.getEmail()))
                .thenReturn(false);

        when(employeeRepository.save(employee))
                .thenReturn(employee);

        Employee result = employeeService.createEmployee(employee);

        assertNotNull(result);
        assertEquals("thanush@example.com", result.getEmail());

        verify(employeeRepository).save(employee);
    }

    @Test
    void createEmployeeShouldRejectDuplicateEmail() {

        when(employeeRepository.existsByEmail(employee.getEmail()))
                .thenReturn(true);

        assertThrows(
                RuntimeException.class,
                () -> employeeService.createEmployee(employee)
        );

        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void getEmployeeByIdShouldReturnEmployee() {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        Employee result = employeeService.getEmployeeById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Thanush", result.getFirstName());
    }

    @Test
    void getEmployeeByIdShouldThrowWhenNotFound() {

        when(employeeRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> employeeService.getEmployeeById(99L)
        );
    }

    @Test
    void getAllEmployeesShouldReturnPaginatedResults() {

        Pageable pageable = PageRequest.of(0, 10);

        Page<Employee> employeePage =
                new PageImpl<>(List.of(employee), pageable, 1);

        when(employeeRepository.findAll(any(Pageable.class)))
                .thenReturn(employeePage);

        EmployeePageResponse result =
                employeeService.getAllEmployees(
                        0, 10, "id", "asc", null
                );

        assertEquals(1, result.content().size());
        assertEquals(0, result.pageNumber());
        assertEquals(10, result.pageSize());
        assertEquals(1, result.totalElements());
        assertEquals(1, result.totalPages());
        assertTrue(result.last());
    }

    @Test
    void getAllEmployeesShouldRejectNegativePage() {

        assertThrows(
                IllegalArgumentException.class,
                () -> employeeService.getAllEmployees(
                        -1, 10, "id", "asc", null
                )
        );
    }

    @Test
    void getAllEmployeesShouldRejectInvalidPageSize() {

        assertThrows(
                IllegalArgumentException.class,
                () -> employeeService.getAllEmployees(
                        0, 101, "id", "asc", null
                )
        );
    }

    @Test
    void getAllEmployeesShouldRejectInvalidSortField() {

        assertThrows(
                IllegalArgumentException.class,
                () -> employeeService.getAllEmployees(
                        0, 10, "password", "asc", null
                )
        );
    }

    @Test
    void getAllEmployeesShouldSearchByKeyword() {

        Pageable pageable = PageRequest.of(0, 10);

        Page<Employee> employeePage =
                new PageImpl<>(List.of(employee), pageable, 1);

        when(employeeRepository.searchEmployees(
                eq("Thanush"),
                any(Pageable.class)
        )).thenReturn(employeePage);

        EmployeePageResponse result =
                employeeService.getAllEmployees(
                        0, 10, "firstName", "asc", " Thanush "
                );

        assertEquals(1, result.content().size());

        verify(employeeRepository).searchEmployees(
                eq("Thanush"),
                any(Pageable.class)
        );

        verify(employeeRepository, never())
                .findAll(any(Pageable.class));
    }

    @Test
    void deleteEmployeeShouldDeleteExistingEmployee() {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        employeeService.deleteEmployee(1L);

        verify(employeeRepository).delete(employee);
    }
}
