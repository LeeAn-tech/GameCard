package ceb.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import ceb.model.User;
import ceb.repository.UserRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private UserRepository userRepository;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Supports BCrypt hashes while transparently upgrading any legacy plain-text
     * passwords in GameCardStore on successful login.
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider(PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService) {
            @Override
            protected void additionalAuthenticationChecks(
                    UserDetails userDetails,
                    UsernamePasswordAuthenticationToken authentication) throws AuthenticationException {
                String rawPassword = authentication.getCredentials() == null
                        ? ""
                        : authentication.getCredentials().toString();
                String stored = userDetails.getPassword();
                if (stored != null && stored.startsWith("$2")) {
                    super.additionalAuthenticationChecks(userDetails, authentication);
                } else if (stored != null && stored.equals(rawPassword)) {
                    if (userDetails instanceof CustomUserDetails cud && cud.getUser().getId() != null) {
                        userRepository.updatePassword(cud.getUser().getId(), passwordEncoder.encode(rawPassword));
                    }
                } else {
                    throw new org.springframework.security.authentication.BadCredentialsException("Sai mật khẩu");
                }
            }
        };
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public AuthenticationSuccessHandler loginSuccessHandler() {
        return (request, response, authentication) -> {
            Object principal = authentication.getPrincipal();
            if (principal instanceof CustomUserDetails cud) {
                User fresh = userRepository.findById(cud.getUser().getId());
                request.getSession().setAttribute("USER", fresh != null ? fresh : cud.getUser());
                if ("ADMIN".equalsIgnoreCase((fresh != null ? fresh : cud.getUser()).getRole())) {
                    response.sendRedirect(request.getContextPath() + "/admin/dashboard");
                    return;
                }
            }
            response.sendRedirect(request.getContextPath() + "/");
        };
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, DaoAuthenticationProvider authProvider) throws Exception {
        http
            .authenticationProvider(authProvider)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/", "/home", "/home/**", "/product/**",
                    "/auth/**", "/css/**", "/js/**", "/images/**", "/error"
                ).permitAll()
                .requestMatchers("/admin/**", "/products/**").hasRole("ADMIN")
                .requestMatchers("/cart/**", "/orders/**", "/payment/**", "/user/**").authenticated()
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/auth/login")
                .loginProcessingUrl("/auth/login")
                .successHandler(loginSuccessHandler())
                .failureUrl("/auth/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/auth/logout")
                .logoutSuccessUrl("/auth/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            );

        return http.build();
    }
}
