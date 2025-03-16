package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;

import nz.ac.canterbury.seng302.homehelper.controller.renovations.TaskFormController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
public class TaskFormControllerIntegrationTest {
    @Autowired
    private TaskFormController taskFormController;
    private MockMvc mockMvc;
    @Autowired
    private TaskService taskService;
    @Autowired
    private RenovationRecordService renovationRecordService;
    @MockBean
    private TaskRepository taskRepository;
    @MockBean
    private RenovationRecordRepository renovationRecordRepository;

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(taskFormController).build();
    }

    @Test
    void testGetTaskForm() throws Exception {
        RenovationRecord record = new RenovationRecord("Renovation", "Renovation", new ArrayList<>());
        record.setId(1L);
        when(renovationRecordRepository.findAll()).thenReturn(List.of(record));

        mockMvc.perform(get("/my-renovations/create-task")
                        .param("name", record.getName())
                        .param("id", Long.toString(record.getId())))
                .andExpect(status().isOk())
                .andExpect(view().name("taskFormTemplate"))
                .andExpect(model().attribute("renoName", record.getName()))
                .andExpect(model().attribute("renoId", record.getId()))
                .andExpect(model().attribute("renoRooms", "[]"))
                .andExpect(model().attribute("descriptionLength", "0/512"));
    }

    @Test
    void testGetTaskForm_RecordNotFound() throws Exception {
        RenovationRecord record = new RenovationRecord("Renovation", "Renovation", new ArrayList<>());
        record.setId(1L);
        when(renovationRecordRepository.findAll()).thenReturn(List.of(record));

        mockMvc.perform(get("/my-renovations/create-task")
                        .param("name", "Renovation")
                        .param("id", Long.toString(2L)))
                .andExpect(status().isOk())
                .andExpect(view().name("error"));
    }
}
