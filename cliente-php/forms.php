<?php
declare(strict_types=1);

// Funções que montam o JSON da API a partir dos campos dos formulários de barbearia.

/** Linhas de serviço (svc_name[], svc_min[], svc_price[]); linhas sem nome são ignoradas. */
function services_from_post(): array
{
    $services = [];
    foreach (($_POST['svc_name'] ?? []) as $i => $name) {
        $name = trim((string) $name);
        if ($name === '') {
            continue;
        }
        $services[] = [
            'name' => $name,
            'minutes' => (int) ($_POST['svc_min'][$i] ?? 0),
            'price' => (float) ($_POST['svc_price'][$i] ?? 0),
        ];
    }
    return $services;
}

/** Turnos (open[], close[]) no formato da API; linhas totalmente vazias são ignoradas. */
function shifts_from_post(): array
{
    $shifts = [];
    foreach (($_POST['open'] ?? []) as $i => $open) {
        $open = trim((string) $open);
        $close = trim((string) ($_POST['close'][$i] ?? ''));
        if ($open === '' && $close === '') {
            continue;
        }
        $shifts[] = ['openingTime' => $open, 'closingTime' => $close];
    }
    return $shifts;
}

/** Dias fechados marcados (closed[]), limitados aos nomes válidos. */
function closed_days_from_post(): array
{
    return array_values(array_intersect(array_keys(DIAS), (array) ($_POST['closed'] ?? [])));
}

/** Campos de turnos e dias fechados; $shop traz os valores atuais (ou null num formulário novo). */
function shift_and_day_fields(?array $shop, int $rows = 2): void
{
    $shifts = $shop['workShifts'] ?? [];
    $closed = $shop['closedDays'] ?? [];
    ?>
    <label>Turnos de funcionamento</label>
    <?php for ($i = 0; $i < $rows; $i++): ?>
        <div class="row">
            <div><input type="time" name="open[]" value="<?= h($shifts[$i]['openingTime'] ?? '') ?>" aria-label="Abre"></div>
            <div><input type="time" name="close[]" value="<?= h($shifts[$i]['closingTime'] ?? '') ?>" aria-label="Fecha"></div>
        </div>
    <?php endfor; ?>
    <p class="muted small">Primeira coluna: abre. Segunda: fecha. Deixe a linha vazia se não houver segundo turno.</p>
    <label>Dias em que a barbearia fica fechada</label>
    <div class="checks">
        <?php foreach (DIAS as $key => $label): ?>
            <label><input type="checkbox" name="closed[]" value="<?= h($key) ?>" <?= in_array($key, $closed, true) ? 'checked' : '' ?>> <?= h($label) ?></label>
        <?php endforeach; ?>
    </div>
    <?php
}
