package pe.ffernacu.spring_reactor.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.*;
import pe.ffernacu.spring_reactor.dto.ClientDTO;
import pe.ffernacu.spring_reactor.model.Client;
import pe.ffernacu.spring_reactor.service.IClientService;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URI;

@RestController
@RequestMapping("/v1/clients")
@RequiredArgsConstructor
public class ClientController {
    private final IClientService iClientService;

    @Qualifier("clientMapper")
    private final ModelMapper modelMapper;

    @GetMapping
    public Mono<ResponseEntity<Flux<ClientDTO>>> findAll(){
         Flux<ClientDTO> fx = iClientService.findAll().map(this::convertToDto);
         return Mono.just(ResponseEntity
                .ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(fx));
    }

    @PostMapping
    public Mono<ResponseEntity<ClientDTO>> save(@Valid @RequestBody ClientDTO clientDTO, final ServerHttpRequest req){
         return iClientService.save(convertToDocument(clientDTO))
                 .map(this::convertToDto)
                 .map(m ->
                     ResponseEntity
                             .created(URI.create(req.getURI() + "/" + m.getId()))
                             .contentType(MediaType.APPLICATION_JSON)
                             .body(m)
                 );

    }

    @PutMapping("/update")
    public Mono<ResponseEntity<ClientDTO>> update(@Valid @RequestBody ClientDTO clientDTO, @RequestParam String id) {
        return iClientService.update(id, convertToDocument(clientDTO))
                .map(this::convertToDto)
                .map(m -> ResponseEntity
                        .accepted()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(m) );}

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ClientDTO>> findById(@PathVariable String id){
        return iClientService.findById(id)
                .map(this::convertToDto)
                .map(m -> ResponseEntity
                        .ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(m))
                .defaultIfEmpty(ResponseEntity.noContent().build());
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Boolean>> deleteById(@PathVariable String id){
        return iClientService.deleteById(id)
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

    private ClientDTO convertToDto(Client client){
        return modelMapper.map(client, ClientDTO.class);
    }

    private Client convertToDocument(ClientDTO clientDTO){
       return modelMapper.map(clientDTO, Client.class);
    }
}
