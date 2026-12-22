#!/usr/bin/env bash
# 4 technos x 4 charges x 3 tailles x 3 répétitions (environ 75 min)
mkdir -p results
for p in rest soap graphql grpc; do
 for v in 10 100 500 1000; do
  for s in 1 10 100; do
   for n in 1 2 3; do
    f=results/$p-vus$v-${s}kb-run$n
    echo "== $f"
    (sleep 15; docker stats --no-stream > $f-stats.txt) &
    PROTO=$p VUS=$v SIZE=$s docker compose run --rm -T k6 > $f.txt 2>&1
    wait
   done
  done
 done
done
