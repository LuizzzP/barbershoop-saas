<?php
declare(strict_types=1);
require_once __DIR__ . '/config.php';

function page_header(string $title): void
{
    $user = current_user();
    ?>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><?= h($title) ?> · Barbershop</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>
<header class="topbar">
    <a class="brand" href="lista_barbearias.php">Barbershop</a>
    <nav>
        <a href="lista_barbearias.php">Barbearias</a>
        <?php if ($user !== null && $user['type'] === 'CLIENT'): ?>
            <a href="meus_agendamentos.php">Meus agendamentos</a>
        <?php elseif ($user !== null && $user['type'] === 'PROFESSIONAL'): ?>
            <a href="painel.php">Minhas barbearias</a>
        <?php endif; ?>
    </nav>
    <div class="who">
        <?php if ($user !== null): ?>
            <span><?= h($user['name']) ?></span>
            <a class="btn small ghost" href="logout.php">Sair</a>
        <?php else: ?>
            <a class="btn small ghost" href="login.php">Entrar</a>
            <a class="btn small" href="cadastro.php">Cadastrar</a>
        <?php endif; ?>
    </div>
</header>
<main>
    <?php foreach ($_SESSION['flash'] ?? [] as $f): ?>
        <div class="flash <?= $f['type'] === 'ok' ? 'ok' : 'erro' ?>"><?= h($f['message']) ?></div>
    <?php endforeach; unset($_SESSION['flash']); ?>
    <h1><?= h($title) ?></h1>
<?php
}

function page_footer(): void
{
    ?>
</main>
<footer>Cliente web em PHP · consome a API REST em <?= h(API_BASE) ?></footer>
</body>
</html>
<?php
}

function status_badge(string $status): string
{
    return '<span class="badge ' . h(strtolower($status)) . '">' . h(STATUS[$status] ?? $status) . '</span>';
}

/** Resumo dos turnos e dos dias fechados de uma barbearia. */
function hours_text(array $shop): string
{
    $parts = [];
    foreach ($shop['workShifts'] as $s) {
        $parts[] = $s['openingTime'] . ' às ' . $s['closingTime'];
    }
    $text = $parts ? implode(' e ', $parts) : 'horários não cadastrados';
    if ($shop['closedDays']) {
        $text .= ' (fecha: ' . implode(', ', array_map(fn($d) => DIAS[$d] ?? $d, $shop['closedDays'])) . ')';
    }
    return $text;
}
