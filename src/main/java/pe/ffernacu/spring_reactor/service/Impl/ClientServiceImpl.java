package pe.ffernacu.spring_reactor.service.Impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.ffernacu.spring_reactor.model.Client;
import pe.ffernacu.spring_reactor.repo.IClientRepository;
import pe.ffernacu.spring_reactor.repo.IGenericRepository;
import pe.ffernacu.spring_reactor.service.IClientService;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl extends IGenericServiceImpl<Client, String> implements IClientService {

    private final IClientRepository iClientRepository;

    @Override
    protected IGenericRepository<Client, String> getGenericRepo() {
        return iClientRepository;
    }

    /**
     * es posible sobrescribir metodos si necesitan algun proceso previo
     */
    @Override
    public Mono<Client> save(Client client) {
        //proceso previo
        return super.save(client);
    }
}
