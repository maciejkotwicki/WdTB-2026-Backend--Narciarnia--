package pl.wsb.narciarnia.booking.application;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.wsb.narciarnia.booking.api.CreateReservationRequest;
import pl.wsb.narciarnia.booking.api.ReservationView;
import pl.wsb.narciarnia.booking.entity.Reservation;
import pl.wsb.narciarnia.booking.entity.ReservationStatus;
import pl.wsb.narciarnia.booking.repository.ReservationRepository;
import pl.wsb.narciarnia.booking.repository.ReservationStatusCount;
import pl.wsb.narciarnia.customer.entity.Customer;
import pl.wsb.narciarnia.customer.repository.CustomerRepository;
import pl.wsb.narciarnia.equipment.entity.Equipment;
import pl.wsb.narciarnia.equipment.api.EquipmentView;
import pl.wsb.narciarnia.equipment.repository.EquipmentRepository;
import pl.wsb.narciarnia.shared.BusinessRuleException;
import pl.wsb.narciarnia.shared.InvalidRequestException;
import pl.wsb.narciarnia.shared.ResourceNotFoundException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final EquipmentRepository equipmentRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final ReservationPolicyProperties policy;

    public ReservationService(
            ReservationRepository reservationRepository,
            CustomerRepository customerRepository,
            EquipmentRepository equipmentRepository,
            ApplicationEventPublisher eventPublisher,
            ReservationPolicyProperties policy) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.equipmentRepository = equipmentRepository;
        this.eventPublisher = eventPublisher;
        this.policy = policy;
    }

    @Transactional
    public ReservationView create(CreateReservationRequest request) {
        validateDates(request.startDate(), request.endDate());

        Customer customer = customerRepository.findById(request.customerId())
                .filter(Customer::isActive)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nie znaleziono aktywnego klienta o id " + request.customerId()));

        List<Long> equipmentIds = request.equipmentIds();
        if (new HashSet<>(equipmentIds).size() != equipmentIds.size()) {
            throw new BusinessRuleException("Ten sam sprzęt nie może wystąpić w rezerwacji więcej niż raz");
        }

        List<Equipment> equipment = equipmentRepository.lockAllByIds(equipmentIds);
        if (equipment.size() != equipmentIds.size()) {
            throw new ResourceNotFoundException("Nie znaleziono całego wskazanego sprzętu");
        }

        for (Equipment item : equipment) {
            if (!item.isActive()) {
                throw new BusinessRuleException("Sprzęt " + item.getId() + " nie jest dostępny do rezerwacji");
            }
            if (reservationRepository.isEquipmentReserved(
                    item.getId(), request.startDate(), request.endDate(), ReservationStatus.CANCELLED)) {
                throw new BusinessRuleException("Sprzęt " + item.getId() + " jest już zarezerwowany w wybranym terminie");
            }
        }

        Reservation reservation = new Reservation(
                customer, request.startDate(), request.endDate(), request.notes());
        equipment.forEach(reservation::addItem);
        Reservation saved = reservationRepository.save(reservation);
        eventPublisher.publishEvent(new ReservationCreatedEvent(saved.getId(), customer.getId()));
        return ReservationView.from(saved);
    }

    @Transactional(readOnly = true)
    public ReservationView get(Long id) {
        return reservationRepository.findWithDetailsById(id)
                .map(ReservationView::from)
                .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono rezerwacji o id " + id));
    }

    @Transactional(readOnly = true)
    public List<ReservationView> listForCustomer(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Nie znaleziono klienta o id " + customerId);
        }
        return reservationRepository.findDetailedByCustomerIdOrderByCreatedAtDesc(customerId).stream()
                .map(ReservationView::from)
                .toList();
    }

    @Transactional
    public ReservationView confirm(Long id) {
        Reservation reservation = getReservation(id);
        ReservationStatus previous = reservation.getStatus();
        reservation.confirm();
        Reservation saved = reservationRepository.save(reservation);
        eventPublisher.publishEvent(new ReservationStatusChangedEvent(id, previous, saved.getStatus()));
        return ReservationView.from(saved);
    }

    @Transactional
    public ReservationView cancel(Long id) {
        Reservation reservation = getReservation(id);
        ReservationStatus previous = reservation.getStatus();
        reservation.cancel();
        Reservation saved = reservationRepository.save(reservation);
        eventPublisher.publishEvent(new ReservationStatusChangedEvent(id, previous, saved.getStatus()));
        return ReservationView.from(saved);
    }

    @Transactional(readOnly = true)
    public List<ReservationStatusCount> statusSummary() {
        return reservationRepository.countReservationsByStatus();
    }

    @Transactional(readOnly = true)
    public List<EquipmentView> availableEquipment(LocalDate startDate, LocalDate endDate) {
        validateDates(startDate, endDate);
        return equipmentRepository.findAvailableBetween(startDate, endDate, ReservationStatus.CANCELLED).stream()
                .map(EquipmentView::from)
                .toList();
    }

    private Reservation getReservation(Long id) {
        return reservationRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono rezerwacji o id " + id));
    }

    private void validateDates(LocalDate startDate, LocalDate endDate) {
        if (startDate.isBefore(LocalDate.now())) {
            throw new InvalidRequestException("Data rozpoczęcia nie może być w przeszłości");
        }
        if (!endDate.isAfter(startDate)) {
            throw new InvalidRequestException("Data zakończenia musi być późniejsza niż data rozpoczęcia");
        }
        if (ChronoUnit.DAYS.between(startDate, endDate) > policy.getMaxRentalDays()) {
            throw new InvalidRequestException("Rezerwacja może trwać maksymalnie "
                    + policy.getMaxRentalDays() + " dni");
        }
    }
}
