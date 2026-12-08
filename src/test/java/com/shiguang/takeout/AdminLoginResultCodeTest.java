package com.shiguang.takeout;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shiguang.takeout.entity.Employee;
import com.shiguang.takeout.mapper.EmployeeMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * 登录接口三条硬性验证：
 *   1. 正确账号密码 -> code 200
 *   2. 错误密码     -> code 4001
 *   3. 空用户名     -> code 400
 *
 * 用真实 Controller + Service + GlobalExceptionHandler 链路，
 * 只把 EmployeeMapper 换成 Mock，避免依赖数据库。
 */
@SpringBootTest
@AutoConfigureMockMvc
class AdminLoginResultCodeTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @MockBean
    private EmployeeMapper employeeMapper;

    private Employee adminEmployee() {
        Employee e = new Employee();
        e.setId(1L);
        e.setUsername("admin");
        e.setPassword(passwordEncoder.encode("123456"));
        e.setName("超级管理员");
        e.setRole("ADMIN");
        e.setStatus(1);
        return e;
    }

    private Integer loginCode(String username, String password) throws Exception {
        String body = objectMapper.writeValueAsString(java.util.Map.of(
                "username", username == null ? "" : username,
                "password", password == null ? "" : password));
        MvcResult mr = mockMvc.perform(post("/admin/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andReturn();
        String json = mr.getResponse().getContentAsString();
        return objectMapper.readTree(json).get("code").asInt();
    }

    @Test
    void correctAccount_returns200() throws Exception {
        when(employeeMapper.getByUsername("admin")).thenReturn(adminEmployee());
        assertEquals(200, loginCode("admin", "123456"));
    }

    @Test
    void wrongPassword_returns4001() throws Exception {
        when(employeeMapper.getByUsername("admin")).thenReturn(adminEmployee());
        assertEquals(4001, loginCode("admin", "wrong"));
    }

    @Test
    void blankUsername_returns400() throws Exception {
        assertEquals(400, loginCode("", "123456"));
    }
}