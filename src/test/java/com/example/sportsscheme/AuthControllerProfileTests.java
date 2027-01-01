package com.example.sportsscheme;

import com.example.sportsscheme.controller.AuthController;
import com.example.sportsscheme.entity.User;
import com.example.sportsscheme.repository.DocumentDetailsRepository;
import com.example.sportsscheme.repository.UserRepository;
import com.example.sportsscheme.service.AuthService;
import com.example.sportsscheme.util.CryptoUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpSession;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthControllerProfileTests {

    private UserRepository userRepository;
    private AuthController controller;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        controller = new AuthController(
                mock(AuthService.class),
                userRepository,
                mock(DocumentDetailsRepository.class));
    }

    @Test
    void profileRequiresAnAuthenticatedSession() {
        ResponseEntity<?> response = controller.profile(new MockHttpSession());

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    void profileReturnsDecryptedAadhaarWithoutSecretColumns() {
        User user = new User();
        user.setId(7);
        user.setUsername("athlete");
        user.setAadharEnc("encrypted-aadhaar");
        when(userRepository.findById(7)).thenReturn(Optional.of(user));

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userId", 7);
        try (var crypto = mockStatic(CryptoUtil.class)) {
            crypto.when(() -> CryptoUtil.dec("encrypted-aadhaar")).thenReturn("123456789012");
            ResponseEntity<?> response = controller.profile(session);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertTrue(response.getBody() instanceof AuthController.ProfileResponse);
            AuthController.ProfileResponse profile = (AuthController.ProfileResponse) response.getBody();
            assertEquals("123456789012", profile.aadhar());
            assertFalse(java.util.Arrays.stream(AuthController.ProfileResponse.class.getRecordComponents())
                    .anyMatch(component -> component.getName().equals("password")
                            || component.getName().equals("sessionKey")
                            || component.getName().equals("aadharEnc")));
        }
    }

    @Test
    void profileUpdateChangesPersonalDetailsButNotAccountControls() {
        User user = new User();
        user.setId(7);
        user.setRoleId(2L);
        user.setIsStaff(false);
        user.setEmailVerified(true);
        user.setAadharEnc("encrypted-aadhaar");
        when(userRepository.findById(7)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmailAndIdNot("new@example.com", 7)).thenReturn(false);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userId", 7);
        AuthController.ProfileUpdateRequest request = new AuthController.ProfileUpdateRequest(
                "Asha", null, "Patil", "Asha Patil", "new@example.com",
                "9876543210", "Asha Patil");

        ResponseEntity<?> response = controller.updateProfile(request, session);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Asha", user.getFirstName());
        assertEquals("new@example.com", user.getEmail());
        assertEquals(false, user.getEmailVerified());
        assertEquals(2L, user.getRoleId());
        assertEquals(false, user.getIsStaff());
        assertEquals("Asha Patil", session.getAttribute("fullName"));
        verify(userRepository).save(user);
    }
}
