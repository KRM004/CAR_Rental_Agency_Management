package ma.uir.awd.bonus;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
@Configuration
public class SecurityConfig {
 @Bean PasswordEncoder encoder(){return new BCryptPasswordEncoder();}
 @Bean UserDetailsService users(UtilisateurRepository repo){return email->repo.findByEmail(email.toLowerCase(java.util.Locale.ROOT)).map(u->User.withUsername(u.getEmail()).password(u.getPasswordHash()).roles(u.getRole().name()).disabled(!u.isActif()).build()).orElseThrow(()->new UsernameNotFoundException("Compte introuvable"));}
 @Bean SecurityFilterChain security(HttpSecurity http)throws Exception{
    http.authorizeRequests().antMatchers("/api/catalogue","/api/catalogue/**","/csrf").permitAll().antMatchers("/api/fleet","/api/fleet/**").hasRole("AGENT").anyRequest().denyAll().and().httpBasic().and().csrf().csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse());
    return http.build();
 }
}
