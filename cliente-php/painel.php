<?php
declare(strict_types=1);
require __DIR__ . '/layout.php';

$user = require_login('PROFESSIONAL');

$result = api('GET', '/shops');   // GET /shops (o PHP separa as barbearias do dono logado)
$mine = array_values(array_filter($result['data'] ?? [], fn($s) => $s['ownerId'] === $user['id']));

page_header('Minhas barbearias');
?>
<p><a class="btn" href="nova_barbearia.php">Cadastrar nova barbearia</a></p>
<?php
if ($result['error'] !== null) {
    echo '<div class="flash erro">' . h($result['error']) . '</div>';
} elseif (!$mine) {
    echo '<p class="muted">Você ainda não cadastrou nenhuma barbearia.</p>';
} else { ?>
    <table>
        <thead><tr><th>Barbearia</th><th>Serviços</th><th>Funcionamento</th><th></th></tr></thead>
        <tbody>
        <?php foreach ($mine as $shop): ?>
            <tr>
                <td><strong><?= h($shop['name']) ?></strong></td>
                <td><?= h(count($shop['services'])) ?></td>
                <td class="small"><?= h(hours_text($shop)) ?></td>
                <td><a class="btn small" href="barbearia.php?id=<?= h($shop['id']) ?>">Gerenciar</a></td>
            </tr>
        <?php endforeach; ?>
        </tbody>
    </table>
<?php }

page_footer();
