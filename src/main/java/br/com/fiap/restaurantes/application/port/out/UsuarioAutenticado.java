package br.com.fiap.restaurantes.application.port.out;

import java.util.Set;

public record UsuarioAutenticado(Long id, String email, Set<String> papeis) {
}
