package io.github.vkvish19.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC configuration to register custom interceptors.
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private QueryCountInterceptor queryCountInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Register query count interceptor for all API endpoints
        registry.addInterceptor(queryCountInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/actuator/**"); // Exclude actuator endpoints
    }
}

