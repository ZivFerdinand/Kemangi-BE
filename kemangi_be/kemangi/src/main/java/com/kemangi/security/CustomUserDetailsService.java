package com.kemangi.security;

import com.kemangi.model.User;
import com.kemangi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String userId) throws UsernameNotFoundException {
        User user = userRepository.findByUserNameAndDeletionFlagFalse(userId).orElse(null);
        if (user == null) {
            throw new UsernameNotFoundException("User Not Found: " + userId);
        }
        String dbUsername = user.getUserName();
        String dbPassword = user.getPassword();
        Long roleId = user.getRoleId();

        List<GrantedAuthority> authorities = new ArrayList<>();
        if (roleId != null) {
            String formattedRole = "ROLE_" + roleId;
            authorities.add(new SimpleGrantedAuthority(formattedRole));
        }

        return org.springframework.security.core.userdetails.User.builder()
                .username(dbUsername)
                .password(dbPassword)
                .authorities(authorities)
                .build();
    }
}