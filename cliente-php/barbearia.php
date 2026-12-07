<?php
declare(strict_types=1);
require __DIR__ . '/layout.php';
require __DIR__ . '/forms.php';

$user = require_login('PROFESSIONAL');
$shopId = (int) ($_GET['id'] ?? 0);

$shopResult = api('GET', "/shops/$shopId");   // GET /shops/{id}
if ($shopResult['error'] !== null) {
    flash('erro', $shopResult['error']);
    redirect('painel.php');
}
$shop = $shopResult['data'];
if ($shop['ownerId'] !== $user['id']) {
    flash('erro', 'Essa barbearia pertence a outro profissional.');
    redirect('painel.php');
}

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $self = "barbearia.php?id=$shopId";
    switch (post('acao')) {
        case 'salvar_dados':      // PUT /shops/{id}
            $r = api('PUT', "/shops/$shopId", [
                'name' => post('name'),
                'workShifts' => shifts_from_post(),
                'closedDays' => closed_days_from_post(),
            ]);
            report($r, 'Dados da barbearia atualizados.');
            break;
        case 'add_servico':       // POST /shops/{id}/services
            $s = services_from_post();
            $r = api('POST', "/shops/$shopId/services", $s[0] ?? ['name' => '', 'minutes' => 0, 'price' => 0]);
            report($r, 'Serviço adicionado.');
            break;
        case 'salvar_servico':    // PUT /shops/{id}/services/{serviceId}
            $s = services_from_post();
            $r = api('PUT', "/shops/$shopId/services/" . (int) post('serviceId'), $s[0] ?? ['name' => '', 'minutes' => 0, 'price' => 0]);
            report($r, 'Serviço atualizado.');
            break;
        case 'excluir_servico':   // DELETE /shops/{id}/services/{serviceId}
            $r = api('DELETE', "/shops/$shopId/services/" . (int) post('serviceId'));
            report($r, 'Serviço excluído.');
            break;
        case 'status':            // PUT /shops/{id}/appointments/{id}
            $r = api('PUT', "/shops/$shopId/appointments/" . (int) post('id'), ['status' => post('status')]);
            report($r, post('status') === 'CONFIRMED' ? 'Agendamento confirmado.' : 'Agendamento cancelado.');
            break;
        case 'excluir_agendamento': // DELETE /shops/{id}/appointments/{id}
            $r = api('DELETE', "/shops/$shopId/appointments/" . (int) post('id'));
            report($r, 'Agendamento excluído.');
            break;
        case 'excluir_barbearia': // DELETE /shops/{id}
            $r = api('DELETE', "/shops/$shopId");
            if (report($r, 'Barbearia excluída.')) {
                redirect('painel.php');
            }
            break;
    }
    redirect($self);
}

$appointmentsResult = api('GET', "/shops/$shopId/appointments");   // GET /shops/{id}/appointments
$appointments = $appointmentsResult['data'] ?? [];

page_header($shop['name']);
?>
<h2>Dados e funcionamento</h2>
<form class="card" method="post">
    <input type="hidden" name="acao" value="salvar_dados">
    <label for="name">Nome da barbearia</label>
    <input id="name" name="name" type="text" value="<?= h($shop['name']) ?>" required>
    <?php shift_and_day_fields($shop); ?>
    <p><button class="btn" type="submit">Salvar alterações</button></p>
</form>

<h2>Serviços</h2>
<table>
    <thead><tr><th>Nome</th><th>Minutos</th><th>Preço (R$)</th><th></th></tr></thead>
    <tbody>
    <?php foreach ($shop['services'] as $s): ?>
        <tr>
            <td>
                <input form="svc<?= h($s['id']) ?>" type="hidden" name="serviceId" value="<?= h($s['id']) ?>">
                <input form="svc<?= h($s['id']) ?>" type="text" name="svc_name[]" value="<?= h($s['name']) ?>" required>
            </td>
            <td><input form="svc<?= h($s['id']) ?>" type="number" name="svc_min[]" min="1" value="<?= h($s['minutes']) ?>" required></td>
            <td><input form="svc<?= h($s['id']) ?>" type="number" name="svc_price[]" min="0" step="0.01" value="<?= h($s['price']) ?>" required></td>
            <td class="actions">
                <button form="svc<?= h($s['id']) ?>" class="btn small" type="submit" name="acao" value="salvar_servico">Salvar</button>
                <button form="svc<?= h($s['id']) ?>" class="btn small danger" type="submit" name="acao" value="excluir_servico"
                        onclick="return confirm('Excluir este serviço?')">Excluir</button>
            </td>
        </tr>
    <?php endforeach; ?>
    <?php if (!$shop['services']): ?><tr><td colspan="4" class="muted">Nenhum serviço cadastrado.</td></tr><?php endif; ?>
    </tbody>
</table>
<?php foreach ($shop['services'] as $s): ?>
    <form method="post" id="svc<?= h($s['id']) ?>"></form>
<?php endforeach; ?>
<form class="card" method="post">
    <input type="hidden" name="acao" value="add_servico">
    <strong>Adicionar serviço</strong>
    <div class="row">
        <div><input type="text" name="svc_name[]" placeholder="Nome" required></div>
        <div><input type="number" name="svc_min[]" min="1" placeholder="Minutos" required></div>
        <div><input type="number" name="svc_price[]" min="0" step="0.01" placeholder="Preço (R$)" required></div>
        <div><button class="btn" type="submit">Adicionar</button></div>
    </div>
</form>

<h2>Agenda</h2>
<?php if ($appointmentsResult['error'] !== null): ?>
    <div class="flash erro"><?= h($appointmentsResult['error']) ?></div>
<?php elseif (!$appointments): ?>
    <p class="muted">Nenhum agendamento por enquanto.</p>
<?php else: ?>
    <table>
        <thead><tr><th>Cliente</th><th>Serviço</th><th>Início</th><th>Valor</th><th>Status</th><th></th></tr></thead>
        <tbody>
        <?php foreach ($appointments as $a): ?>
            <tr>
                <td><?= h($a['clientName']) ?></td>
                <td><?= h($a['serviceName']) ?></td>
                <td><?= h(fmt_dt($a['startTime'])) ?></td>
                <td><?= money($a['price']) ?></td>
                <td><?= status_badge($a['status']) ?></td>
                <td>
                    <form class="inline actions" method="post">
                        <input type="hidden" name="id" value="<?= h($a['id']) ?>">
                        <?php if ($a['status'] === 'PENDING'): ?>
                            <button class="btn small good" type="submit" name="acao" value="status"
                                    onclick="this.form.status.value='CONFIRMED'">Confirmar</button>
                        <?php endif; ?>
                        <?php if ($a['status'] !== 'CANCELLED'): ?>
                            <button class="btn small ghost" type="submit" name="acao" value="status"
                                    onclick="this.form.status.value='CANCELLED'">Cancelar</button>
                        <?php endif; ?>
                        <input type="hidden" name="status" value="">
                        <button class="btn small danger" type="submit" name="acao" value="excluir_agendamento"
                                onclick="return confirm('Excluir este agendamento?')">Excluir</button>
                    </form>
                </td>
            </tr>
        <?php endforeach; ?>
        </tbody>
    </table>
<?php endif; ?>

<h2>Excluir barbearia</h2>
<form class="card" method="post">
    <input type="hidden" name="acao" value="excluir_barbearia">
    <p class="muted">Apaga também os serviços e todos os agendamentos desta barbearia.</p>
    <button class="btn danger" type="submit" onclick="return confirm('Excluir esta barbearia e todos os seus agendamentos?')">Excluir barbearia</button>
</form>
<?php page_footer();
