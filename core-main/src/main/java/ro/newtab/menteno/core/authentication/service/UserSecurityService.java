package ro.newtab.menteno.core.authentication.service;

import dev.samstevens.totp.exceptions.QrGenerationException;
import ro.newtab.menteno.core.authentication.dto.MFATokenDataDTO;
import ro.newtab.menteno.core.authentication.model.ConfirmationToken;
import ro.newtab.menteno.core.authentication.model.User;

import java.util.Optional;

public interface UserSecurityService {
    String validateUserToken(String token);

    void invalidateUserToken(String token);

    Optional<User> getUserByPasswordResetToken(String token);

    void changePassword(User user, String password, String phone);

    boolean checkIfValidOldPassword(User user, String oldPassword);

    MFATokenDataDTO mfaSetup(User user, String secret) throws QrGenerationException;

    void createPasswordResetToken(ConfirmationToken confirmationToken);

    Optional<User> getByPasswordResetToken(String token);
}
