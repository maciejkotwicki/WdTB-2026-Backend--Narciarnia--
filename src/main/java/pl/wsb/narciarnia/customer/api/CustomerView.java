package pl.wsb.narciarnia.customer.api;

import pl.wsb.narciarnia.customer.entity.Customer;

public record CustomerView(Long id, String fullName) {

    public static CustomerView from(Customer customer) {
        return new CustomerView(customer.getId(), customer.getFullName());
    }
}
