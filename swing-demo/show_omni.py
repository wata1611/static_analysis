"""SELogger の omni 形式のログ（log-*.txt）を、dataids.txt と突き合わせて時系列で表示する。

使い方: python3 show_omni.py target/selogger-interval
"""
import csv
import glob
import sys
from pathlib import Path

d = Path(sys.argv[1] if len(sys.argv) > 1 else "target/selogger-interval")

# DataId → 記録箇所（クラス、メソッド、行番号、イベント、属性）
loc = {}
with open(d / "dataids.txt", encoding="utf-8") as f:
    for r in csv.DictReader(f):
        loc[r["DataID"]] = r

# オブジェクトID → 文字列の中身（String オブジェクトのみ）
strings = {}
for p in glob.glob(str(d / "LOG$String*.txt")):
    with open(p, encoding="utf-8") as f:
        for oid, _length, text in csv.reader(f):
            strings[oid] = text

# 属性の中から表示に役立つもの（変数名、呼び出し先など）だけを取り出す
def short_attr(attrs):
    keep = []
    for kv in attrs.split(","):
        k, _, v = kv.partition("=")
        if k in ("name", "owner"):
            keep.append(v.split("/")[-1])
    return ".".join(reversed(keep)) if keep else ""

for p in sorted(glob.glob(str(d / "log-*.txt"))):
    with open(p, encoding="utf-8") as f:
        for r in csv.DictReader(f):
            l = loc[r["DataId"]]
            if l["EventType"] in ("LABEL", "LINE_NUMBER", "RESERVED"):
                continue
            value = r["Value"]
            # ValueDesc が L（オブジェクト）なら、文字列の中身があれば表示する
            if l["ValueDesc"].startswith("L") and value in strings:
                value = f'"{strings[value]}"'
            cls = l["ClassName"].split("/")[-1]
            print(f'{r["Seqnum"]:>4} th{r["ThreadId"]} {cls}.{l["MethodName"]}:{l["Line"]:<3} '
                  f'{l["EventType"]:<20} {short_attr(l["Attributes"]):<28} {value}')
