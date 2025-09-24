package pe.ffernacu.spring_reactor.config;

import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pe.ffernacu.spring_reactor.dto.ClientDTO;
import pe.ffernacu.spring_reactor.dto.InvoiceDTO;
import pe.ffernacu.spring_reactor.model.Client;
import pe.ffernacu.spring_reactor.model.Invoice;

import java.time.LocalDate;

/**
 * ModelMapper: para manejar las no coincidencias
 */
@Configuration
public class MapperConfig {

    @Bean("defaultMapper")
    public ModelMapper defaultMapper() {
        return new ModelMapper();
    }

    @Bean("clientMapper")
    public ModelMapper clientMapper(){
        ModelMapper mapper = new ModelMapper();
        mapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);

        mapper.createTypeMap(Client.class, ClientDTO.class)
                .addMapping(Client::getFirsName, (dest, v) -> dest.setName((String) v))
                .addMapping(Client::getLastName, (dest, v) -> dest.setSurname((String) v))
                .addMapping(Client::getBirtDate, (dest, v) -> dest.setBirthDateClient((LocalDate) v))
                .addMapping(Client::getUrlPhoto, (dest, v) -> dest.setPicture((String) v));

        mapper.createTypeMap(ClientDTO.class, Client.class)
                .addMapping(ClientDTO::getName, (dest, v) -> dest.setFirsName((String) v))
                .addMapping(ClientDTO::getSurname, (dest, v) -> dest.setLastName((String) v))
                .addMapping(ClientDTO::getBirthDateClient, (dest, v) -> dest.setBirtDate((LocalDate) v))
                .addMapping(ClientDTO::getPicture, (dest, v) -> dest.setUrlPhoto((String) v));

        return mapper;
    }

    @Bean("invoiceMapper")
    public ModelMapper invoiceMapper(){
        ModelMapper mapper = new ModelMapper();
        mapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);

        mapper.createTypeMap(Invoice.class, InvoiceDTO.class)
                .addMapping(invoice -> invoice.getClient().getFirsName(), (des, v) -> des.getClient().setName((String) v))
                .addMapping(invoice -> invoice.getClient().getLastName(), (des, v) -> des.getClient().setSurname((String) v));

        mapper.createTypeMap(InvoiceDTO.class, Invoice.class)
                .addMapping(invoice -> invoice.getClient().getName(), (des, v) -> des.getClient().setFirsName((String) v))
                .addMapping(invoice -> invoice.getClient().getSurname(), (des, v) -> des.getClient().setLastName((String) v));

        return mapper;
    }
}
