package pl.wsb.narciarnia.booking.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pl.wsb.narciarnia.booking.api.CreateReservationRequest;
import pl.wsb.narciarnia.customer.repository.CustomerRepository;
import pl.wsb.narciarnia.equipment.repository.EquipmentRepository;

import java.time.LocalDate;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ReservationApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Test
    void exposesEquipmentCatalog() throws Exception {
        mockMvc.perform(get("/api/v1/equipment"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").isNotEmpty());
        mockMvc.perform(get("/api/v1/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").isNumber())
                .andExpect(jsonPath("$[0].fullName").isNotEmpty());
    }

    @Test
    void listsEquipmentAvailableForRequestedDates() throws Exception {
        LocalDate start = LocalDate.now().plusDays(90);
        mockMvc.perform(get("/api/v1/reservations/availability")
                        .param("startDate", start.toString())
                        .param("endDate", start.plusDays(2).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void createsReservationAndRejectsAnOverlappingRequest() throws Exception {
        var request = requestStartingIn(60);
        String body = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/api/v1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.equipment.length()").value(1));

        mockMvc.perform(post("/api/v1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("jest już zarezerwowany")));
    }

    private CreateReservationRequest requestStartingIn(int days) {
        var customer = customerRepository.findByUserAccountEmail("s855508@student.wroclaw.merito.pl").orElseThrow();
        var equipment = equipmentRepository.findBySerialNumber("NAR-SKI-001").orElseThrow();
        LocalDate start = LocalDate.now().plusDays(days);
        return new CreateReservationRequest(
                customer.getId(), start, start.plusDays(2), List.of(equipment.getId()), null);
    }
}
