<?php
require __DIR__ . '/config.php';
unset($_SESSION['user']);
flash('ok', 'Você saiu da conta.');
redirect('lista_barbearias.php');
