package com.agripulse.farmasset.controller;

import com.agripulse.farmasset.dto.FarmRequest;
import com.agripulse.farmasset.dto.FarmResponse;
import com.agripulse.farmasset.entity.FarmSizeUnit;
import com.agripulse.farmasset.exception.GlobalExceptionHandler;
import com.agripulse.farmasset.exception.ResourceNotFoundException;
import com.agripulse.farmasset.service.FarmService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        classes = {
                FarmControllerTest.TestConfig.class,
                FarmController.class,
                GlobalExceptionHandler.class
        },
        properties = {
                "spring.autoconfigure.exclude="
                        + "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration,"
                        + "org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration,"
                        + "org.springframework.boot.data.jpa.autoconfigure.DataJpaRepositoriesAutoConfiguration"
        }
)
class FarmControllerTest {

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private FarmService farmService;

    private MockMvc mockMvc;
    private FarmResponse sampleResponse;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();

        LocalDateTime now = LocalDateTime.of(2026, 12, 18, 9, 0);
        sampleResponse = new FarmResponse(
                1L,
                "Green Valley Farm",
                "Kandy",
                new BigDecimal("25.50"),
                FarmSizeUnit.ACRES,
                "Irrigated vegetable farm",
                now,
                now
        );
    }

    @Test
    void createFarm_shouldReturn201Created() throws Exception {
        when(farmService.createFarm(any(FarmRequest.class))).thenReturn(sampleResponse);

        mockMvc.perform(post("/api/farms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Green Valley Farm",
                                  "location": "Kandy",
                                  "size": 25.50,
                                  "sizeUnit": "ACRES",
                                  "description": "Irrigated vegetable farm"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Green Valley Farm"))
                .andExpect(jsonPath("$.location").value("Kandy"))
                .andExpect(jsonPath("$.size").value(25.50))
                .andExpect(jsonPath("$.sizeUnit").value("ACRES"));

        verify(farmService).createFarm(any(FarmRequest.class));
    }

    @Test
    void createFarm_withInvalidData_shouldReturn400BadRequest() throws Exception {
        mockMvc.perform(post("/api/farms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "location": "Kandy",
                                  "size": -5,
                                  "sizeUnit": "ACRES"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message", containsString("name")))
                .andExpect(jsonPath("$.message", containsString("size")));
    }

    @Test
    void getAllFarms_shouldReturn200AndList() throws Exception {
        FarmResponse secondResponse = new FarmResponse(
                2L, "Sunrise Acres", "Matale", new BigDecimal("12.00"), FarmSizeUnit.HECTARES, null, null, null
        );
        when(farmService.getAllFarms()).thenReturn(List.of(sampleResponse, secondResponse));

        mockMvc.perform(get("/api/farms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Green Valley Farm"))
                .andExpect(jsonPath("$[1].name").value("Sunrise Acres"));

        verify(farmService).getAllFarms();
    }

    @Test
    void getFarmById_whenExists_shouldReturn200() throws Exception {
        when(farmService.getFarmById(1L)).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/farms/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Green Valley Farm"));

        verify(farmService).getFarmById(1L);
    }

    @Test
    void getFarmById_whenNotFound_shouldReturn404() throws Exception {
        when(farmService.getFarmById(99L))
                .thenThrow(new ResourceNotFoundException("Farm not found with id: 99"));

        mockMvc.perform(get("/api/farms/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Farm not found with id: 99"));
    }

    @Test
    void updateFarm_shouldReturn200AndUpdatedFarm() throws Exception {
        FarmResponse updatedResponse = new FarmResponse(
                1L,
                "Green Valley Estate",
                "Nuwara Eliya",
                new BigDecimal("40.00"),
                FarmSizeUnit.HECTARES,
                "Updated description",
                sampleResponse.getCreatedAt(),
                sampleResponse.getUpdatedAt()
        );

        when(farmService.updateFarm(eq(1L), any(FarmRequest.class))).thenReturn(updatedResponse);

        mockMvc.perform(put("/api/farms/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Green Valley Estate",
                                  "location": "Nuwara Eliya",
                                  "size": 40.00,
                                  "sizeUnit": "HECTARES",
                                  "description": "Updated description"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Green Valley Estate"))
                .andExpect(jsonPath("$.sizeUnit").value("HECTARES"));

        verify(farmService).updateFarm(eq(1L), any(FarmRequest.class));
    }

    @Test
    void deleteFarm_whenExists_shouldReturn204NoContent() throws Exception {
        doNothing().when(farmService).deleteFarm(1L);

        mockMvc.perform(delete("/api/farms/1"))
                .andExpect(status().isNoContent());

        verify(farmService).deleteFarm(1L);
    }

    @Test
    void deleteFarm_whenNotFound_shouldReturn404() throws Exception {
        doThrow(new ResourceNotFoundException("Farm not found with id: 99"))
                .when(farmService).deleteFarm(99L);

        mockMvc.perform(delete("/api/farms/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Farm not found with id: 99"));
    }

    @Test
    void searchFarmsByName_shouldReturnMatchingFarms() throws Exception {
        when(farmService.searchFarmsByName("valley")).thenReturn(List.of(sampleResponse));

        mockMvc.perform(get("/api/farms/search/name").param("name", "valley"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Green Valley Farm"));

        verify(farmService).searchFarmsByName("valley");
    }

    @Test
    void searchFarmsByLocation_shouldReturnMatchingFarms() throws Exception {
        when(farmService.searchFarmsByLocation("kandy")).thenReturn(List.of(sampleResponse));

        mockMvc.perform(get("/api/farms/search/location").param("location", "kandy"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].location").value("Kandy"));

        verify(farmService).searchFarmsByLocation("kandy");
    }

    @Configuration
    @EnableAutoConfiguration
    static class TestConfig {
    }
}
