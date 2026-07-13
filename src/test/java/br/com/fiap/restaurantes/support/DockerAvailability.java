package br.com.fiap.restaurantes.support;

import java.io.IOException;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;

public final class DockerAvailability {

	private DockerAvailability() {
	}

	public static boolean isDockerAvailable() {
		try {
			Process process = new ProcessBuilder("docker", "info")
					.redirectErrorStream(true)
					.start();
			boolean finished = process.waitFor(5, java.util.concurrent.TimeUnit.SECONDS);
			return finished && process.exitValue() == 0;
		}
		catch (Exception ex) {
			return Files.exists(Path.of("/var/run/docker.sock")) && canConnectSocket();
		}
	}

	private static boolean canConnectSocket() {
		try (Socket socket = new Socket("127.0.0.1", 2375)) {
			return true;
		}
		catch (IOException ex) {
			return false;
		}
	}
}
