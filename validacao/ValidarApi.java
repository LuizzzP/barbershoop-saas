import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Valida a integracao percorrendo todos os endpoints da API (GET, POST, PUT e DELETE).
 * Com o servidor ligado, rode a partir desta pasta:   java ValidarApi.java
 * Opcional: java ValidarApi.java http://localhost:8081
 * O resultado completo tambem e salvo em validacao_resultado.txt (para anexar ao relatorio).
 * Os cadastros usam emails unicos por execucao, entao pode rodar varias vezes.
 */
public class ValidarApi {

	static String base = "http://localhost:8080";
	static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
	static final List<String> LOG = new ArrayList<>();
	static int total = 0, passed = 0;

	public static void main(String[] args) throws Exception {
		if (args.length > 0) {
			base = args[0].replaceAll("/+$", "");
		}
		String run = String.valueOf(System.currentTimeMillis());
		say("VALIDACAO DA API  -  " + base + "  -  " + LocalDateTime.now().withNano(0));
		say("=".repeat(78));

		say("\n[Usuarios]");
		String pro = call("POST", "/users", """
				{"email":"pro%s@teste.com","name":"Carlos Barbeiro","password":"senha123","type":"PROFESSIONAL"}""".formatted(run),
				201, "cadastra profissional");
		long proId = num(pro, "\"id\":(\\d+)");
		String cli = call("POST", "/users", """
				{"email":"cli%s@teste.com","name":"Joao Cliente","password":"senha123","type":"CLIENT"}""".formatted(run),
				201, "cadastra cliente");
		long cliId = num(cli, "\"id\":(\\d+)");
		call("POST", "/users", """
				{"email":"cli%s@teste.com","name":"Outro","password":"senha123","type":"CLIENT"}""".formatted(run),
				409, "email repetido e recusado");
		call("POST", "/users", """
				{"email":"x%s@teste.com","name":"Senha Curta","password":"123","type":"CLIENT"}""".formatted(run),
				400, "senha curta e recusada");
		call("POST", "/users/login", """
				{"email":"cli%s@teste.com","password":"senha123"}""".formatted(run), 200, "login correto");
		call("POST", "/users/login", """
				{"email":"cli%s@teste.com","password":"errada"}""".formatted(run), 401, "login com senha errada");

		say("\n[Barbearias]");
		call("GET", "/shops", null, 200, "lista barbearias");
		String shop = call("POST", "/shops", """
				{"ownerId":%d,"name":"Barbearia Central",
				 "services":[{"name":"Corte","minutes":30,"price":35.0},{"name":"Barba","minutes":45,"price":25.0}],
				 "workShifts":[{"openingTime":"08:00","closingTime":"12:00"},{"openingTime":"14:00","closingTime":"18:00"}],
				 "closedDays":["SUNDAY"]}""".formatted(proId), 201, "profissional cadastra barbearia");
		long shopId = num(shop, "\"id\":(\\d+)");
		long corteId = num(shop, "\"services\":\\[\\{\"id\":(\\d+)");
		call("POST", "/shops", """
				{"ownerId":%d,"name":"Nao pode"}""".formatted(cliId), 400, "cliente nao cadastra barbearia");
		call("GET", "/shops/" + shopId, null, 200, "busca a barbearia pelo id");
		call("GET", "/shops/999999", null, 404, "barbearia inexistente");
		call("PUT", "/shops/" + shopId, """
				{"name":"Barbearia Central Premium","workShifts":[{"openingTime":"08:00","closingTime":"12:00"},{"openingTime":"14:00","closingTime":"18:00"}],"closedDays":["SUNDAY","MONDAY"]}""",
				200, "atualiza nome e dias fechados");

		say("\n[Servicos]");
		String barba = call("POST", "/shops/" + shopId + "/services", """
				{"name":"Sobrancelha","minutes":15,"price":10.0}""", 201, "adiciona servico");
		long extraId = num(barba, "\"id\":(\\d+)");
		call("PUT", "/shops/" + shopId + "/services/" + extraId, """
				{"name":"Sobrancelha Premium","minutes":20,"price":15.0}""", 200, "atualiza servico");
		call("POST", "/shops/" + shopId + "/services", """
				{"name":"Invalido","minutes":0,"price":10.0}""", 400, "servico com duracao zero e recusado");

		say("\n[Agendamentos]  (2026-12-10 e uma quinta-feira, 2026-12-14 e uma segunda, 2026-12-13 e um domingo)");
		call("GET", "/shops/" + shopId + "/availability?date=2026-12-10&serviceId=" + corteId, null, 200, "horarios livres na quinta");
		call("GET", "/shops/" + shopId + "/availability?date=2026-12-13&serviceId=" + corteId, null, 400, "domingo: barbearia fechada");
		call("GET", "/shops/" + shopId + "/availability?date=2026-12-14&serviceId=" + corteId, null, 400, "segunda: barbearia fechada (apos o PUT)");
		String ag = call("POST", "/shops/" + shopId + "/appointments", """
				{"clientId":%d,"serviceId":%d,"startTime":"2026-12-10T09:00:00"}""".formatted(cliId, corteId),
				201, "cliente agenda 09:00 (fica PENDING)");
		long agId = num(ag, "\"id\":(\\d+)");
		call("POST", "/shops/" + shopId + "/appointments", """
				{"clientId":%d,"serviceId":%d,"startTime":"2026-12-10T09:00:00"}""".formatted(cliId, corteId),
				409, "mesmo horario e recusado");
		call("POST", "/shops/" + shopId + "/appointments", """
				{"clientId":%d,"serviceId":%d,"startTime":"2026-12-10T09:10:00"}""".formatted(cliId, corteId),
				400, "horario fora da grade de 30 min");
		call("POST", "/shops/" + shopId + "/appointments", """
				{"clientId":%d,"serviceId":%d,"startTime":"2026-12-10T10:30:00"}""".formatted(proId, corteId),
				400, "profissional nao agenda");
		call("GET", "/shops/" + shopId + "/appointments", null, 200, "lista agendamentos da barbearia");
		call("GET", "/users/" + cliId + "/appointments", null, 200, "lista agendamentos do cliente");
		call("PUT", "/shops/" + shopId + "/appointments/" + agId, """
				{"status":"CONFIRMED"}""", 200, "confirma agendamento pendente");
		call("PUT", "/shops/" + shopId + "/appointments/" + agId, """
				{"status":"CONFIRMED"}""", 409, "confirmar de novo e recusado");
		call("PUT", "/shops/" + shopId + "/appointments/" + agId, """
				{"status":"CANCELLED"}""", 200, "cancela agendamento");
		call("PUT", "/shops/" + shopId + "/appointments/" + agId, """
				{"status":"CANCELLED"}""", 409, "cancelar de novo e recusado");
		String ag2 = call("POST", "/shops/" + shopId + "/appointments", """
				{"clientId":%d,"serviceId":%d,"startTime":"2026-12-10T09:00:00"}""".formatted(cliId, corteId),
				201, "horario cancelado volta a ficar livre");
		long ag2Id = num(ag2, "\"id\":(\\d+)");
		call("DELETE", "/shops/" + shopId + "/appointments/" + ag2Id, null, 204, "exclui agendamento");
		call("GET", "/shops/" + shopId + "/appointments/" + ag2Id, null, 404, "agendamento excluido nao existe mais");

		say("\n[Exclusoes]");
		call("DELETE", "/shops/" + shopId + "/services/" + corteId, null, 409, "servico com agendamento nao e excluido");
		call("DELETE", "/shops/" + shopId + "/services/" + extraId, null, 204, "exclui servico sem agendamentos");
		call("DELETE", "/shops/" + shopId, null, 204, "exclui barbearia (e o que pertence a ela)");
		call("GET", "/shops/" + shopId, null, 404, "barbearia excluida nao existe mais");

		say("\n" + "=".repeat(78));
		say("RESULTADO: " + passed + " de " + total + " verificacoes OK" + (passed == total ? "  -  integracao validada" : "  -  HA FALHAS (veja as linhas FALHA acima)"));
		Files.write(Path.of("validacao_resultado.txt"), LOG, StandardCharsets.UTF_8);
		say("Resultado completo salvo em validacao_resultado.txt");
		System.exit(passed == total ? 0 : 1);
	}

