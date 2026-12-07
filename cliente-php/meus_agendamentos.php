<?php
declare(strict_types=1);
require __DIR__ . '/layout.php';

$user = require_login('CLIENT');

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    // PUT /shops/{shopId}/appointments/{id} -> cancelar
    $shopId = (int) post('shopId');
    $id = (int) post('id');
    $result = api('PUT', "/shops/$shopId/appointments/$id", ['status' => 'CANCELLED']);
    report($result, 'Agendamento cancelado.');
    redirect('meus_agendamentos.php');
}

$result = api('GET', '/users/' . (int) $user['id'] . '/appointments');   // GET /users/{id}/appointments
$appointments = $result['data'] ?? [];

page_header('Meus agendamentos');

if ($result['error'] !== null) {
    echo '<div class="flash erro">' . h($result['error']) . '</div>';
} elseif (!$appointments) {
    echo '<p class="muted">Você ainda não tem agendamentos. <a href="lista_barbearias.php">Escolha uma barbearia</a>.</p>';
} else { ?>
    <table>
        <thead><tr><th>Barbearia</th><th>Serviço</th><th>Início</th><th>Valor</th><th>Status</th><th></th></tr></thead>
        <tbody>
        <?php foreach ($appointments as $a): ?>
            <tr>
                <td><?= h($a['shopName']) ?></td>
                <td><?= h($a['serviceName']) ?></td>
                <td><?= h(fmt_dt($a['startTime'])) ?></td>
                <td><?= money($a['price']) ?></td>
                <td><?= status_badge($a['status']) ?></td>
                <td>
                    <?php if ($a['status'] !== 'CANCELLED'): ?>
                        <form class="inline" method="post">
                            <input type="hidden" name="shopId" value="<?= h($a['shopId']) ?>">
                            <input type="hidden" name="id" value="<?= h($a['id']) ?>">
                            <button class="btn small danger" type="submit">Cancelar</button>
                        </form>
                    <?php endif; ?>
                </td>
            </tr>
        <?php endforeach; ?>
        </tbody>
    </table>
<?php }

page_footer();
