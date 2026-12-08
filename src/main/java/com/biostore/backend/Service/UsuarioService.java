package com.biostore.backend.Service;
import com.biostore.backend.Repository.CarritoRepository;
import com.biostore.backend.Repository.RolRepository;
import com.biostore.backend.Repository.UsuarioRepository;
import com.biostore.backend.Security.JwtService;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.biostore.backend.DTO.LoginResponse;
import com.biostore.backend.DTO.UsuarioDTO;
import com.biostore.backend.Model.Carrito;
import com.biostore.backend.Model.Usuario;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final CarritoRepository carritoRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UsuarioDTO toDTO(Usuario usuario){
        
        UsuarioDTO dto = new UsuarioDTO();

        dto.setId(usuario.getId());
        dto.setPassword(null);
        dto.setNombre(usuario.getNombre());
        dto.setEmail(usuario.getEmail());
        dto.setNumeroTelefonico(usuario.getNumeroTelefonico());
        dto.setNombreRol(usuario.getRol().getNombreRol());
        dto.setRolId(usuario.getRol().getId());

        return dto;
    }

    public Usuario toEntity(UsuarioDTO dto){
        Usuario entidad = new Usuario();

        entidad.setPassword(dto.getPassword());
        entidad.setNombre(dto.getNombre());
        entidad.setEmail(dto.getEmail());
        entidad.setNumeroTelefonico(dto.getNumeroTelefonico());
        entidad.setRol(rolRepository.getReferenceById(dto.getRolId()));

        return entidad;
    }

    public List<UsuarioDTO> listarUsuarios(){
        return usuarioRepository.findAll()
            .stream()
            .map(this::toDTO)
            .toList();
    }

    public UsuarioDTO obtenerUsuarioPorCorreo(String correo){
        Usuario usuario = usuarioRepository.findByEmail(correo)
            .orElseThrow(() -> new RuntimeException("No existe un usuario con correo: " + correo));
        return toDTO(usuario);
    }

    public UsuarioDTO obtenerUsuarioPorId(Integer Id){
        Usuario usuario = usuarioRepository.findById(Id)
            .orElseThrow(() -> new RuntimeException("No existe un usuario con el id: " + Id));
        return toDTO(usuario);
    }

    public UsuarioDTO crearUsuario(UsuarioDTO dto) {
        Usuario usuario = toEntity(dto);
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        Usuario guardado = usuarioRepository.save(usuario);
        Carrito carrito = new Carrito();
        carrito.setUsuario(guardado);
        carritoRepository.save(carrito);
    return toDTO(guardado);
}

    public LoginResponse validarUsuario(String email, String password) {
    Usuario usuario = usuarioRepository.findByEmail(email)
            .filter(u -> passwordEncoder.matches(password, u.getPassword()))
            .orElseThrow(() -> new RuntimeException("Credenciales inválidas"));

    Integer rolId = usuario.getRol() != null ? usuario.getRol().getId() : null;
    String nombreRol = (usuario.getRol() != null && usuario.getRol().getNombreRol() != null)
            ? usuario.getRol().getNombreRol()
            : "USER";

    String token = jwtService.generarToken(usuario.getEmail(), nombreRol);

    return new LoginResponse(
            token,
            usuario.getId(),
            usuario.getNombre(),
            usuario.getEmail(),
            rolId,
            nombreRol
    );
}

    public UsuarioDTO actualizarUsuario(Integer id, UsuarioDTO dto){
        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("No se pudo encontrar un usuario con el id: " + id));

        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        usuario.setNombre(dto.getNombre());
        usuario.setEmail(dto.getEmail());
        usuario.setNumeroTelefonico(dto.getNumeroTelefonico());
        usuario.setRol(rolRepository.getReferenceById(dto.getRolId()));

        Usuario actualizado = usuarioRepository.save(usuario);
        return toDTO(actualizado);
    }

    public void eliminarUsuario(Integer id){
        if(!usuarioRepository.existsById(id)){
            throw new RuntimeException("Usuario no encontrado con el id: " + id);
        }
        usuarioRepository.deleteById(id);
    }
}
