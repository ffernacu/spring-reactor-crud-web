package pe.ffernacu.spring_reactor.service.Impl;

import lombok.RequiredArgsConstructor;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.springframework.stereotype.Service;
import pe.ffernacu.spring_reactor.model.Invoice;
import pe.ffernacu.spring_reactor.repo.IClientRepository;
import pe.ffernacu.spring_reactor.repo.IDishRepository;
import pe.ffernacu.spring_reactor.repo.IGenericRepository;
import pe.ffernacu.spring_reactor.repo.IInvoiceRepository;
import pe.ffernacu.spring_reactor.service.IInvoiceService;
import reactor.core.publisher.Mono;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class InvoiceServiceImpl extends IGenericServiceImpl<Invoice, String>  implements IInvoiceService {

    private final IInvoiceRepository iInvoiceRepository;
    private final IClientRepository iClientRepository;
    private final IDishRepository iDishRepository;

    @Override
    protected IGenericRepository<Invoice, String> getGenericRepo() {
        return iInvoiceRepository;
    }


    @Override
    public Mono<byte[]> generateReport(String idInvoice) {
        return iInvoiceRepository.findById(idInvoice)
                .flatMap(this::populateClient)
                .flatMap(this::populateItems)
                .map(this::generatePDF);
    }

    private Mono<Invoice> populateItems(Invoice invoice) {
        var list = invoice.getItems().stream()
                .map(item -> iDishRepository.findById(item.getDish().getId())
                        .map( dish -> {
                            item.setDish(dish);
                            return item;
                        }))
                .toList();
        return Mono.when(list).thenReturn(invoice);
    }

    private Mono<Invoice> populateClient(Invoice invoice) {
        return iClientRepository.findById(invoice.getClient().getId())
                .map(client -> {
                    invoice.setClient(client);
                    return invoice;
                });
    }

    private byte[] generatePDF(Invoice invoice) {
        try(InputStream stream = getClass().getResourceAsStream("/facturas.jrxml")){
            Map<String, Object> params = new HashMap<>();
            params.put("txt_client", invoice.getClient().getFirsName() + " " + invoice.getClient().getLastName());
            JasperReport jasperReport = JasperCompileManager.compileReport(stream);
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, params, new JRBeanCollectionDataSource(invoice.getItems()));
            return JasperExportManager.exportReportToPdf(jasperPrint);
        }
        catch (Exception e){
           return new byte[0];
        }
    }
}
