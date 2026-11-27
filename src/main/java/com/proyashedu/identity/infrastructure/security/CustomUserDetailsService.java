package com.proyashedu.identity.infrastructure.security;

import com.proyashedu.identity.domain.repository.RolePermissionRepository;
import com.proyashedu.identity.domain.repository.UserRepository;
import com.proyashedu.identity.domain.repository.UserRoleRepository;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import com.proyashedu.identity.domain.model.RolePermission;
import com.proyashedu.identity.domain.model.User;
import com.proyashedu.identity.domain.model.UserRole;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final RolePermissionRepository rolePermissionRepository;


    public CustomUserDetailsService(
            UserRepository userRepository,
            UserRoleRepository userRoleRepository,
            RolePermissionRepository rolePermissionRepository
    ) {
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
        this.rolePermissionRepository = rolePermissionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found")
                );

        Set<SimpleGrantedAuthority> authorities = new LinkedHashSet<>();
        for (UserRole userRole : userRoleRepository.findByUserId(user.getId())) {
            for (RolePermission rolePermission :
                    rolePermissionRepository.findByRoleId(userRole.getRole().getId())) {
                authorities.add(new SimpleGrantedAuthority(rolePermission.getPermission().getCode()));
            }
        }

        return new CustomUserDetails(user, authorities);
    }
}
