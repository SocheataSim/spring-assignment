package co.istad.restfulemployeeapi.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    //inject property from application.yaml by using annotaion @Value
    @Value("${media.client-url}")
    private String clientUrl; //kleng client access
    @Value("${media.location}")
    private String mediaLocation; //kleng yg store tuk
    //override add method handler

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(clientUrl+"/**") //"/**": represent each file name
                .addResourceLocations("file:"+ mediaLocation);
    }
}
