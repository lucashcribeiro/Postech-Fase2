package br.com.fiap.restaurantes.infrastructure.config;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Objects;

import org.springframework.transaction.support.TransactionTemplate;

import br.com.fiap.restaurantes.application.port.in.SomenteLeitura;

public final class TransactionalUseCaseDecorator {

	private TransactionalUseCaseDecorator() {
	}

	public static <T> T wrap(Class<T> portIn, T useCase, TransactionTemplate transactionTemplate) {
		TransactionTemplate somenteLeitura = new TransactionTemplate(
				Objects.requireNonNull(transactionTemplate.getTransactionManager(),
						"TransactionTemplate sem PlatformTransactionManager"),
				transactionTemplate);
		somenteLeitura.setReadOnly(true);

		Object proxy = Proxy.newProxyInstance(portIn.getClassLoader(), new Class<?>[] { portIn },
				(proxyInstance, method, args) -> {
					if (method.getDeclaringClass() == Object.class) {
						return invokeObjectMethod(proxyInstance, useCase, method, args);
					}
					TransactionTemplate template = method.isAnnotationPresent(SomenteLeitura.class)
							? somenteLeitura
							: transactionTemplate;
					return template.execute(status -> invoke(useCase, method, args));
				});
		return portIn.cast(proxy);
	}

	private static Object invokeObjectMethod(Object proxy, Object useCase, Method method, Object[] args) {
		return switch (method.getName()) {
			case "equals" -> proxy == args[0];
			case "hashCode" -> System.identityHashCode(proxy);
			default -> useCase.toString();
		};
	}

	private static Object invoke(Object useCase, Method method, Object[] args) {
		try {
			return method.invoke(useCase, args);
		}
		catch (InvocationTargetException ex) {
			if (ex.getCause() instanceof RuntimeException runtimeException) {
				throw runtimeException;
			}
			if (ex.getCause() instanceof Error error) {
				throw error;
			}
			throw new IllegalStateException("Falha ao executar caso de uso", ex.getCause());
		}
		catch (IllegalAccessException ex) {
			throw new IllegalStateException("Falha ao executar caso de uso", ex);
		}
	}
}
