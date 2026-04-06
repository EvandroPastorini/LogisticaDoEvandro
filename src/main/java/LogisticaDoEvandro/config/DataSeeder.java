package LogisticaDoEvandro.config;

import LogisticaDoEvandro.entity.Invoice;
import LogisticaDoEvandro.entity.InvoiceStatus;
import LogisticaDoEvandro.entity.User;
import LogisticaDoEvandro.repository.InvoiceRepository;
import LogisticaDoEvandro.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final InvoiceRepository invoiceRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            UserRepository userRepository,
            InvoiceRepository invoiceRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.invoiceRepository = invoiceRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedAdminUser();
        seedInvoices();
    }

    private void seedAdminUser() {
        userRepository.findByEmail("admin@invoice.com").orElseGet(() -> {
            User user = new User();
            user.setName("Administrador");
            user.setEmail("admin@invoice.com");
            user.setPassword(passwordEncoder.encode("123456"));
            return userRepository.save(user);
        });
    }

    private void seedInvoices() {
        if (invoiceRepository.count() > 0) {
            return;
        }

        invoiceRepository.save(buildInvoice(
                "INV-2026-0001",
                "Empresa Alpha",
                "Mensalidade do sistema",
                "1500.00",
                LocalDate.of(2026, 4, 15),
                InvoiceStatus.PENDING
        ));
        invoiceRepository.save(buildInvoice(
                "INV-2026-0002",
                "Empresa Beta",
                "Licenca anual",
                "4200.00",
                LocalDate.of(2026, 4, 5),
                InvoiceStatus.PAID
        ));
        invoiceRepository.save(buildInvoice(
                "INV-2026-0003",
                "Empresa Gama",
                "Consultoria tecnica",
                "980.00",
                LocalDate.of(2026, 3, 25),
                InvoiceStatus.OVERDUE
        ));
        invoiceRepository.save(buildInvoice(
                "INV-2026-0004",
                "Empresa Delta",
                "Setup inicial",
                "2100.00",
                LocalDate.of(2026, 4, 22),
                InvoiceStatus.PENDING
        ));
        invoiceRepository.save(buildInvoice(
                "INV-2026-0005",
                "Empresa Omega",
                "Treinamento cancelado",
                "750.00",
                LocalDate.of(2026, 4, 12),
                InvoiceStatus.CANCELED
        ));
    }

    private Invoice buildInvoice(
            String number,
            String customerName,
            String description,
            String amount,
            LocalDate dueDate,
            InvoiceStatus status
    ) {
        Invoice invoice = new Invoice();
        invoice.setNumber(number);
        invoice.setCustomerName(customerName);
        invoice.setDescription(description);
        invoice.setAmount(new BigDecimal(amount));
        invoice.setDueDate(dueDate);
        invoice.setStatus(status);
        return invoice;
    }
}
