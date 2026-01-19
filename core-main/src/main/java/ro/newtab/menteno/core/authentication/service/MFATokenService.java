package ro.newtab.menteno.core.authentication.service;

import dev.samstevens.totp.exceptions.QrGenerationException;

public interface MFATokenService {
    String generateSecretKey();

    String getQRCode(final String secret) throws QrGenerationException;

    boolean verifyTotp(final String code, final String secret);
}
