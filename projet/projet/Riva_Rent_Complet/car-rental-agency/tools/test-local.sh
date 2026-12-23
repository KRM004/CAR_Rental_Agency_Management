#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
out="$(mktemp -d)"
trap 'rm -rf "$out"' EXIT
javac --release 17 -encoding UTF-8 -d "$out" \
 src/main/java/ma/uir/awd/metier/{ErreurMetier,Regles,FactureCalcul,CalculFacture}.java \
 src/main/java/ma/uir/awd/model/HistoriqueLocation.java \
 src/main/java/ma/uir/awd/metier/ml/{Features,Mesures,PartitionChronologique}.java \
 src/main/java/ma/uir/awd/util/StockagePhotos.java tools/Smoke.java
java -cp "$out" Smoke
