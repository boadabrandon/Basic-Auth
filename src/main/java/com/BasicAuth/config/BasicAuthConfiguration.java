package com.BasicAuth.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class BasicAuthConfiguration {

    @Value("${app.security.usernameAdmin}")
    private String usernameAdmin;

    @Value("${app.security.passwordAdmin}")
    private String passwordAdmin;

    @Value("${app.security.rolAdmin}")
    private String rolAdmin;

    @Value("${app.security.usernameManager}")
    private String usernameManager;

    @Value("${app.security.passwordManager}")
    private String passwordManager;

    @Value("${app.security.rolManager}")
    private String rolManager;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(authorizedRequest ->
                        authorizedRequest.requestMatchers("api/public").permitAll()
                                .requestMatchers("/api/private").hasRole(rolAdmin)
                                .requestMatchers("/api/manager").hasRole(rolManager)
                                .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(){
        PasswordEncoder encoder = passwordEncoder();
        UserDetails userDetailsAdmin = User.builder()
                .username(usernameAdmin)
                .password(encoder.encode(passwordAdmin))
                .roles(rolAdmin)
                .build();
        UserDetails userDetailsManager = User.builder()
                .username(usernameManager)
                .password(encoder.encode(passwordManager))
                .roles(rolManager)
                .build();
        return new InMemoryUserDetailsManager(userDetailsAdmin, userDetailsManager);
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }
}
