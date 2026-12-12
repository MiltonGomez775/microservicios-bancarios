# Deja la configuración del usuario administrador para las herramientas de Kafka.
umask 077
cat > /tmp/admin.properties <<EOF
security.protocol=SASL_PLAINTEXT
sasl.mechanism=PLAIN
sasl.jaas.config=org.apache.kafka.common.security.plain.PlainLoginModule required username="admin" password="$CLAVE_ADMIN";
EOF
