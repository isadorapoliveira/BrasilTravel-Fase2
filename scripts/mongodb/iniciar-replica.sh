#!/usr/bin/env bash
set -eu
URI='mongodb://mongo:27017/admin?directConnection=true'
mongosh "$URI" --quiet --eval 'if (!db.hello().setName) { rs.initiate({_id:"rs0",members:[{_id:0,host:"mongo:27017"}]}) }'
for i in $(seq 1 60); do
  if mongosh "$URI" --quiet --eval 'quit(db.hello().isWritablePrimary ? 0 : 1)' >/dev/null 2>&1; then
    if ! mongosh "$URI" --quiet --eval 'quit(db.getSiblingDB("admin").brasiltravel_init.findOne({_id:"schema-v2"}) ? 0 : 1)'; then
      mongosh "$URI" --quiet --file /scripts/criar-banco.js
      mongosh "$URI" --quiet --eval 'db.getSiblingDB("admin").brasiltravel_init.updateOne({_id:"schema-v2"},{$set:{pronto:true}},{upsert:true})'
    fi
    echo "Banco brasiltravel pronto (replica set rs0)."
    exit 0
  fi
  sleep 2
done
echo 'Replica set nao ficou pronto' >&2
exit 1
