package com.project.main.service;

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
class UsuarioServiceCadastroTest {

    @Mock
    private UserRepository repository;

    @Mock
    private TokenService tservice;

    @InjectMocks
    private UsuarioService usuarioService;

    private UsuarioBean userValido;

    @BeforeEach
    void setUp() {
        // Usuário com todos os dados válidos reutilizado nos testes
        userValido = new UsuarioBean();
        userValido.setNome("Pedro");
        userValido.setEmail("pedro@gmail.com");
        userValido.setSenha("senha123");
    }

    // -------------------------------------------------------
    // CENÁRIO 1: Nome em branco
    // -------------------------------------------------------
    @Test
    @DisplayName("Cadastro com nome em branco deve retornar 400")
    void deveRetornarErroQuandoNomeEmBranco() {
        userValido.setNome("");

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> usuarioService.register(userValido));

        assertEquals(400, ex.getStatusCode().value());
        assertTrue(ex.getReason().contains("Nome não preenchido"));
    }

    // -------------------------------------------------------
    // CENÁRIO 2: Nome nulo
    // -------------------------------------------------------
    @Test
    @DisplayName("Cadastro com nome nulo deve retornar 400")
    void deveRetornarErroQuandoNomeNulo() {
        userValido.setNome(null);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> usuarioService.register(userValido));

        assertEquals(400, ex.getStatusCode().value());
        assertTrue(ex.getReason().contains("Nome não preenchido"));
    }

    // -------------------------------------------------------
    // CENÁRIO 3: Nome com números
    // -------------------------------------------------------
    @Test
    @DisplayName("Cadastro com número no nome deve retornar 400")
    void deveRetornarErroQuandoNomeContemNumero() {
        userValido.setNome("Pedro123");

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> usuarioService.register(userValido));

        assertEquals(400, ex.getStatusCode().value());
        assertTrue(ex.getReason().contains("Nome não pode conter números"));
    }

    // -------------------------------------------------------
    // CENÁRIO 4: E-mail em branco
    // -------------------------------------------------------
    @Test
    @DisplayName("Cadastro com e-mail em branco deve retornar 400")
    void deveRetornarErroQuandoEmailEmBranco() {
        userValido.setEmail("");

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> usuarioService.register(userValido));

        assertEquals(400, ex.getStatusCode().value());
        assertTrue(ex.getReason().contains("E-mail não preenchido"));
    }

    // -------------------------------------------------------
    // CENÁRIO 5: E-mail nulo
    // -------------------------------------------------------
    @Test
    @DisplayName("Cadastro com e-mail nulo deve retornar 400")
    void deveRetornarErroQuandoEmailNulo() {
        userValido.setEmail(null);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> usuarioService.register(userValido));

        assertEquals(400, ex.getStatusCode().value());
        assertTrue(ex.getReason().contains("E-mail não preenchido"));
    }

    // -------------------------------------------------------
    // CENÁRIO 6: E-mail sem @
    // -------------------------------------------------------
    @Test
    @DisplayName("Cadastro com e-mail sem @ deve retornar 400")
    void deveRetornarErroQuandoEmailSemArroba() {
        userValido.setEmail("pedrogmail.com");

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> usuarioService.register(userValido));

        assertEquals(400, ex.getStatusCode().value());
        assertTrue(ex.getReason().contains("E-mail inválido"));
    }

    // -------------------------------------------------------
    // CENÁRIO 7: E-mail sem domínio após o @
    // -------------------------------------------------------
    @Test
    @DisplayName("Cadastro com e-mail sem domínio deve retornar 400")
    void deveRetornarErroQuandoEmailSemDominio() {
        userValido.setEmail("pedro@.com");

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> usuarioService.register(userValido));

        assertEquals(400, ex.getStatusCode().value());
        assertTrue(ex.getReason().contains("E-mail inválido"));
    }

    // -------------------------------------------------------
    // CENÁRIO 8: E-mail sem extensão (.com, .br...)
    // -------------------------------------------------------
    @Test
    @DisplayName("Cadastro com e-mail sem extensão deve retornar 400")
    void deveRetornarErroQuandoEmailSemExtensao() {
        userValido.setEmail("pedro@gmail");

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> usuarioService.register(userValido));

        assertEquals(400, ex.getStatusCode().value());
        assertTrue(ex.getReason().contains("E-mail inválido"));
    }

    // -------------------------------------------------------
    // CENÁRIO 9: Senha em branco
    // -------------------------------------------------------
    @Test
    @DisplayName("Cadastro com senha em branco deve retornar 400")
    void deveRetornarErroQuandoSenhaEmBranco() {
        userValido.setSenha("");

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> usuarioService.register(userValido));

        assertEquals(400, ex.getStatusCode().value());
        assertTrue(ex.getReason().contains("Senha não preenchida"));
    }

    // -------------------------------------------------------
    // CENÁRIO 9.1: Senha muito curta
    // -------------------------------------------------------
    @Test
    @DisplayName("Cadastro com senha com menos de 6 caracteres deve retornar 400")
    void deveRetornarErroQuandoSenhaForMuitoCurta() {
        userValido.setSenha("12345"); // 5 caracteres

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> usuarioService.register(userValido));

        assertEquals(400, ex.getStatusCode().value());
        assertTrue(ex.getReason().contains("A senha deve ter no mínimo 6 caracteres"));
    }

    // -------------------------------------------------------
    // CENÁRIO 10: E-mail já cadastrado
    // -------------------------------------------------------
    @Test
    @DisplayName("Cadastro com e-mail já existente deve retornar 400")
    void deveRetornarErroQuandoEmailJaCadastrado() {
        when(repository.emailJaExiste("pedro@gmail.com")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> usuarioService.register(userValido));

        assertEquals(400, ex.getStatusCode().value());
        assertTrue(ex.getReason().contains("E-mail já cadastrado"));
    }

    // -------------------------------------------------------
    // CENÁRIO 11: Cadastro bem-sucedido
    // -------------------------------------------------------
    @Test
    @DisplayName("Cadastro com dados válidos deve registrar o usuário com sucesso")
    void deveRegistrarUsuarioComSucesso() {
        when(repository.emailJaExiste("pedro@gmail.com")).thenReturn(false);

        assertDoesNotThrow(() -> usuarioService.register(userValido));

        verify(repository, times(1)).register(userValido);
    }
}
