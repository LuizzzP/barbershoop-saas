<?php
declare(strict_types=1);
require __DIR__ . '/layout.php';
require __DIR__ . '/forms.php';

$user = require_login('PROFESSIONAL');

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    // POST /shops
    $result = api('POST', '/shops', [
        'ownerId' => $user['id'],
        'name' => post('name'),
        'services' => services_from_post(),
        'workShifts' => shifts_from_post(),
        'closedDays' => closed_days_from_post(),
    ]);
    if (report($result, 'Barbearia cadastrada!')) {
        redirect('barbearia.php?id=' . (int) $result['data']['id']);
    }
    redirect('nova_barbearia.php');
}

page_header('Nova barbearia');
?>
<form class="card" method="post">
    <label for="name">Nome da barbearia</label>
    <input id="name" name="name" type="text" required>

    <h2>Serviços</h2>
    <?php for ($i = 0; $i < 3; $i++): ?>
        <div class="row">
            <div><input type="text" name="svc_name[]" placeholder="Nome (ex.: Corte)"></div>
            <div><input type="number" name="svc_min[]" min="1" placeholder="Minutos"></div>
            <div><input type="number" name="svc_price[]" min="0" step="0.01" placeholder="Preço (R$)"></div>
        </div>
    <?php endfor; ?>
    <p class="muted small">Deixe em branco as linhas que não for usar. Você pode adicionar mais serviços depois.</p>

    <h2>Funcionamento</h2>
    <?php shift_and_day_fields(null); ?>

    <p><button class="btn" type="submit">Cadastrar barbearia</button></p>
</form>
<?php page_footer();
