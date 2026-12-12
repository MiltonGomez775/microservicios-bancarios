# Crea los topics y da a cada servicio solo lo que necesita. Se puede repetir.
set -e
. /opt/banco/admin-cliente.sh
BROKER=kafka:29092
ADMIN="--bootstrap-server $BROKER --command-config /tmp/admin.properties"

for topic in clientes.eventos clientes.eventos-dlt; do
    /opt/kafka/bin/kafka-topics.sh $ADMIN --create --if-not-exists \
        --topic "$topic" --partitions 3 --replication-factor 1
done

acl() {
    /opt/kafka/bin/kafka-acls.sh $ADMIN --add "$@" > /dev/null
}

# clientes-service: solo publica eventos de clientes.
acl --allow-principal User:clientes --operation Write --operation Describe --topic clientes.eventos

# cuentas-service: solo los lee y escribe en la cola de errores.
acl --allow-principal User:cuentas --operation Read --operation Describe --topic clientes.eventos
acl --allow-principal User:cuentas --operation Read --group cuentas-service
acl --allow-principal User:cuentas --operation Write --operation Describe --topic clientes.eventos-dlt

echo "topics y permisos listos"
