<?php
declare(strict_types=1);
require __DIR__ . '/layout.php';

$user = require_login('CLIENT');
$shopId = (int) ($_GET['shop'] ?? 0);

$shopResult = api('GET', "/shops/$shopId");   // GET /shops/{id}
if ($shopResult['error'] !== null) {
    flash('erro', $shopResult['error']);
    redirect('lista_barbearias.php');
}
$shop = $shopResult['data'];

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    // POST /shops/{shopId}/appointments
    $result = api('POST', "/shops/$shopId/appointments", [
        'clientId' => $user['id'],
        'serviceId' => (int) post('serviceId'),
        'startTime' => post('startTime'),
    ]);
    if (report($result, 'Pedido de agendamento enviado! Aguarde a confirmação do barbeiro.')) {
        redirect('meus_agendamentos.php');
    }
    redirect('agendar.php?shop=' . $shopId . '&serviceId=' . (int) post('serviceId') . '&date=' . urlencode(substr(post('startTime'), 0, 10)));
}

$serviceId = (int) ($_GET['serviceId'] ?? 0);
$date = trim((string) ($_GET['date'] ?? ''));
$slots = null;
$slotError = null;
if ($serviceId > 0 && $date !== '') {
    // GET /shops/{shopId}/availability?date=...&serviceId=...
    $availability = api('GET', "/shops/$shopId/availability?" . http_build_query(['date' => $date, 'serviceId' => $serviceId]));
    if ($availability['error'] !== null) {
        $slotError = $availability['error'];
    } else {
        $slots = $availability['data'];
    }
}

page_header('Agendar em ' . $shop['name']);
?>
<p class="muted">Funcionamento: <?= h(hours_text($shop)) ?></p>
<form class="card" method="get">
    <input type="hidden" name="shop" value="<?= h($shopId) ?>">
    <div class="row">
        <div>
            <label for="serviceId">Serviço</label>
            <select id="serviceId" name="serviceId" required>
                <option value="">Escolha…</option>
                <?php foreach ($shop['services'] as $s): ?>
                    <option value="<?= h($s['id']) ?>" <?= $serviceId === $s['id'] ? 'selected' : '' ?>>
                        <?= h($s['name']) ?> — <?= h($s['minutes']) ?> min — <?= money($s['price']) ?>
                    </option>
                <?php endforeach; ?>
            </select>
        </div>
        <div>
            <label for="date">Data</label>
            <input id="date" name="date" type="date" value="<?= h($date) ?>" required>
        </div>
    </div>
    <p><button class="btn" type="submit">Ver horários livres</button></p>
</form>

<?php if ($slotError !== null): ?>
    <div class="flash erro"><?= h($slotError) ?></div>
<?php elseif ($slots !== null && !$slots): ?>
    <p class="muted">Não há horários livres nesse dia para esse serviço.</p>
<?php elseif ($slots): ?>
    <h2>Horários livres em <?= h(date('d/m/Y', strtotime($date))) ?></h2>
    <form method="post" class="slots">
        <input type="hidden" name="serviceId" value="<?= h($serviceId) ?>">
        <?php foreach ($slots as $slot): ?>
            <button class="btn small" type="submit" name="startTime" value="<?= h($slot['startTime']) ?>">
                <?= h(substr($slot['startTime'], 11, 5)) ?> – <?= h(substr($slot['endTime'], 11, 5)) ?>
            </button>
        <?php endforeach; ?>
    </form>
<?php endif;

page_footer();
