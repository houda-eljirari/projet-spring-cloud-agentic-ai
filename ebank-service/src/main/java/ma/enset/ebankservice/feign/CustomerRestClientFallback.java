package ma.enset.ebankservice.feign;

import ma.enset.ebankservice.model.Customer;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CustomerRestClientFallback implements CustomerRestClient {

    @Override
    public Customer getCustomerById(Long id) {
        Customer customer = new Customer();
        customer.setId(id);
        customer.setName("Client Indisponible (Fallback)");
        customer.setEmail("non.disponible@ebank.ma");
        return customer;
    }

    @Override
    public List<Customer> getAllCustomers() {
        return List.of();
    }
}