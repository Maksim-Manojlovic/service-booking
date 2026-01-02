package com.maksim.servicebookingapi.security;

import com.maksim.servicebookingapi.persistence.repository.ProviderRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class ProviderUserDetailsService implements UserDetailsService {

    private final ProviderRepository providerRepository;

    public ProviderUserDetailsService(ProviderRepository providerRepository) {
        this.providerRepository = providerRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        var provider = providerRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Provider not found"));

        return new ProviderPrincipal(provider.getId(), provider.getEmail());
    }
}
