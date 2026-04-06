package com.finance.system;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finance.system.dto.FinancialRecordDto;
import com.finance.system.dto.UserDto;
import com.finance.system.model.RecordType;
import com.finance.system.model.Role;
import com.finance.system.model.UserStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class IntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void endToEndFlowTest() throws Exception {
        // Step 1: Create a User as ADMIN
        UserDto newUser = new UserDto();
        newUser.setName("Test Analyst");
        newUser.setEmail("analyst" + System.currentTimeMillis() + "@example.com"); // Unique email
        newUser.setRole(Role.ANALYST);
        newUser.setStatus(UserStatus.ACTIVE);

        mockMvc.perform(post("/api/users")
                .header("X-USER-ROLE", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newUser)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Test Analyst")));

        // Step 2: Attempt to create user as VIEWER (Should fail with 403 Forbidden)
        mockMvc.perform(post("/api/users")
                .header("X-USER-ROLE", "VIEWER")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newUser)))
                .andExpect(status().isForbidden());

        // Step 3: Create a Financial Record (Income) as ADMIN
        FinancialRecordDto income = new FinancialRecordDto();
        income.setAmount(new BigDecimal("5000.00"));
        income.setType(RecordType.INCOME);
        income.setCategory("Salary");
        income.setDate(LocalDate.now());

        mockMvc.perform(post("/api/records")
                .header("X-USER-ROLE", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(income)))
                .andExpect(status().isCreated());

        // Step 4: Create a Financial Record (Expense) as ADMIN
        FinancialRecordDto expense = new FinancialRecordDto();
        expense.setAmount(new BigDecimal("1500.00"));
        expense.setType(RecordType.EXPENSE);
        expense.setCategory("Rent");
        expense.setDate(LocalDate.now());

        mockMvc.perform(post("/api/records")
                .header("X-USER-ROLE", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(expense)))
                .andExpect(status().isCreated());

        // Step 5: Query records as ANALYST (Should succeed)
        mockMvc.perform(get("/api/records")
                .header("X-USER-ROLE", "ANALYST"))
                .andExpect(status().isOk());

        // Step 6: Query Dashboard as VIEWER
        mockMvc.perform(get("/api/dashboard")
                .header("X-USER-ROLE", "VIEWER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalIncome", greaterThanOrEqualTo(5000.0)))
                .andExpect(jsonPath("$.totalExpenses", greaterThanOrEqualTo(1500.0)));
    }
}
