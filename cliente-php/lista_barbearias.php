<?php
declare(strict_types=1);
require __DIR__ . '/layout.php';

$user = current_user();
$result = api('GET', '/shops');   // GET /shops
$shops = $result['data'] ?? [];

page_header('Barbearias');

if ($result['error'] !== null) {
    echo '<div class="flash erro">' . h($result['error']) . '</div>';
} elseif (!$shops) {
    echo '<p class="muted">Nenhuma barbearia cadastrada ainda.</p>';
} else { ?>
    <table>
        <thead><tr><th>Barbearia</th><th>Serviços</th><th>Funcionamento</th><th></th></tr></thead>
        <tbody>
        <?php foreach ($shops as $shop): ?>
            <tr>
                <td><strong><?= h($shop['name']) ?></strong></td>
                <td>
                    <?php foreach ($shop['services'] as $s): ?>
                        <?= h($s['name']) ?> <span class="muted small">(<?= h($s['minutes']) ?> min · <?= money($s['price']) ?>)</span><br>
                    <?php endforeach; ?>
                    <?php if (!$shop['services']): ?><span class="muted">sem serviços</span><?php endif; ?>
                </td>
                <td class="small"><?= h(hours_text($shop)) ?></td>
                <td>
                    <?php if ($user === null || $user['type'] === 'CLIENT'): ?>
                        <a class="btn small" href="agendar.php?shop=<?= h($shop['id']) ?>">Agendar</a>
                    <?php endif; ?>
                </td>
            </tr>
        <?php endforeach; ?>
        </tbody>
    </table>
<?php }

page_footer();
