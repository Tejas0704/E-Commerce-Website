package com.ecom.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
public class SecurityConfig {

    @Autowired
    private AuthenticationSuccessHandler authenticationSuccessHandler;

    @Autowired
    @Lazy
    private AuthFailureHandlerImpl authFailureHandlerImpl;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return new UserDetailsServiceImpl();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider();
        authenticationProvider.setUserDetailsService(userDetailsService());
        authenticationProvider.setPasswordEncoder(passwordEncoder());
        return authenticationProvider;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.disable())
            .authorizeHttpRequests(req -> req
                // 1. URLs that ANYONE can visit (including the Product List)
                .requestMatchers("/products", "/", "/signin", "/register", "/saveUser", "/img/**", "/css/**", "/js/**").permitAll()
                
                // 2. URLs that only USER can visit (Add to Cart, My Profile)
                .requestMatchers("/user/**").hasRole("USER")
                
                // 3. URLs that only ADMIN can visit (Edit/Delete Products, Manage Orders)
                .requestMatchers("/admin/**").hasRole("ADMIN")
                
                // 4. Everything else requires authentication
                .anyRequest().authenticated())
            
            .formLogin(form -> form
                .loginPage("/signin")
                .loginProcessingUrl("/login")
                .failureHandler(authFailureHandlerImpl)
                .successHandler(authenticationSuccessHandler) // Redirects Admin to /admin and User to /
                .permitAll())
            
            .logout(logout -> logout
                .logoutSuccessUrl("/signin?logout") // Redirect to login after logout
                .permitAll());

        return http.build();
    }
}