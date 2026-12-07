<?php
declare(strict_types=1);

// Endereço da API REST (servidor Java). Altere aqui se usar outra porta.
const API_BASE = 'http://localhost:8080';

session_start();

const DIAS = [
    'MONDAY' => 'Segunda', 'TUESDAY' => 'Terça', 'WEDNESDAY' => 'Quarta', 'THURSDAY' => 'Quinta',
    'FRIDAY' => 'Sexta', 'SATURDAY' => 'Sábado', 'SUNDAY' => 'Domingo',
];

const STATUS = ['PENDING' => 'Pendente', 'CONFIRMED' => 'Confirmado', 'CANCELLED' => 'Cancelado'];

/**
 * Chama a API REST e devolve ['status' => código HTTP, 'data' => JSON já decodificado, 'error' => mensagem ou null].
 * Usa file_get_contents (não precisa habilitar a extensão cURL do PHP).
 * 'ignore_errors' faz o PHP devolver o corpo mesmo em respostas 4xx/5xx, para podermos ler a mensagem de erro.
 */
function api(string $method, string $path, ?array $body = null): array
{
    $headers = "Accept: application/json\r\n";
    $options = ['method' => $method, 'ignore_errors' => true, 'timeout' => 5];
    if ($body !== null) {
        $headers .= "Content-Type: application/json\r\n";
        $options['content'] = json_encode($body, JSON_UNESCAPED_UNICODE);
    }
    $options['header'] = $headers;

    $response = @file_get_contents(API_BASE . $path, false, stream_context_create(['http' => $options]));
    $responseHeaders = function_exists('http_get_last_response_headers')
        ? http_get_last_response_headers()
        : ($http_response_header ?? null);

    if ($response === false || empty($responseHeaders)) {
        return ['status' => 0, 'data' => null,
            'error' => 'Não foi possível conectar à API. O servidor Java está rodando em ' . API_BASE . '?'];
    }

    preg_match('#HTTP/\S+\s+(\d{3})#', $responseHeaders[0], $m);
    $status = (int) ($m[1] ?? 0);
    $data = $response === '' ? null : json_decode($response, true);

    $error = null;
    if ($status >= 400) {
        $error = (is_array($data) && isset($data['message'])) ? (string) $data['message'] : "A API respondeu com erro $status.";
    }
    return ['status' => $status, 'data' => $data, 'error' => $error];
}

/** Escapa texto antes de imprimir no HTML (evita injeção de scripts vindos da API). */
function h(mixed $value): string
{
    return htmlspecialchars((string) $value, ENT_QUOTES, 'UTF-8');
}

function money(float|int $value): string
{
    return 'R$ ' . number_format((float) $value, 2, ',', '.');
}

/** 2026-12-10T09:00:00 -> 10/12/2026 09:00 */
function fmt_dt(string $iso): string
{
    $d = DateTime::createFromFormat('Y-m-d\TH:i:s', $iso);
    return $d ? $d->format('d/m/Y H:i') : $iso;
}

function flash(string $type, string $message): void
{
    $_SESSION['flash'][] = ['type' => $type, 'message' => $message];
}

/** Registra a mensagem de sucesso ou de erro de uma chamada à API. Devolve true se deu certo. */
function report(array $result, string $okMessage): bool
{
    if ($result['error'] !== null) {
        flash('erro', $result['error']);
        return false;
    }
    flash('ok', $okMessage);
    return true;
}

function redirect(string $to): never
{
    header('Location: ' . $to);
    exit;
}

function current_user(): ?array
{
    return $_SESSION['user'] ?? null;
}

/** Exige login (e, opcionalmente, um tipo de usuário: CLIENT ou PROFESSIONAL). */
function require_login(?string $type = null): array
{
    $user = current_user();
    if ($user === null) {
        flash('erro', 'Entre na sua conta para continuar.');
        redirect('login.php');
    }
    if ($type !== null && $user['type'] !== $type) {
        flash('erro', 'Essa página não está disponível para o seu tipo de conta.');
        redirect('lista_barbearias.php');
    }
    return $user;
}

/** Lê o corpo de um formulário como texto limpo. */
function post(string $key): string
{
    return trim((string) ($_POST[$key] ?? ''));
}
