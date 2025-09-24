package pe.ffernacu.spring_reactor.service.Impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.ffernacu.spring_reactor.model.Invoice;
import pe.ffernacu.spring_reactor.repo.IGenericRepository;
import pe.ffernacu.spring_reactor.repo.IInvoiceRepository;
import pe.ffernacu.spring_reactor.service.IInvoiceService;

@Service
@RequiredArgsConstructor
public class InvoiceServiceImpl extends IGenericServiceImpl<Invoice, String>  implements IInvoiceService {

    private final IInvoiceRepository iInvoiceRepository;

    @Override
    protected IGenericRepository<Invoice, String> getGenericRepo() {
        return iInvoiceRepository;
    }
}
