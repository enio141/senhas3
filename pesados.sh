#!/usr/bin/env bash
# Sincroniza arquivos-pesados/ com o Google Drive via rclone.
# Usa "copy" (nunca "sync"): nada e apagado no Drive nem no projeto.
# Uso: ./pesados.sh [subir|baixar|status|instalar]
set -euo pipefail
cd "$(dirname "$0")"
PROJETO="${PROJETO_NOME:-$(basename "$PWD")}"
REMOTO="${RCLONE_REMOTE:-gdrive:Projetos/${PROJETO}/arquivos-pesados}"
PASTA="arquivos-pesados"
mkdir -p "$PASTA"
gerar_manifesto() {
  { echo "# Arquivos pesados de ${PROJETO} (ficam no Drive, nao no GitHub)"
    echo "# Remoto rclone: ${REMOTO}"
    find "$PASTA" -type f ! -name '.gitkeep' -printf '%s\t%p\n' | sort -k2
  } > pesados-manifest.txt
}
# Arquivos que o app precisa em caminho fixo: copia de/para arquivos-pesados/
# Formato: "nome-em-arquivos-pesados|caminho-no-projeto"
MAPA=(
  "abertura.mp4|app/src/main/res/raw/abertura.mp4"
)
recolher() {  # projeto -> arquivos-pesados (antes de subir)
  for item in "${MAPA[@]}"; do
    [ -n "$item" ] || continue
    nome="${item%%|*}"; caminho="${item#*|}"
    if [ -f "$caminho" ]; then cp -f "$caminho" "$PASTA/$nome"; fi
  done
}
restaurar() {  # arquivos-pesados -> projeto (depois de baixar)
  for item in "${MAPA[@]}"; do
    [ -n "$item" ] || continue
    nome="${item%%|*}"; caminho="${item#*|}"
    if [ -f "$PASTA/$nome" ]; then mkdir -p "$(dirname "$caminho")"; cp -f "$PASTA/$nome" "$caminho"; echo "Restaurado: $caminho"; fi
  done
}
case "${1:-status}" in
  instalar)
    git config core.hooksPath .githooks
    echo "Hook de pre-push ativado (.githooks). Configure o rclone uma vez: rclone config (remoto 'gdrive')."
    ;;
  subir)
    recolher; gerar_manifesto
    if [ -z "$(find "$PASTA" -type f ! -name '.gitkeep' -print -quit)" ]; then
      echo "Nenhum arquivo pesado para subir."; exit 0
    fi
    command -v rclone >/dev/null || { echo "rclone nao instalado. No Termux: pkg install rclone && rclone config" >&2; exit 1; }
    echo "Subindo $PASTA/ -> $REMOTO"
    rclone copy "$PASTA" "$REMOTO" --progress
    echo "OK. Confira pesados-manifest.txt e commite ele junto (vai pro GitHub)."
    ;;
  baixar)
    command -v rclone >/dev/null || { echo "rclone nao instalado. No Termux: pkg install rclone && rclone config" >&2; exit 1; }
    echo "Baixando $REMOTO -> $PASTA/"
    rclone copy "$REMOTO" "$PASTA" --progress
    restaurar; gerar_manifesto; echo "OK."
    ;;
  status)
    recolher; gerar_manifesto; cat pesados-manifest.txt
    echo; echo "Remoto: $REMOTO"
    ;;
  *) echo "Uso: ./pesados.sh [subir|baixar|status|instalar]" >&2; exit 2;;
esac
