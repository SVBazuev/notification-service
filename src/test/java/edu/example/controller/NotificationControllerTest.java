package edu.example.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import edu.example.dto.NotificationOperation;
import edu.example.dto.NotificationRequest;
import edu.example.service.EmailSender;

import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@WebMvcTest(NotificationController.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmailSender emailSender;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCallEmailSenderOnValidRequest() throws Exception {
        NotificationRequest request = new NotificationRequest(
            NotificationOperation.CREATE, "user@example.ya"
        );

        mockMvc.perform(post("/api/notifications/email")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(emailSender).send(request);
    }

    @Test
    void shouldReturnBadRequestWhenEmailMissing() throws Exception {
        NotificationRequest invalidRequest = new NotificationRequest(
            NotificationOperation.CREATE, ""
        );

        mockMvc.perform(post("/api/notifications/email")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }
}
