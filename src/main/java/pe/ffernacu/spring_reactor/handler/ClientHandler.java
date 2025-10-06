package pe.ffernacu.spring_reactor.handler;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import pe.ffernacu.spring_reactor.dto.ClientDTO;
import pe.ffernacu.spring_reactor.model.Client;
import pe.ffernacu.spring_reactor.service.IClientService;
import pe.ffernacu.spring_reactor.validator.RequestValidator;
import reactor.core.publisher.Mono;

import java.net.URI;

@Component
@RequiredArgsConstructor
public class ClientHandler {
    private final IClientService iClientService;

    @Qualifier("clientMapper")
    private final ModelMapper modelMapper;

    private final RequestValidator requestValidator;

    public Mono<ServerResponse> findAll(ServerRequest request){
        return ServerResponse
                .ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(iClientService.findAll()
                        .map(this::convertToDto), ClientDTO.class);
    }

    public Mono<ServerResponse> findById(ServerRequest request){
        String id = request.pathVariable("id");
        return iClientService.findById(id)
                .map(this::convertToDto)
                .flatMap(e -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(BodyInserters.fromValue(e)))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> save(ServerRequest request){
        Mono<ClientDTO> clientDTOMono = request.bodyToMono(ClientDTO.class);

        /*VALIDACION RESUMIDA*/
        return  clientDTOMono
                .flatMap(requestValidator::validate)
                .flatMap(e-> iClientService.save(convertToDocument(e)))
                .map(this::convertToDto)
                .flatMap(e -> ServerResponse
                        .created(URI.create(request.uri().toString().concat("/").concat(e.getId())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(BodyInserters.fromValue(e)));
    }

    public Mono<ServerResponse> update(ServerRequest request){
        String id = request.pathVariable("id");
        Mono<ClientDTO> clientDTOMono = request.bodyToMono(ClientDTO.class);
        return clientDTOMono
                .flatMap(requestValidator::validate)
                .flatMap(e -> {
                    e.setId(id);
                    return iClientService.update(id, convertToDocument(e));
                })
                .map(this::convertToDto)
                .flatMap(e -> ServerResponse
                        .accepted()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(BodyInserters.fromValue(e)));
    }

    public Mono<ServerResponse> delete(ServerRequest request){
        String id = request.pathVariable("id");
        return iClientService.deleteById(id)
                .flatMap(e -> {
                    if (e.equals(true)) return ServerResponse.noContent().build();
                    else return ServerResponse.notFound().build();
                });
    }

    private ClientDTO convertToDto(Client dish){
        return modelMapper.map(dish, ClientDTO.class);
    }

    private Client convertToDocument(ClientDTO clientDTO){
        return modelMapper.map(clientDTO, Client.class);
    }

}
