package com.kceno.auth;

import com.jayway.jsonpath.JsonPath;
import com.kceno.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AuthControllerTest {

    @Autowired
    MockMvc mvc;

    private static String emailNuevo() {
        return "user-" + UUID.randomUUID() + "@kceno.test";
    }

    private String registrar(String email, String password) throws Exception {
        String body = """
                {"email": "%s", "password": "%s", "nombre": "Antonio"}
                """.formatted(email, password);
        String respuesta = mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.usuario.email").value(email.toLowerCase()))
                .andExpect(jsonPath("$.usuario.nombre").value("Antonio"))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(respuesta, "$.token");
    }

    private String login(String email, String password) {
        return """
                {"email": "%s", "password": "%s"}
                """.formatted(email, password);
    }

    @Test
    void registroDevuelveTokenQueDaAccesoAlPerfil() throws Exception {
        String email = emailNuevo();
        String token = registrar(email, "contraseña-segura");

        mvc.perform(get("/api/usuarios/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.id", notNullValue()));
    }

    @Test
    void registroConEmailRepetidoDevuelve409() throws Exception {
        String email = emailNuevo();
        registrar(email, "contraseña-segura");

        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "%s", "password": "otra-contraseña", "nombre": "Otro"}
                        """.formatted(email.toUpperCase())))
                .andExpect(status().isConflict());
    }

    @Test
    void registroConDatosNoValidosDevuelve400() throws Exception {
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "no-es-un-email", "password": "corta", "nombre": ""}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.email", notNullValue()))
                .andExpect(jsonPath("$.errores.password", notNullValue()))
                .andExpect(jsonPath("$.errores.nombre", notNullValue()));
    }

    @Test
    void loginCorrectoDevuelveToken() throws Exception {
        String email = emailNuevo();
        registrar(email, "contraseña-segura");

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(login("  " + email.toUpperCase() + " ", "contraseña-segura")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.usuario.email").value(email));
    }

    @Test
    void loginConContraseñaIncorrectaDevuelve401() throws Exception {
        String email = emailNuevo();
        registrar(email, "contraseña-segura");

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(login(email, "no-es-esta")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginConEmailDesconocidoDevuelve401() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(login(emailNuevo(), "lo-que-sea")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void sinTokenNoSeAccedeALaApi() throws Exception {
        mvc.perform(get("/api/usuarios/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/usuarios/me").header("Authorization", "Bearer token-falso"))
                .andExpect(status().isUnauthorized());
    }
}
