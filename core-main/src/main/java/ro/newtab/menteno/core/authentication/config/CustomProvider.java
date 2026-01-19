package ro.newtab.menteno.core.authentication.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import ro.newtab.menteno.core.authentication.model.User;
import ro.newtab.menteno.core.authentication.repository.UserRepository;
import ro.newtab.menteno.core.authentication.service.MFATokenService;

@RequiredArgsConstructor
@Log4j2
public class CustomProvider extends DaoAuthenticationProvider {
    private final UserRepository userRepository;
    private final MFATokenService mfaTokenService;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        User userDetails = userRepository.findByEmailIgnoreCase(authentication.getName());
        if (userDetails == null) {
            throw new UsernameNotFoundException("Invalid username or password");
        }

        if (userDetails.isMfaEnabled()) {
            final String verificationCode = ((CustomAuthenticationToken) authentication).getCode();
            if (!mfaTokenService.verifyTotp(verificationCode, userDetails.getSecret())) {
                throw new BadCredentialsException("Invalid verification code");
            }
        }

        final Authentication result = super.authenticate(authentication);
        return new UsernamePasswordAuthenticationToken(userDetails, result.getCredentials(), result.getAuthorities());
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return authentication == CustomAuthenticationToken.class;
    }
}
