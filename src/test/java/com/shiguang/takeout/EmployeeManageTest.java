package com.shiguang.takeout;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shiguang.takeout.common.JwtUtil;
import com.shiguang.takeout.entity.Employee;
import com.shiguang.takeout.mapper.EmployeeMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

/**
 * 员工管理四个场景验证：
 *   正常2：按名字模糊查询        -> 200
 *   正常3：批量停用 [1,2]        -> 200
 *   异常1：查询不存在 id 9999   -> 404
 *   异常2：批量停用空数组 []     -> 400
 */
@SpringBootTest
@AutoConfigureMockMvc
class EmployeeManageTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private JwtUtil jwtUtil;

    @MockBean
    private EmployeeMapper employeeMapper;

    private String adminToken() {
        return jwtUtil.createAdminToken(1L, "admin", "超级管理员");
    }

    private int code(MvcResult mr) throws Exception {
        return objectMapper.readTree(mr.getResponse().getContentAsString()).get("code").asInt();
    }

    @Test
    void listByName_returns200() throws Exception {
        Employee e = new Employee();
        e.setId(1L); e.setUsername("wangwu"); e.setName("王五"); e.setRole("EMPLOYEE"); e.setStatus(1);
        when(employeeMapper.listByCondition("王五", null)).thenReturn(List.of(e));
        MvcResult mr = mockMvc.perform(get("/admin/employees?name=王五")
                        .header("token", adminToken()))
                .andReturn();
        assertEquals(200, code(mr));
    }

    @Test
    void batchDisable_returns200() throws Exception {
        doNothing().when(employeeMapper).batchDisable(any());
        MvcResult mr = mockMvc.perform(put("/admin/employees/disable")
                        .header("token", adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[1,2]"))
                .andReturn();
        assertEquals(200, code(mr));
    }

    @Test
    void getById_notFound_returns404() throws Exception {
        when(employeeMapper.getById(9999L)).thenReturn(null);
        MvcResult mr = mockMvc.perform(get("/admin/employee/9999")
                        .header("token", adminToken()))
                .andReturn();
        assertEquals(404, code(mr));
    }

    @Test
    void batchDisable_emptyArray_returns400() throws Exception {
        MvcResult mr = mockMvc.perform(put("/admin/employees/disable")
                        .header("token", adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[]"))
                .andReturn();
        assertEquals(400, code(mr));
    }
}