#!/usr/bin/env bash
# Ejecuta pruebas unitarias y genera reportes (Surefire + JaCoCo)
set -e
./mvnw clean verify
echo
echo "Reporte de pruebas : target/surefire-reports/"
echo "Cobertura (HTML)   : target/site/jacoco/index.html"
echo "Cobertura (XML/CSV): target/site/jacoco/jacoco.xml | jacoco.csv"
