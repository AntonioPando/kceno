package com.kceno.auth;

import com.kceno.inventario.UbicacionService;
import com.kceno.usuario.Usuario;
import com.kceno.usuario.UsuarioRepository;
import com.kceno.usuario.UsuarioResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    /** Hash con el que se compara cuando el email no existe, para que el tiempo de respuesta no lo delate. */
    private final String hashFicticio;

    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final UbicacionService ubicaciones;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder passwordEncoder, TokenService tokenService,
                       UbicacionService ubicaciones) {
        this.usuarios = usuarios;
        this.ubicaciones = ubicaciones;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.hashFicticio = passwordEncoder.encode("kceno-hash-ficticio");
    }

    @Transactional
    public AuthResponse registrar(RegistroRequest request) {
        String email = normalizarEmail(request.email());
        if (usuarios.existsByEmail(email)) {
            throw new EmailYaRegistradoException(email);
        }
        Usuario usuario = new Usuario();
        usuario.setEmail(email);
        usuario.setNombre(request.nombre().trim());
        usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        try {
            usuario = usuarios.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException e) {
            // Dos registros simultáneos con el mismo email: la clave única de la tabla decide.
            throw new EmailYaRegistradoException(email);
        }
        ubicaciones.crearPorDefecto(usuario);
        return respuesta(usuario);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Usuario usuario = usuarios.findByEmail(normalizarEmail(request.email())).orElse(null);
        String hash = usuario != null ? usuario.getPasswordHash() : hashFicticio;
        boolean coincide = passwordEncoder.matches(request.password(), hash);
        if (usuario == null || !coincide || !usuario.isActivo()) {
            throw new CredencialesInvalidasException();
        }
        return respuesta(usuario);
    }

    private AuthResponse respuesta(Usuario usuario) {
        TokenService.TokenEmitido token = tokenService.emitir(usuario);
        return new AuthResponse(token.valor(), "Bearer", token.expiraEn(), UsuarioResponse.de(usuario));
    }

    private static String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
