package pe.ffernacu.spring_reactor.service;

import pe.ffernacu.spring_reactor.model.Invoice;
import reactor.core.publisher.Mono;

public interface IInvoiceService extends IGenericService<Invoice, String>{
    Mono<byte []> generateReport(String idInvoice);
}
