# Publica o MVP no GitHub: cria o repositório público, envia os commits,
# abre o Pull Request e posta os dois comentários de auto-revisão.
#
# Pré-requisito: GitHub CLI autenticado -> gh auth login
# Uso (PowerShell, na raiz do projeto):
#   powershell -ExecutionPolicy Bypass -File scripts\publicar-no-github.ps1

$ErrorActionPreference = "Stop"

$repo   = "banco-de-alimentos-mvp"
$branch = "feat/controle-de-doacoes-e-estoque"
$desc   = "MVP de controle de doacoes e estoque para bancos de alimentos comunitarios - ODS 2 Fome Zero | Experiencia Pratica III - Projeto de Software"

Write-Host "==> 1/6 Verificando autenticacao do GitHub CLI"
gh auth status

$owner = (gh api user --jq .login).Trim()
Write-Host "    Conta: $owner"

Write-Host "==> 2/6 Criando o repositorio publico"
gh repo create $repo --public --description $desc
if ($LASTEXITCODE -ne 0) { Write-Host "    (repositorio ja existe, seguindo)" }

Write-Host "==> 3/6 Configurando o remoto"
git remote remove origin 2>$null
git remote add origin "https://github.com/$owner/$repo.git"

Write-Host "==> 4/6 Enviando main e a branch de trabalho"
git push -u origin main
git push -u origin $branch

Write-Host "==> 5/6 Abrindo o Pull Request"
gh pr create --base main --head $branch --title "feat: MVP de controle de doacoes e estoque do banco de alimentos" --body-file docs/pr-body.md

$pr = (gh pr list --head $branch --json number --jq '.[0].number').Trim()
Write-Host "    PR #$pr aberto"

Write-Host "==> 6/6 Postando os comentarios de auto-revisao"
gh pr comment $pr --body-file docs/auto-revisao-1.md
gh pr comment $pr --body-file docs/auto-revisao-2.md

Write-Host ""
Write-Host "Pronto."
Write-Host "  Repositorio:   https://github.com/$owner/$repo"
Write-Host "  Pull Request:  https://github.com/$owner/$repo/pull/$pr"
Write-Host "  Pipeline CI:   https://github.com/$owner/$repo/actions"
Write-Host ""
Write-Host "Quando o CI ficar verde, faca o merge:"
Write-Host "  gh pr merge $pr --merge"
