package br.com.fiap.restaurantes.application.service;

import br.com.fiap.restaurantes.application.exception.CredenciaisInvalidasException;
import br.com.fiap.restaurantes.application.port.in.AutenticacaoUseCase;
import br.com.fiap.restaurantes.application.port.out.PasswordEncoderPort;
import br.com.fiap.restaurantes.application.port.out.TokenServicePort;
import br.com.fiap.restaurantes.application.port.out.UsuarioRepositoryPort;
import br.com.fiap.restaurantes.domain.model.Email;
import br.com.fiap.restaurantes.domain.model.Usuario;

public class AutenticacaoService implements AutenticacaoUseCase {

	private final UsuarioRepositoryPort usuarioRepository;
	private final PasswordEncoderPort passwordEncoder;
	private final TokenServicePort tokenService;

	public AutenticacaoService(UsuarioRepositoryPort usuarioRepository, PasswordEncoderPort passwordEncoder,
			TokenServicePort tokenService) {
		this.usuarioRepository = usuarioRepository;
		this.passwordEncoder = passwordEncoder;
		this.tokenService = tokenService;
	}

	@Override
	public String autenticar(String email, String senha) {
		Usuario usuario = usuarioRepository.findByEmail(new Email(email).value())
				.orElseThrow(() -> new CredenciaisInvalidasException("Email ou senha inválidos"));
		if (senha == null || !passwordEncoder.matches(senha, usuario.getSenhaHash())) {
			throw new CredenciaisInvalidasException("Email ou senha inválidos");
		}
		return tokenService.gerarToken(usuario);
	}
}
