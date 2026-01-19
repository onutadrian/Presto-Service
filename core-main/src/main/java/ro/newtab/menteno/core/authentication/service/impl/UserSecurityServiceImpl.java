package ro.newtab.menteno.core.authentication.service.impl;

import dev.samstevens.totp.exceptions.QrGenerationException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ro.newtab.menteno.core.authentication.dto.MFATokenDataDTO;
import ro.newtab.menteno.core.authentication.model.ConfirmationToken;
import ro.newtab.menteno.core.authentication.model.User;
import ro.newtab.menteno.core.authentication.repository.ConfirmationTokenRepository;
import ro.newtab.menteno.core.authentication.repository.UserRepository;
import ro.newtab.menteno.core.authentication.service.MFATokenService;
import ro.newtab.menteno.core.authentication.service.UserSecurityService;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class UserSecurityServiceImpl implements UserSecurityService {

    private final ConfirmationTokenRepository confirmationTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final MFATokenService mfaTokenService;

    @Override
    public String validateUserToken(String token) {
        final ConfirmationToken passToken = confirmationTokenRepository.findByConfirmationToken(token);

        return !isTokenFound(passToken) ? "Invalid token"
                : isTokenExpired(passToken) ? "Token expired"
                : null;
    }

    @Override
    public void invalidateUserToken(String token) {
        ConfirmationToken passToken = confirmationTokenRepository.findByConfirmationToken(token);
        confirmationTokenRepository.delete(passToken);
    }

    @Override
    public void changePassword(User user, String password, String phone) {
        user.setPassword(passwordEncoder.encode(password));
        if (phone != null && !phone.isBlank()) {
            user.setPhone(phone);
        }
        userRepository.save(user);
    }

    @Override
    public boolean checkIfValidOldPassword(User user, String oldPassword) {
        return passwordEncoder.matches(oldPassword, user.getPassword());
    }

    @Override
    public Optional<User> getUserByPasswordResetToken(final String token) {
        return Optional.ofNullable(confirmationTokenRepository.findByConfirmationToken(token).getUser());
    }

    @Override
    public MFATokenDataDTO mfaSetup(User user, String secret) throws QrGenerationException {
        if (user.getSecret() == null) {
            user.setSecret(secret);
            userRepository.save(user);
        }
        return new MFATokenDataDTO(mfaTokenService.getQRCode(user.getSecret()), user.getSecret());
    }

    @Override
    public void createPasswordResetToken(ConfirmationToken confirmationToken) {
        confirmationTokenRepository.save(confirmationToken);
    }

    @Override
    public Optional<User> getByPasswordResetToken(final String token) {
        return Optional.ofNullable(confirmationTokenRepository.findByConfirmationToken(token).getUser());
    }

    private boolean isTokenFound(ConfirmationToken passToken) {
        return passToken != null;
    }

    private boolean isTokenExpired(ConfirmationToken passToken) {
        final LocalDateTime expirationDate = passToken.getCreatedDate().plusHours(24);
        return expirationDate.isBefore(LocalDateTime.now());
    }
}
