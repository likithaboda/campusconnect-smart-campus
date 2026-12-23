package com.campusconnect;
import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean PasswordEncoder encoder() { return new BCryptPasswordEncoder(); }
    @Bean UserDetailsService users(CampusUserRepository repository) {
        return name -> repository.findById(name).map(u -> User.withUsername(u.username)
            .password(u.passwordHash).roles(u.role).build())
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }
    @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(a -> a
             .requestMatchers("/login","/register","/style.css","/error").permitAll()
             .requestMatchers("/admin/**").hasRole("ADMIN")
             .anyRequest().authenticated())
             .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
             .logout(l -> l.logoutSuccessUrl("/login?logout"))
             .build();
    }
    @Bean CommandLineRunner admin(CampusUserRepository repo, PasswordEncoder encoder,
               @Value("${campus.admin.password}") String password) {
        return args -> {
            if (!password.isBlank() && !repo.existsById("admin")) {
                if (password.length()<10) throw new IllegalArgumentException("Admin password must contain at least 10 characters");
                repo.save(new CampusUser("admin",encoder.encode(password),"ADMIN"));
            }
        };
    }
}
