package pl.wsb.narciarnia.customer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.wsb.narciarnia.customer.entity.Customer;

import java.util.Optional;
import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByUserAccountId(Long userAccountId);

    Optional<Customer> findByUserAccountEmail(String email);

    List<Customer> findAllByActiveTrueOrderByFullNameAsc();
}
