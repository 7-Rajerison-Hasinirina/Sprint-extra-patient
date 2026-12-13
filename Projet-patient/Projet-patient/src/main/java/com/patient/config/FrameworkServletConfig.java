package com.patient.config;

import org.springframework.boot.web.servlet.ServletListenerRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import controllers.FrontServletController;
import jakarta.servlet.ServletContextListener;
import listener.FrameworkContextListener;

@Configuration
public class FrameworkServletConfig {

    @Bean
    public ServletListenerRegistrationBean<ServletContextListener> frameworkListenerRegistration() {
        ServletListenerRegistrationBean<ServletContextListener> registration = new ServletListenerRegistrationBean<>(
                new FrameworkContextListener());
        return registration;
    }

    @Bean
    public ServletRegistrationBean<FrontServletController> frameworkServletRegistration() {
        ServletRegistrationBean<FrontServletController> registration = new ServletRegistrationBean<>(
                new FrontServletController());
        registration.setName("frameworkServlet");
        registration.setLoadOnStartup(1);
        registration.addUrlMappings("/login", "/logout", "/patients", "/patients/*", "/users", "/users/*",
                "/consultations", "/consultations/*", "/api/patients", "/api/patients/*",
                "/api/medicaments", "/api/medicaments/*");
        registration.addInitParameter("Controllers", "com.patient.controller");
        return registration;
    }
}
