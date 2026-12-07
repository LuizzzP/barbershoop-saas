<?php
declare(strict_types=1);
require __DIR__ . '/layout.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    // POST /users/login
    $result = api('POST', '/users/login', [
        'email' => post('email'),
        'password' => (string) ($_POST['password'] ?? ''),
    ]);
    if ($result['error'] === null) {
        $_SESSION['user'] = $result['data'];   // id, name, email, type (a senha nunca volta da API)
        flash('ok', 'Bem-vindo(a), ' . $result['data']['name'] . '!');
        redirect($result['data']['type'] === 'PROFESSIONAL' ? 'painel.php' : 'lista_barbearias.php');
    }
    flash('erro', $result['error']);
    redirect('login.php');
}

page_header('Entrar');
?>
<form class="card" method="post">
    <label for="email">Email</label>
    <input id="email" name="email" type="email" required>
    <label for="password">Senha</label>
    <input id="password" name="password" type="password" required>
    <p><button class="btn" type="submit">Entrar</button>
       <a class="muted small" href="cadastro.php">Ainda não tenho conta</a></p>
</form>
<?php page_footer();
