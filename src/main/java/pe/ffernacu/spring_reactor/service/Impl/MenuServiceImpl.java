package pe.ffernacu.spring_reactor.service.Impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.ffernacu.spring_reactor.model.Menu;
import pe.ffernacu.spring_reactor.repo.IGenericRepository;
import pe.ffernacu.spring_reactor.repo.IMenuRepository;
import pe.ffernacu.spring_reactor.service.IMenuService;
import reactor.core.publisher.Flux;

@Service
@RequiredArgsConstructor
public class MenuServiceImpl extends IGenericServiceImpl<Menu, String> implements IMenuService {

    private final IMenuRepository iMenuRepository;

    @Override
    public Flux<Menu> getMenus(String[] roles) {
        return iMenuRepository.getMenu(roles);
    }

    @Override
    protected IGenericRepository<Menu, String> getGenericRepo() {
        return iMenuRepository;
    }
}
