package com.unipds.roger.silva.events.api.controller;

import com.unipds.roger.silva.events.api.dto.UserRequestDTO;
import com.unipds.roger.silva.events.api.model.User;
import com.unipds.roger.silva.events.api.service.IUserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private IUserService userService;

    @InjectMocks
    private UserController controller;

    @Test
    void addUserReturnsCreatedMappedUser() {
        var request = request("Ada", "ada.lovelace@example.com");
        when(userService.addUser(request)).thenReturn(user(1L, "Ada", "ada.lovelace@example.com"));

        var response = controller.addUser(request);

        assertUserResponse(HttpStatus.CREATED, response.getStatusCode(), response.getBody(), 1L, "Ada", "ada.lovelace@example.com");
        verify(userService).addUser(request);
    }

    @Test
    void updateUserReturnsOkMappedUser() {
        var request = request("Grace", "grace.hopper@example.com");
        when(userService.updateUser(request, 2L)).thenReturn(user(2L, "Grace", "grace.hopper@example.com"));

        var response = controller.updateUser(request, 2L);

        assertUserResponse(HttpStatus.OK, response.getStatusCode(), response.getBody(), 2L, "Grace", "grace.hopper@example.com");
        verify(userService).updateUser(request, 2L);
    }

    @Test
    void deleteUserDelegatesAndDeclaresNoContent() throws NoSuchMethodException {
        controller.deleteUser(3L);

        var status = UserController.class.getMethod("deleteUser", Long.class).getAnnotation(ResponseStatus.class);
        assertNotNull(status);
        assertEquals(HttpStatus.NO_CONTENT, status.value());
        verify(userService).deleteUser(3L);
    }

    @Test
    void getUserByIdReturnsMappedUser() {
        when(userService.getUserById(4L)).thenReturn(user(4L, "Linus", "linus.torvalds@example.com"));

        var response = controller.getUserById(4L);

        assertUserResponse(HttpStatus.OK, response.getStatusCode(), response.getBody(), 4L, "Linus", "linus.torvalds@example.com");
        verify(userService).getUserById(4L);
    }

    @Test
    void getAllUserReturnsMappedUsers() {
        when(userService.getAllUser()).thenReturn(List.of(
                user(5L, "Margaret", "margaret.hamilton@example.com"), user(6L, "Dennis", "dennis.ritchie@example.com")));

        var response = controller.getAllUser();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals(5L, response.getBody().getFirst().userId());
        assertEquals("margaret.hamilton@example.com", response.getBody().getFirst().email());
        assertEquals("Dennis", response.getBody().get(1).name());
        verify(userService).getAllUser();
    }

    @Test
    void getUserByNameDelegatesToNameLookup() {
        when(userService.getUserByName("Barbara")).thenReturn(user(7L, "Barbara", "barbara.liskov@example.com"));

        var response = controller.getUserByName("Barbara");

        assertUserResponse(HttpStatus.OK, response.getStatusCode(), response.getBody(), 7L, "Barbara", "barbara.liskov@example.com");
        verify(userService).getUserByName("Barbara");
    }

    @Test
    void getUserEmailDelegatesToEmailLookup() {
        when(userService.getUserByEmail("donald.knuth@example.com")).thenReturn(user(8L, "Donald", "donald.knuth@example.com"));

        var response = controller.getUserEmail("donald.knuth@example.com");

        assertUserResponse(HttpStatus.OK, response.getStatusCode(), response.getBody(), 8L, "Donald", "donald.knuth@example.com");
        verify(userService).getUserByEmail("donald.knuth@example.com");
    }

    private void assertUserResponse(HttpStatus expectedStatus, HttpStatusCode actualStatus,
                                    com.unipds.roger.silva.events.api.dto.UserResponseDTO response,
                                    Long id, String name, String email) {
        assertEquals(expectedStatus, actualStatus);
        assertNotNull(response);
        assertEquals(id, response.userId());
        assertEquals(name, response.name());
        assertEquals(email, response.email());
        assertEquals("secret", response.userPassword());
    }

    private UserRequestDTO request(String name, String email) {
        return new UserRequestDTO(name, email, "secret");
    }

    private User user(Long id, String name, String email) {
        return new User(id, name, email, "secret");
    }
}
