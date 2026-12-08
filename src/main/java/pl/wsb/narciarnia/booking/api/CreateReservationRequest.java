package pl.wsb.narciarnia.booking.api;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record CreateReservationRequest(
        @NotNull @Positive Long customerId,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        @NotEmpty List<@NotNull @Positive Long> equipmentIds,
        @Size(max = 500) String notes) {
}
