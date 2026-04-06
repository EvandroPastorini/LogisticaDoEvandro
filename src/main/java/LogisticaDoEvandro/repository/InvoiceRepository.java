package LogisticaDoEvandro.repository;

import LogisticaDoEvandro.entity.Invoice;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface InvoiceRepository extends JpaRepository<Invoice, Long>, JpaSpecificationExecutor<Invoice> {

    boolean existsByNumber(String number);

    Optional<Invoice> findByNumber(String number);
}
