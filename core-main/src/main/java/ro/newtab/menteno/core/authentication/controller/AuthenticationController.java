package ro.newtab.menteno.core.authentication.controller;

import dev.samstevens.totp.exceptions.QrGenerationException;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.freemarker.FreeMarkerConfigurer;
import ro.newtab.menteno.core.authentication.config.CustomAuthenticationToken;
import ro.newtab.menteno.core.authentication.config.JwtTokenUtil;
import ro.newtab.menteno.core.authentication.dto.MFATokenDataDTO;
import ro.newtab.menteno.core.authentication.dto.request.ActivateMFARequest;
import ro.newtab.menteno.core.authentication.dto.request.JwtRequest;
import ro.newtab.menteno.core.authentication.dto.request.PasswordChangeRequest;
import ro.newtab.menteno.core.authentication.dto.request.PasswordResetRequest;
import ro.newtab.menteno.core.authentication.dto.response.JwtResponse;
import ro.newtab.menteno.core.authentication.dto.response.MfaTokenRequiredResponse;
import ro.newtab.menteno.core.authentication.exception.CustomAuthenticationException;
import ro.newtab.menteno.core.authentication.model.ConfirmationToken;
import ro.newtab.menteno.core.authentication.model.User;
import ro.newtab.menteno.core.authentication.model.UserDetailsImpl;
import ro.newtab.menteno.core.authentication.service.MFATokenService;
import ro.newtab.menteno.core.authentication.service.UserSecurityService;
import ro.newtab.menteno.core.authentication.service.UserService;
import ro.newtab.menteno.core.authentication.service.impl.JwtUserDetailsService;
import ro.newtab.menteno.core.common.config.AppProperties;
import ro.newtab.menteno.core.common.exception.BadRequestException;
import ro.newtab.menteno.core.common.exception.ErrorCodeEnum;
import ro.newtab.menteno.core.common.service.EmailService;
import ro.newtab.menteno.core.common.service.impl.TranslationService;
import ro.newtab.menteno.core.common.utilities.EmailUtil;
import ro.newtab.menteno.core.dto.response.UserTokenDetailsResponse;

import java.security.Principal;
import java.util.*;

