. /opt/banco/admin-cliente.sh
/opt/kafka/bin/kafka-broker-api-versions.sh --bootstrap-server localhost:29092 \
    --command-config /tmp/admin.properties > /dev/null 2>&1
