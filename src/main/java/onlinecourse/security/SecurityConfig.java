package onlinecourse.security;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.*;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.http.HttpMethod;
@Configuration
public class SecurityConfig {
	@Autowired
	private CustomUserDetailsService userDetailsService;
	@Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
        
    }
	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

	    http
	         .authenticationProvider(authProvider()) 
	        .userDetailsService(userDetailsService)
	        .csrf(csrf -> csrf.disable())
	        .authorizeHttpRequests(auth -> auth

	            // for user table
//	        		 .requestMatchers(HttpMethod.GET, "/users").hasAnyRole("ADMIN")
	        		 .requestMatchers(HttpMethod.GET, "/users").hasAnyRole("ADMIN", "STUDENT")
	        		 .requestMatchers(HttpMethod.POST, "/users").permitAll()
	        		// .requestMatchers(HttpMethod.DELETE, "/users/**").authenticated()
	        		 .requestMatchers(HttpMethod.DELETE, "/users/**").hasAnyRole("ADMIN", "STUDENT")
	            // for course table

	        		    //  CREATE course : ADMIN only
	        		    .requestMatchers(HttpMethod.POST, "/courses/**").hasRole("ADMIN")

	        		    //  DELETE course : ADMIN only
	        		    .requestMatchers(HttpMethod.DELETE, "/courses/**").hasRole("ADMIN")

	        		    //  GET courses : BOTH ADMIN + STUDENT
	        		    .requestMatchers(HttpMethod.GET, "/courses/**").hasAnyRole("ADMIN", "STUDENT")
	        		    //  UPDATE course → ADMIN only
	        		    .requestMatchers(HttpMethod.PUT, "/courses/**").hasRole("ADMIN")

	        		//for enrollment table    
	        		    //  STUDENT ONLY → enroll & unenroll
	        		    .requestMatchers(HttpMethod.POST, "/enrollments/**").hasRole("STUDENT")
	        		    .requestMatchers(HttpMethod.DELETE, "/enrollments/**").hasRole("STUDENT")

	        		    //  BOTH → view
	        		    .requestMatchers(HttpMethod.GET, "/enrollments/**").hasAnyRole("STUDENT", "ADMIN")


	            

	            // Everything else must be logged in
	            .anyRequest().authenticated()
	        )
	        
	        .formLogin(form -> form
	        	    .loginPage("/login")
	        	    .defaultSuccessUrl("/dashboard", true)
	        	    .permitAll()
	        	)
	        	.logout(logout -> logout
	        	    .logoutSuccessUrl("/login?logout")
	        	    .permitAll()
	        	);

	    return http.build();
	}
	@Bean
	public org.springframework.security.authentication.dao.DaoAuthenticationProvider authProvider() {
	    
	    org.springframework.security.authentication.dao.DaoAuthenticationProvider provider =
	            new org.springframework.security.authentication.dao.DaoAuthenticationProvider();

	    provider.setUserDetailsService(userDetailsService);
	    provider.setPasswordEncoder(passwordEncoder());   

	    return provider;
	}
}
