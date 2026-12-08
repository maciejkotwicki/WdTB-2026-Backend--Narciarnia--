package pl.wsb.narciarnia.booking.application;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "narciarnia.reservation")
public class ReservationPolicyProperties {

    @Min(1)
    @Max(90)
    private int maxRentalDays = 30;

    private boolean autoCompleteExpiredReservations;

    public int getMaxRentalDays() {
        return maxRentalDays;
    }

    public void setMaxRentalDays(int maxRentalDays) {
        this.maxRentalDays = maxRentalDays;
    }

    public boolean isAutoCompleteExpiredReservations() {
        return autoCompleteExpiredReservations;
    }

    public void setAutoCompleteExpiredReservations(boolean autoCompleteExpiredReservations) {
        this.autoCompleteExpiredReservations = autoCompleteExpiredReservations;
    }
}