@RestController
@CrossOrigin
@RequiredArgsConstructor
@Log4j2
public class AuthenticationController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil jwtTokenUtil;
    private final JwtUserDetailsService userDetailsService;
    private final UserSecurityService userSecurityService;
    private final MFATokenService mfaTokenService;
    private final UserService userService;
    private final EmailService emailService;
    private final TranslationService translationService;
    private final AppProperties appProperties;
    private final FreeMarkerConfigurer freeMarkerConfigurer;

    @RequestMapping(value = "/authenticate", method = RequestMethod.POST)
    public ResponseEntity<?> generateAuthenticationToken(@RequestBody JwtRequest authenticationRequest)
            throws Exception {
        try {
            final UserDetailsImpl userDetails = (UserDetailsImpl) userDetailsService
                    .loadUserByUsername(authenticationRequest.getUsername());

            if (!userDetails.isMfaEnabled()) {
                authenticate(authenticationRequest.getUsername(), authenticationRequest.getPassword(), authenticationRequest.getCode());
                final String token = jwtTokenUtil.generateToken(userDetails);
                return ResponseEntity.ok(new JwtResponse(token));
            } else {
                if (!StringUtils.isEmpty(authenticationRequest.getCode())) {
                    authenticate(authenticationRequest.getUsername(), authenticationRequest.getPassword(), authenticationRequest.getCode());

                    final String token = jwtTokenUtil.generateToken(userDetails);

                    return ResponseEntity.ok(new JwtResponse(token));
                } else {
                    return ResponseEntity.ok(new MfaTokenRequiredResponse(true));
                }
            }
        } catch (UsernameNotFoundException ex) {
            throw new CustomAuthenticationException("Authentication failed");
        }
    }

    @GetMapping(value = "/user-token")
    public ResponseEntity<UserTokenDetailsResponse> getDetailsFromToken(@RequestParam("token") String token) throws BadRequestException {
        String result = userSecurityService.validateUserToken(token);

        if (result != null) {
            throw new BadRequestException(result, ErrorCodeEnum.INVALID_CONFIRMATION_TOKEN.getValue());
        }

        UserTokenDetailsResponse response = new UserTokenDetailsResponse();
        Optional<User> user = userSecurityService.getUserByPasswordResetToken(token);
        user.ifPresent(value -> {
            response.setFirstName(value.getFirstName());
            response.setLastName(value.getLastName());
            response.setEmail(value.getEmail());
        });

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @RequestMapping(value = "/refresh-token", method = RequestMethod.GET)
    public ResponseEntity<?> refreshToken(HttpServletRequest request) {
        Claims claims = (Claims) request.getAttribute("claims");

        Map<String, Object> expectedMap = new HashMap<>(claims);
        String token = jwtTokenUtil.doGenerateRefreshToken(expectedMap, expectedMap.get("sub").toString());
        return ResponseEntity.ok(new JwtResponse(token));
    }

    @PostMapping(value = "/complete-registration")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    public void completeRegistration(HttpServletRequest request, @Valid @RequestBody PasswordResetRequest passwordResetRequest) throws BadRequestException {
        String result = userSecurityService.validateUserToken(passwordResetRequest.getToken());

        if (result != null) {
            throw new BadRequestException(result, ErrorCodeEnum.INVALID_CONFIRMATION_TOKEN.getValue());
        }

        Optional<User> user = userSecurityService.getUserByPasswordResetToken(passwordResetRequest.getToken());
        user.ifPresent(value -> {
            value.setEnabled(true);
            userSecurityService.changePassword(value, passwordResetRequest.getPassword(), passwordResetRequest.getPhone());
            userSecurityService.invalidateUserToken(passwordResetRequest.getToken());

            String url = request.getScheme() + "://" + appProperties.getWebAppURL();

            Map<String, Object> model = new HashMap<>();
            model.put("firstName", value.getFirstName());
            model.put("email", value.getEmail());
            model.put("application", url);

            emailService.sendEmail(value.getEmail(), translationService.translate("email.complete-registration.subject",
                    null, value.getLanguage()), EmailUtil.geContentFromTemplate(freeMarkerConfigurer, model, "complete-registration-email.ftl", value.getLanguage()), value.getLanguage());
        });
    }

    @GetMapping(value = "/enable-mfa")
    public ResponseEntity<MFATokenDataDTO> enableMfa(Principal principal) throws QrGenerationException, BadRequestException {
        User user = userService.find(principal.getName());
        if (user.isMfaEnabled())
            throw new BadRequestException("MFA already active", ErrorCodeEnum.MFA_ALREADY_ACTIVE.getValue());

        MFATokenDataDTO response = userSecurityService.mfaSetup(user, mfaTokenService.generateSecretKey());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping(value = "/activate-mfa")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    public void activateMfa(Principal principal, @Valid @RequestBody ActivateMFARequest activateMFARequest) throws BadRequestException {
        User existingUser = userService.find(principal.getName());
        if (existingUser != null && mfaTokenService.verifyTotp(activateMFARequest.getToken(), existingUser.getSecret())) {
            existingUser.setMfaEnabled(true);
            userService.update(existingUser);
        } else {
            throw new BadRequestException("Invalid request to activate MFA", ErrorCodeEnum.INVALID_TOKEN.getValue());
        }
    }

    @PostMapping(value = "/forgot-password")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    public void forgotUserPassword(HttpServletRequest request, @RequestParam("email") @Email String email) {
        User existingUser = userService.find(email);
        if (existingUser != null) {
            final String token = UUID.randomUUID().toString();
            ConfirmationToken confirmationToken = new ConfirmationToken(existingUser, token);
            userSecurityService.createPasswordResetToken(confirmationToken);

            String url = request.getScheme() + "://" + appProperties.getWebAppURL() + "/auth/recovery?token=" + confirmationToken.getConfirmationToken();

            Map<String, Object> model = new HashMap<>();
            model.put("firstName", existingUser.getFirstName());
            model.put("userName", existingUser.getEmail());
            model.put("resetLink", url);
            emailService.sendEmail(email, translationService.translate("email.forgot-password.subject",
                    null, existingUser.getLanguage()), EmailUtil.geContentFromTemplate(freeMarkerConfigurer, model, "forgot-password-email.ftl", existingUser.getLanguage()), existingUser.getLanguage());
        }
    }

    @PostMapping(value = "/reset-password")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    public void resetUserPassword(@Valid @RequestBody PasswordResetRequest passwordResetRequest) throws BadRequestException {
        String result = userSecurityService.validateUserToken(passwordResetRequest.getToken());

        if (result != null) {
            throw new BadRequestException(result, ErrorCodeEnum.INVALID_CONFIRMATION_TOKEN.getValue());
        }

        Optional<User> user = userSecurityService.getByPasswordResetToken(passwordResetRequest.getToken());
        user.ifPresent(value -> {
            userSecurityService.changePassword(value, passwordResetRequest.getPassword(), null);

            userSecurityService.invalidateUserToken(passwordResetRequest.getToken());

            emailService.sendEmail(value.getEmail(), translationService.translate("email.password-changed.subject",
                    null, value.getLanguage()), translationService.translate("email.password-changed.body", null, value.getLanguage()), value.getLanguage());
        });
    }

    @PostMapping(value = "/change-password")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    public void changeUserPassword(@RequestBody PasswordChangeRequest passwordChangeRequest, Principal principal) throws BadRequestException {
        User user = userService.find(principal.getName());

        if (!userSecurityService.checkIfValidOldPassword(user, passwordChangeRequest.getPassword())) {
            throw new BadRequestException("Password is wrong", ErrorCodeEnum.INVALID_OLD_PASSWORD.getValue());
        }

        userSecurityService.changePassword(user, passwordChangeRequest.getNewPassword(), null);

        emailService.sendEmail(user.getEmail(), translationService.translate("email.password-changed.subject",
                null, user.getLanguage()), translationService.translate("email.password-changed.body", null, user.getLanguage()), user.getLanguage());
    }

    private void authenticate(String username, String password, String code) throws Exception {
        Objects.requireNonNull(username);
        Objects.requireNonNull(password);
        CustomAuthenticationToken authRequest = new CustomAuthenticationToken(username, password, code);

        try {
            authenticationManager.authenticate(authRequest);
        } catch (DisabledException e) {
            throw new Exception("USER_DISABLED", e);
        } catch (BadCredentialsException e) {
            throw new Exception("INVALID_CREDENTIALS", e);
        }
    }
}
