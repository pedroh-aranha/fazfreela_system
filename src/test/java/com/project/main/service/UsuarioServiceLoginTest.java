package com.project.main.service;

import com.project.main.model.UserRequestBean;
import com.project.main.model.UsuarioBean;
import com.project.main.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceLoginTest {

    @Mock
    private UserRepository repository;

    @Mock
    private TokenService tservice;

    @InjectMocks
    private UsuarioService usuarioService;

    private UserRequestBean userValido;

    @BeforeEach
    void setUp() {
        // Usuário com dados válidos reutilizado nos testes
        userValido = new UserRequestBean("pedro@gmail.com", "senha123");
    }

    // -------------------------------------------------------
    // CENÁRIO 1: E-mail em branco
    // -------------------------------------------------------
    @Test
    @DisplayName("Login com e-mail em branco deve retornar 400")
    void deveRetornarErroQuandoEmailEmBranco() {
        UserRequestBean user = new UserRequestBean("", "senha123");

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> usuarioService.login(user));

        assertEquals(400, ex.getStatusCode().value());
        assertTrue(ex.getReason().contains("E-mail não preenchido"));
    }

    // -------------------------------------------------------
    // CENÁRIO 2: E-mail nulo
    // -------------------------------------------------------
    @Test
    @DisplayName("Login com e-mail nulo deve retornar 400")
    void deveRetornarErroQuandoEmailNulo() {
        UserRequestBean user = new UserRequestBean(null, "senha123");

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> usuarioService.login(user));

        assertEquals(400, ex.getStatusCode().value());
        assertTrue(ex.getReason().contains("E-mail não preenchido"));
    }

    // -------------------------------------------------------
    // CENÁRIO 3: Senha em branco
    // -------------------------------------------------------
    @Test
    @DisplayName("Login com senha em branco deve retornar 400")
    void deveRetornarErroQuandoSenhaEmBranco() {
        UserRequestBean user = new UserRequestBean("pedro@gmail.com", "");

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> usuarioService.login(user));

        assertEquals(400, ex.getStatusCode().value());
        assertTrue(ex.getReason().contains("Senha não preenchida"));
    }

    // -------------------------------------------------------
    // CENÁRIO 4: Senha nula
    // -------------------------------------------------------
    @Test
    @DisplayName("Login com senha nula deve retornar 400")
    void deveRetornarErroQuandoSenhaNula() {
        UserRequestBean user = new UserRequestBean("pedro@gmail.com", null);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> usuarioService.login(user));

        assertEquals(400, ex.getStatusCode().value());
        assertTrue(ex.getReason().contains("Senha não preenchida"));
    }

    // -------------------------------------------------------
    // CENÁRIO 5: E-mail ou senha incorretos (usuário não encontrado)
    // -------------------------------------------------------
    @Test
    @DisplayName("Login com credenciais erradas deve retornar 401")
    void deveRetornarErroQuandoCredenciaisInvalidas() {
        when(repository.login("pedro@gmail.com", "senha123")).thenReturn(null);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> usuarioService.login(userValido));

        assertEquals(401, ex.getStatusCode().value());
        assertTrue(ex.getReason().contains("E-mail ou senha inválidos"));
    }

    // -------------------------------------------------------
    // CENÁRIO 6: Login bem-sucedido, retorna token
    // -------------------------------------------------------
    @Test
    @DisplayName("Login com dados corretos deve retornar um token JWT")
    void deveRetornarTokenQuandoLoginValido() {
        UsuarioBean usuarioMock = new UsuarioBean(1L, "Pedro", "pedro@gmail.com", "senha123", "SP", "São Paulo", 5.0);
        when(repository.login("pedro@gmail.com", "senha123")).thenReturn(usuarioMock);
        when(tservice.gerarToken(usuarioMock)).thenReturn("token.jwt.fake");

        String token = usuarioService.login(userValido);

        assertNotNull(token);
        assertEquals("token.jwt.fake", token);
    }
}
