package pe.ffernacu.spring_reactor.handler;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import pe.ffernacu.spring_reactor.dto.DishDTO;
import pe.ffernacu.spring_reactor.dto.InvoiceDTO;
import pe.ffernacu.spring_reactor.model.Invoice;
import pe.ffernacu.spring_reactor.service.IInvoiceService;
import pe.ffernacu.spring_reactor.validator.RequestValidator;
import reactor.core.publisher.Mono;

import java.net.URI;

@Component
@RequiredArgsConstructor
public class InvoiceHandler {
    private final IInvoiceService iInvoiceService;

    @Qualifier("invoiceMapper")
    private final ModelMapper modelMapper;

    private final RequestValidator requestValidator;

    public Mono<ServerResponse> findAll(ServerRequest request){
        return ServerResponse
                .ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(iInvoiceService.findAll()
                        .map(this::convertToDto), DishDTO.class);
    }

    public Mono<ServerResponse> findById(ServerRequest request){
        String id = request.pathVariable("id");
        return iInvoiceService.findById(id)
                .map(this::convertToDto)
                .flatMap(e -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(BodyInserters.fromValue(e)))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> save(ServerRequest request){
        Mono<InvoiceDTO> invoiceDTOMono = request.bodyToMono(InvoiceDTO.class);
        return  invoiceDTOMono
                .flatMap(requestValidator::validate)
                .flatMap(e-> iInvoiceService.save(convertToDocument(e)))
                .map(this::convertToDto)
                .flatMap(e -> ServerResponse
                        .created(URI.create(request.uri().toString().concat("/").concat(e.getId())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(BodyInserters.fromValue(e)));
    }

    public Mono<ServerResponse> update(ServerRequest request){
        String id = request.pathVariable("id");
        Mono<InvoiceDTO> invoiceDTOMono = request.bodyToMono(InvoiceDTO.class);
        return invoiceDTOMono
                .flatMap(e -> {
                    e.setId(id);
                    return iInvoiceService.update(id, convertToDocument(e));
                })
                .map(this::convertToDto)
                .flatMap(e -> ServerResponse
                        .accepted()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(BodyInserters.fromValue(e)));
    }

    public Mono<ServerResponse> delete(ServerRequest request){
        String id = request.pathVariable("id");
        return iInvoiceService.deleteById(id)
                .flatMap(e -> {
                    if (e.equals(true)) return ServerResponse.noContent().build();
                    else return ServerResponse.notFound().build();
                });
    }

    private InvoiceDTO convertToDto(Invoice invoice){
        return modelMapper.map(invoice, InvoiceDTO.class);
    }

    private Invoice convertToDocument(InvoiceDTO invoiceDTO){
        return modelMapper.map(invoiceDTO, Invoice.class);
    }

}
