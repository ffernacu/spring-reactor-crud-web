package pe.ffernacu.spring_reactor.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.PageRequest;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.ffernacu.spring_reactor.dto.DishDTO;
import pe.ffernacu.spring_reactor.model.Dish;
import pe.ffernacu.spring_reactor.pagination.PageSupport;
import pe.ffernacu.spring_reactor.service.IDishService;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URI;

import static org.springframework.hateoas.server.reactive.WebFluxLinkBuilder.linkTo;
import static org.springframework.hateoas.server.reactive.WebFluxLinkBuilder.methodOn;

@RestController
@RequestMapping("/v1/dishes")
@RequiredArgsConstructor
public class DishController {
    private final IDishService iDishService;

    @Qualifier("defaultMapper")
    private final ModelMapper modelMapper;

    @PreAuthorize("@authValidator.hasAccess()")
    @GetMapping
    public Mono<ResponseEntity<Flux<DishDTO>>> findAll(){
         Flux<DishDTO> fx = iDishService.findAll().map(this::convertToDto);
         return Mono.just(ResponseEntity
                .ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(fx));
    }

    @PostMapping
    public Mono<ResponseEntity<DishDTO>> save(@Valid @RequestBody DishDTO dishDto, final ServerHttpRequest req){
         return iDishService.save(convertToDocument(dishDto))
                 .map(this::convertToDto)
                 .map(m ->
                     ResponseEntity
                             .created(URI.create(req.getURI() + "/" + m.getId()))
                             .contentType(MediaType.APPLICATION_JSON)
                             .body(m)
                 );

    }

    @PutMapping("/update")
    public Mono<ResponseEntity<DishDTO>> update(@Valid @RequestBody DishDTO dishDTO, @RequestParam String id) {
        return iDishService.update(id, convertToDocument(dishDTO))
                .map(this::convertToDto)
                .map(m -> ResponseEntity
                        .accepted()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(m) );}

    @GetMapping("/{id}")
    public Mono<ResponseEntity<DishDTO>> findById(@PathVariable String id){
        return iDishService.findById(id)
                .map(this::convertToDto)
                .map(m -> ResponseEntity
                        .ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(m))
                .defaultIfEmpty(ResponseEntity.noContent().build());
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Boolean>> deleteById(@PathVariable String id){
        return iDishService.deleteById(id)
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

    @GetMapping("/pageable")
    public Mono<ResponseEntity<PageSupport<DishDTO>>> getPage(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ){
        return iDishService.getPage(Dish.class, PageRequest.of(page, size))
                .map(ps -> new PageSupport<>(
                        ps.getContent().stream().map(this::convertToDto).toList(),
                        ps.getPageNumber(),
                        ps.getPageSize(),
                        ps.getTotalElements()
                ))
                .map(pageSupport -> ResponseEntity
                        .ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(pageSupport))
                .defaultIfEmpty(ResponseEntity.noContent().build());
    }

    private Dish dishHateoas;
    @GetMapping("/hateoas/{id}")
    public Mono<EntityModel<Dish>> getHateoas(@PathVariable String id){
        Mono<Link> monoLink = linkTo(methodOn(DishController.class).findById(id)).withRel("dish-link").toMono();

        //Practica no recomendad por patron bloqueante
        /*return iDishService.findById(id)
                .map(dish -> EntityModel.of(dish, monoLink.block()));*/

        //Practica comun por variable global
        /*return iDishService.findById(id)
                .flatMap(dish -> {
                    dishHateoas = dish;
                    return monoLink;
                })
                .map(link -> EntityModel.of(dishHateoas, link));*/
        //Practica redundante por uso de muchos maps
        /*return iDishService.findById(id)
                .flatMap(dish -> monoLink
                        .map(link -> EntityModel.of(dish, link)));*/
        //Practica recomendada
        return iDishService.findById(id)
                .zipWith(monoLink, (e, link) -> EntityModel.of(e, link));

    }

    private DishDTO convertToDto(Dish dish){
        return modelMapper.map(dish, DishDTO.class);
    }

    private Dish convertToDocument(DishDTO dishDTO){
       return modelMapper.map(dishDTO, Dish.class);
    }
}
