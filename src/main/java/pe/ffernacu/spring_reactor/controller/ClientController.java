package pe.ffernacu.spring_reactor.controller;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.cloudinary.json.JSONObject;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.*;
import pe.ffernacu.spring_reactor.dto.ClientDTO;
import pe.ffernacu.spring_reactor.model.Client;
import pe.ffernacu.spring_reactor.service.IClientService;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.File;
import java.net.URI;
import java.nio.file.Files;
import java.util.Map;

@RestController
@RequestMapping("/v1/clients")
@RequiredArgsConstructor
public class ClientController {
    private final IClientService iClientService;

    private final Cloudinary cloudinary;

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

    @PostMapping("/v1/upload/{id}")
    public Mono<ResponseEntity<ClientDTO>> uploadV1(@PathVariable String id, @RequestPart("file") FilePart filePart){
        return iClientService.findById(id)
                .flatMap(client -> {
                    try{
                        File file = Files.createTempFile("temp", filePart.filename()).toFile();
                        filePart.transferTo(file).block();
                        Map<String, Object > response = cloudinary.uploader().upload(file, ObjectUtils.asMap("resource_type", "auto"));
                        JSONObject jsonObject = new JSONObject(response);
                        String url = jsonObject.getString("url");
                        client.setUrlPhoto(url);
                        return iClientService.update(id, client)
                                .map(this::convertToDto)
                                .map(e -> ResponseEntity.ok().body(e));
                    }
                    catch (Exception e){
                        return Mono.just(ResponseEntity.badRequest().build());
                    }
                });
    }

    @PostMapping("/v2/upload/{id}")
    public Mono<ResponseEntity<ClientDTO>> uploadV2(@PathVariable String id, @RequestPart("file") FilePart filePart){

        Mono<File> tempFileMono = Mono.fromCallable(() -> Files.createTempFile("temp", filePart.filename()).toFile());
        Mono<Client> clientMono = iClientService.findById(id);

        return tempFileMono
                .flatMap(tmpFile -> filePart.transferTo(tmpFile).thenReturn(tmpFile))
                .flatMap(tmpFile -> uploadToCloudinary(tmpFile)
                        .zipWith(clientMono, (url, client) -> {
                            client.setUrlPhoto(url);
                            return client;
                        }))
                .flatMap(client -> iClientService.update(id, client))
                .map(this::convertToDto)
                .map(e -> ResponseEntity.ok().body(e));
    }

    private Mono<String> uploadToCloudinary(File tmpFile) {
        return Mono.fromCallable(() -> {
            Map<String, Object > response = cloudinary.uploader().upload(tmpFile, ObjectUtils.asMap("resource_type", "auto"));
            JSONObject jsonObject = new JSONObject(response);
            return jsonObject.getString("url");
        });
    }

    private ClientDTO convertToDto(Client client){
        return modelMapper.map(client, ClientDTO.class);
    }

    private Client convertToDocument(ClientDTO clientDTO){
       return modelMapper.map(clientDTO, Client.class);
    }
}
