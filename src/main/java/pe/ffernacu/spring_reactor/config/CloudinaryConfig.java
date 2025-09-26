package pe.ffernacu.spring_reactor.config;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CloudinaryConfig {

    @Bean
    public Cloudinary cloudinary(){
        return new Cloudinary(
                ObjectUtils.asMap(
                        "cloud_name", "dy7irnx9p",
                        "api_key", "941833979779534",
                        "api_secret","RYJ9rlIZf6TH1Uat1l52Y6fRvkE"
                ));
    }
}
