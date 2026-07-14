package br.com.fiap.restaurantes.infrastructure.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import com.fasterxml.jackson.databind.ObjectMapper;

import br.com.fiap.restaurantes.infrastructure.web.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

final class SecurityErrorWriter {

	private SecurityErrorWriter() {
	}

	static void write(ObjectMapper objectMapper, HttpServletResponse response, HttpServletRequest request,
			HttpStatus status, String titulo, String detalhe) throws IOException {
		response.setStatus(status.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setCharacterEncoding(StandardCharsets.UTF_8.name());
		ErrorResponse body = new ErrorResponse(status.value(), titulo, detalhe,
				request.getRequestURI(), OffsetDateTime.now());
		objectMapper.writeValue(response.getWriter(), body);
	}
}
