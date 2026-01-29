#!/bin/bash

# edit this to your own path
# keep / at the end !
VOLUME_PREFIX="/mnt/containers/"

### do not touch below until you know what you are doing

[ -d ${VOLUME_PREFIX}/prometheus ] || mkdir -p ${VOLUME_PREFIX}/prometheus
[ -d ${VOLUME_PREFIX}/jmx-exporter ] || mkdir -p ${VOLUME_PREFIX}/jmx-exporter
[ -d ${VOLUME_PREFIX}/grafana/provisioning ] || mkdir -p ${VOLUME_PREFIX}/grafana/provisioning
[ -d ${VOLUME_PREFIX}/grafana/plugins ] || mkdir -p ${VOLUME_PREFIX}/grafana/plugins

cp -av containers/prometheus.yaml ${VOLUME_PREFIX}/prometheus
#(cd ${VOLUME_PREFIX}/jmx-exporter && curl -O https://github.com/prometheus/jmx_exporter/releases/download/1.5.0/jmx_prometheus_javaagent-1.5.0.jar)
cp -av containers/jmx-kafka.yaml ${VOLUME_PREFIX}/jmx-exporter/config.yaml

#https://grafana.com/api/plugins/hamedkarbasi93-kafka-datasource/versions/1.2.2/download


DOCKER_COMPOSE_TEMPLATE="docker-compose--kafka_kraft-kafkaui-prometheus-grafana.yaml.template"

DOCKER_COMPOSE_FINAL="$(echo ${DOCKER_COMPOSE_TEMPLATE} |sed 's/\.template//g')--last.yaml"

KAFKA_IMAGE_VERSION="4.0.0-debian-12-r10"
PROMETHEUS_IMAGE_VERSION="v3.8.1"


sed "s|{{VOLUME_PREFIX}}|${VOLUME_PREFIX}|g" ${DOCKER_COMPOSE_TEMPLATE} > ${DOCKER_COMPOSE_FINAL}
sed -i "s|{{KAFKA_IMAGE_VERSION}}|${KAFKA_IMAGE_VERSION}|g" ${DOCKER_COMPOSE_FINAL}
sed -i "s|{{PROMETHEUS_IMAGE_VERSION}}|${PROMETHEUS_IMAGE_VERSION}|g" ${DOCKER_COMPOSE_FINAL}

echo "execute:"
echo docker-compose -f ${DOCKER_COMPOSE} -d
