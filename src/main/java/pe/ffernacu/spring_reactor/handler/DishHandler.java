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
import pe.ffernacu.spring_reactor.model.Dish;
import pe.ffernacu.spring_reactor.service.IDishService;
import pe.ffernacu.spring_reactor.validator.RequestValidator;
import reactor.core.publisher.Mono;

import java.net.URI;

@Component
@RequiredArgsConstructor
public class DishHandler {
    private final IDishService iDishService;

    @Qualifier("defaultMapper")
    private final ModelMapper modelMapper;

    //private final Validator validator;
    private final RequestValidator requestValidator;

    public Mono<ServerResponse> findAll(ServerRequest request){
        return ServerResponse
                .ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(iDishService.findAll()
                        .map(this::convertToDto), DishDTO.class);
    }

    public Mono<ServerResponse> findById(ServerRequest request){
        String id = request.pathVariable("id");
        return iDishService.findById(id)
                .map(this::convertToDto)
                .flatMap(e -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(BodyInserters.fromValue(e)))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> save(ServerRequest request){
        Mono<DishDTO> dishDTOMono = request.bodyToMono(DishDTO.class);
        return  dishDTOMono
                .flatMap(requestValidator::validate)
                .flatMap(e-> iDishService.save(convertToDocument(e)))
                .map(this::convertToDto)
                .flatMap(e -> ServerResponse
                        .created(URI.create(request.uri().toString().concat("/").concat(e.getId())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(BodyInserters.fromValue(e)));

        /*VALIDACION VERBOSA
        return clientDTOMono
                .flatMap(e -> {
                    Errors errors = new BeanPropertyBindingResult(e, DishDTO.class.getName());
                    validator.validate(e, errors);
                    if(errors.hasErrors()){
                        return Flux.fromIterable(errors.getFieldErrors())
                                .map(error -> new ValidationDTO(error.getField(), error.getDefaultMessage()))
                                .collectList()
                                .flatMap(list -> ServerResponse
                                        .badRequest()
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .body(BodyInserters.fromValue(list)));

                    }
                    else{
                        return iClientService.save(convertToDocument(e))
                                .map(this::convertToDto)
                                .flatMap(dto -> ServerResponse
                                        .created(URI.create(request.uri().toString().concat("/").concat(e.getId())))
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .body(BodyInserters.fromValue(dto)));
                    }
                });*/

        /* SIN VALIDACION
        return  clientDTOMono
                .flatMap(e-> iClientService.save(convertToDocument(e)))
                .map(this::convertToDto)
                .flatMap(e -> ServerResponse
                        .created(URI.create(request.uri().toString().concat("/").concat(e.getId())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(BodyInserters.fromValue(e)));*/
    }

    public Mono<ServerResponse> update(ServerRequest request){
        String id = request.pathVariable("id");
        Mono<DishDTO> dishDTOMono = request.bodyToMono(DishDTO.class);
        return dishDTOMono
                .flatMap(requestValidator::validate)
                .flatMap(e -> {
                    e.setId(id);
                    return iDishService.update(id, convertToDocument(e));
                })
                .map(this::convertToDto)
                .flatMap(e -> ServerResponse
                        .accepted()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(BodyInserters.fromValue(e)));
    }

    public Mono<ServerResponse> delete(ServerRequest request){
        String id = request.pathVariable("id");
        return iDishService.deleteById(id)
                .flatMap(e -> {
                    if (e.equals(true)) return ServerResponse.noContent().build();
                    else return ServerResponse.notFound().build();
                });
    }

    private DishDTO convertToDto(Dish dish){
        return modelMapper.map(dish, DishDTO.class);
    }

    private Dish convertToDocument(DishDTO dishDTO){
        return modelMapper.map(dishDTO, Dish.class);
    }

}
