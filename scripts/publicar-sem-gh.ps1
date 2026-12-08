# Publica o MVP no GitHub usando só o git (sem GitHub CLI).
#
# ANTES DE RODAR: crie o repositório vazio em https://github.com/new
#   Repository name .... banco-de-alimentos-mvp
#   Visibilidade ....... Public
#   NÃO marque "Add a README file", nem .gitignore, nem licença.
#
# Uso (PowerShell, dentro da pasta do projeto):
#   powershell -ExecutionPolicy Bypass -File scripts\publicar-sem-gh.ps1

$ErrorActionPreference = "Stop"

$owner  = "joseeliasdeoliveiralopes-oss"
$repo   = "banco-de-alimentos-mvp"
$branch = "feat/controle-de-doacoes-e-estoque"
$url    = "https://github.com/$owner/$repo.git"

Write-Host "==> 1/3 Verificando o git"
git --version

Write-Host "==> 2/3 Apontando o projeto para o seu repositorio"
git remote remove origin 2>$null
git remote add origin $url
git remote -v

Write-Host "==> 3/3 Enviando os commits"
Write-Host "    (se abrir uma janela do navegador pedindo login do GitHub, autorize)"
git push -u origin main
git push -u origin $branch

Write-Host ""
Write-Host "================================================================"
Write-Host " Commits enviados."
Write-Host ""
Write-Host " Repositorio:  https://github.com/$owner/$repo"
Write-Host " Commits:      https://github.com/$owner/$repo/commits/main"
Write-Host " Actions (CI): https://github.com/$owner/$repo/actions"
Write-Host ""
Write-Host " FALTA ABRIR O PULL REQUEST (pelo navegador):"
Write-Host "   https://github.com/$owner/$repo/compare/main...$branch"
Write-Host ""
Write-Host "   1. Clique em 'Create pull request'"
Write-Host "   2. Titulo: feat: MVP de controle de doacoes e estoque do banco de alimentos"
Write-Host "   3. Descricao: cole o conteudo de docs\pr-body.md"
Write-Host "   4. Depois de criado, poste 2 comentarios no PR:"
Write-Host "        - conteudo de docs\auto-revisao-1.md"
Write-Host "        - conteudo de docs\auto-revisao-2.md"
Write-Host "================================================================"
