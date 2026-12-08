package pl.wsb.narciarnia.customer.application;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.wsb.narciarnia.customer.api.CustomerView;
import pl.wsb.narciarnia.customer.repository.CustomerRepository;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public List<CustomerView> listActiveCustomers() {
        return customerRepository.findAllByActiveTrueOrderByFullNameAsc().stream()
                .map(CustomerView::from)
                .toList();
    }
}