	/** Faz a requisicao, compara o status com o esperado e imprime a linha de resultado. Devolve o corpo. */
	static String call(String method, String path, String body, int expected, String what) throws Exception {
		total++;
		int status;
		String response;
		try {
			HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(base + path)).timeout(Duration.ofSeconds(10))
					.header("Accept", "application/json");
			if (body != null) {
				b.header("Content-Type", "application/json");
				b.method(method, BodyPublishers.ofString(body.replaceAll("\\s*\\n\\s*", " ").trim(), StandardCharsets.UTF_8));
			} else {
				b.method(method, BodyPublishers.noBody());
			}
			HttpResponse<String> r = HTTP.send(b.build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
			status = r.statusCode();
			response = r.body();
		} catch (IOException e) {
			say("[FALHA] " + method + " " + path + "  -  nao foi possivel conectar em " + base + " (" + e.getClass().getSimpleName() + "). O servidor esta ligado?");
			System.exit(2);
			return "";
		}
		boolean ok = status == expected;
		if (ok) {
			passed++;
		}
		say("[" + (ok ? " OK  " : "FALHA") + "] " + String.format("%-6s %-58s", method, path)
				+ " esperado " + expected + "  recebido " + status);
		say("         " + what);
		if (!response.isBlank()) {
			say("         resposta: " + (response.length() > 300 ? response.substring(0, 300) + "..." : response));
		}
		return response;
	}

	static long num(String text, String regex) {
		Matcher m = Pattern.compile(regex).matcher(text);
		return m.find() ? Long.parseLong(m.group(1)) : -1;
	}

	static void say(String line) {
		System.out.println(line);
		LOG.add(line);
	}
}
