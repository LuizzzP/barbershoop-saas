<?php
declare(strict_types=1);
require __DIR__ . '/layout.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    // POST /users
    $result = api('POST', '/users', [
        'email' => post('email'),
        'name' => post('name'),
        'password' => (string) ($_POST['password'] ?? ''),
        'type' => post('type'),
    ]);
    if (report($result, 'Conta criada! Entre com seu email e senha.')) {
        redirect('login.php');
    }
    redirect('cadastro.php');
}

page_header('Criar conta');
?>
<form class="card" method="post">
    <label for="name">Nome</label>
    <input id="name" name="name" type="text" required>
    <label for="email">Email</label>
    <input id="email" name="email" type="email" required>
    <label for="password">Senha (mínimo 6 caracteres)</label>
    <input id="password" name="password" type="password" minlength="6" required>
    <label for="type">Tipo de conta</label>
    <select id="type" name="type">
        <option value="CLIENT">Cliente</option>
        <option value="PROFESSIONAL">Profissional (dono de barbearia)</option>
    </select>
    <p><button class="btn" type="submit">Criar conta</button></p>
</form>
<?php page_footer();
