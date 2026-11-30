#!/usr/bin/env bash
# 使い方:
#   ./run.sh              … SELogger なしで起動
#   ./run.sh trace        … SELogger 付きで起動（全区間を nearomni で記録）
#   ./run.sh interval     … ログインボタンの処理が始まってから、ホーム画面を表示し終えるまでを omni で記録
#   末尾に --auto を付けると自動操作して終了する（例: ./run.sh trace --auto）
set -euo pipefail
cd "$(dirname "$0")"

AGENT=../tools/selogger-0.6.0.jar
OUT=target/classes

# -g: ローカル変数名・行番号をトレースに出すためのデバッグ情報
javac -g -encoding UTF-8 -d "$OUT" $(find src -name '*.java')

MODE=${1:-plain}
[[ $# -gt 0 ]] && shift

case "$MODE" in
  plain)
    java -cp "$OUT" com.example.swing.App "$@" ;;
  trace)
    rm -rf target/selogger-trace
    java -javaagent:"$AGENT"=output=target/selogger-trace,i=com/example/swing/ \
         -cp "$OUT" com.example.swing.App "$@" ;;
  interval)
    rm -rf target/selogger-interval
    java -javaagent:"$AGENT"=output=target/selogger-interval,format=omni,weave=EXEC+CALL+PARAM,logstart='com/example/swing/LoginPanel#actionPerformed##METHOD_ENTRY',logend='com/example/swing/App#showHome##METHOD_EXIT' \
         -cp "$OUT" com.example.swing.App "$@" ;;
  *)
    echo "unknown mode: $MODE" >&2; exit 1 ;;
esac
