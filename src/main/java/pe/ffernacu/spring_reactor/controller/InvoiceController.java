package pe.ffernacu.spring_reactor.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.*;
import pe.ffernacu.spring_reactor.dto.InvoiceDTO;
import pe.ffernacu.spring_reactor.model.Invoice;
import pe.ffernacu.spring_reactor.service.IInvoiceService;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URI;

@RestController
@RequestMapping("/v1/invoices")
@RequiredArgsConstructor
public class InvoiceController {
    private final IInvoiceService iInvoiceService;

    @Qualifier("invoiceMapper")
    private final ModelMapper modelMapper;

    @GetMapping
    public Mono<ResponseEntity<Flux<InvoiceDTO>>> findAll(){
         Flux<InvoiceDTO> fx = iInvoiceService.findAll().map(this::convertToDto);
         return Mono.just(ResponseEntity
                .ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(fx));
    }

    @PostMapping
    public Mono<ResponseEntity<InvoiceDTO>> save(@Valid @RequestBody InvoiceDTO invoiceDTO, final ServerHttpRequest req){
         return iInvoiceService.save(convertToDocument(invoiceDTO))
                 .map(this::convertToDto)
                 .map(m ->
                     ResponseEntity
                             .created(URI.create(req.getURI() + "/" + m.getId()))
                             .contentType(MediaType.APPLICATION_JSON)
                             .body(m)
                 );

    }

    @PutMapping("/update")
    public Mono<ResponseEntity<InvoiceDTO>> update(@Valid @RequestBody InvoiceDTO invoiceDTO, @RequestParam String id) {
        return iInvoiceService.update(id, convertToDocument(invoiceDTO))
                .map(this::convertToDto)
                .map(m -> ResponseEntity
                        .accepted()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(m) );}

    @GetMapping("/{id}")
    public Mono<ResponseEntity<InvoiceDTO>> findById(@PathVariable String id){
        return iInvoiceService.findById(id)
                .map(this::convertToDto)
                .map(m -> ResponseEntity
                        .ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(m))
                .defaultIfEmpty(ResponseEntity.noContent().build());
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Boolean>> deleteById(@PathVariable String id){
        return iInvoiceService.deleteById(id)
                .flatMap(fm -> {
                    if(fm){
                        return Mono.just(ResponseEntity.noContent().build());
                    }
                    else{
                        return Mono.just(ResponseEntity.notFound().build());
                    }
                });
        //fm -> fm ? Mono.just(ResponseEntity.noContent().build()) : Mono.just(ResponseEntity.notFound().build())
    }

    @GetMapping("/generateReport/{id}")
    public Mono<ResponseEntity<byte[]>> generateReport(@PathVariable String id){
        return iInvoiceService.generateReport(id)
                .map(bytes -> ResponseEntity
                        .ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(bytes))
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    private InvoiceDTO convertToDto(Invoice invoice){
        return modelMapper.map(invoice, InvoiceDTO.class);
    }

    private Invoice convertToDocument(InvoiceDTO invoiceDTO){
       return modelMapper.map(invoiceDTO, Invoice.class);
    }
}
