#!/usr/bin/env bash
# Publica o MVP no GitHub: cria o repositório público, envia os commits,
# abre o Pull Request e posta os dois comentários de auto-revisão.
#
# Pré-requisito: GitHub CLI autenticado -> gh auth login
# Uso: bash scripts/publicar-no-github.sh

set -euo pipefail

REPO="banco-de-alimentos-mvp"
BRANCH="feat/controle-de-doacoes-e-estoque"
DESC="MVP de controle de doacoes e estoque para bancos de alimentos comunitarios - ODS 2 Fome Zero | Experiencia Pratica III - Projeto de Software"

echo "==> 1/6 Verificando autenticação do GitHub CLI"
gh auth status

OWNER="$(gh api user --jq .login)"
echo "    Conta: $OWNER"

echo "==> 2/6 Criando o repositório público"
gh repo create "$REPO" --public --description "$DESC" || echo "    (repositório já existe, seguindo)"

echo "==> 3/6 Configurando o remoto"
git remote remove origin 2>/dev/null || true
git remote add origin "https://github.com/$OWNER/$REPO.git"

echo "==> 4/6 Enviando main e a branch de trabalho"
git push -u origin main
git push -u origin "$BRANCH"

echo "==> 5/6 Abrindo o Pull Request"
gh pr create \
  --base main \
  --head "$BRANCH" \
  --title "feat: MVP de controle de doações e estoque do banco de alimentos" \
  --body-file docs/pr-body.md

PR="$(gh pr list --head "$BRANCH" --json number --jq '.[0].number')"
echo "    PR #$PR aberto"

echo "==> 6/6 Postando os comentários de auto-revisão"
gh pr comment "$PR" --body-file docs/auto-revisao-1.md
gh pr comment "$PR" --body-file docs/auto-revisao-2.md

echo
echo "Pronto."
echo "  Repositório: https://github.com/$OWNER/$REPO"
echo "  Pull Request: https://github.com/$OWNER/$REPO/pull/$PR"
echo "  Pipeline de CI: https://github.com/$OWNER/$REPO/actions"
echo
echo "Quando o CI ficar verde, faça o merge:"
echo "  gh pr merge $PR --merge"
