# 🏥 Sistema de Medicamentos API - Ktor + DynamoDB

API REST completa para gestión de medicamentos y seguimiento de dosis con **Bitmap Indexing** para optimización de almacenamiento y consultas.

## 🎯 Características Principales

- **Bitmap Indexing**: Optimización de almacenamiento para seguimiento diario
- **CRUD de Medicamentos**: Gestión completa de medicamentos por usuario
- **Registro de Dosis**: Seguimiento de tomas por comida (desayuno, almuerzo, cena)
- **Efectos Secundarios**: Registro y análisis de efectos secundarios
- **Analytics Avanzados**: Estadísticas de adherencia, rachas y análisis de efectos
- **Calendario Mensual**: Vista completa del mes con estado de cada día

## 🚀 Inicio Rápido

### 1. Iniciar DynamoDB Local
```bash
docker-compose up -d
```

### 2. Ejecutar la Aplicación
```bash
./gradlew run
```

### 3. Probar el Sistema
```bash
# Ejecutar script de pruebas completo
./test_medication_api.sh
```

## 📚 Documentación

- **[API Documentation](MEDICATION_API_README.md)**: Guía completa de endpoints y ejemplos
- **[Technical Documentation](BITMAP_INDEXING_TECHNICAL.md)**: Documentación técnica del bitmap indexing
- **[Test Script](test_medication_api.sh)**: Script de pruebas automatizadas

## 🗂️ Estructura del Proyecto

```
src/main/kotlin/com/poisonedyouth/
├── medication/
│   ├── Medication.kt              # Entidades y modelos
│   ├── MedicationRepository.kt    # Repositorio con bitmap operations
│   ├── MedicationService.kt       # Lógica de negocio
│   └── MedicationRouting.kt       # Endpoints de la API
├── plugins/
│   └── DynamoDbConfiguration.kt   # Configuración de DynamoDB
└── Application.kt                 # Configuración principal
```

## 💾 Ventajas del Bitmap Indexing

- **99% reducción en almacenamiento** (1 registro vs 93 registros por mes)
- **Consultas ultra-rápidas** (operaciones bit a bit)
- **Escalabilidad lineal** (un registro por mes)
- **Análisis complejos** (operaciones OR/AND/XOR)

## 🔧 Tecnologías

- **Ktor**: Framework web para Kotlin
- **DynamoDB**: Base de datos NoSQL
- **Kotlin**: Lenguaje de programación
- **Bitmap Indexing**: Técnica de optimización de datos

## 📊 Ejemplo de Uso

### Crear Medicamento
```bash
curl -X POST http://localhost:8080/api/medications \
  -H "Content-Type: application/json" \
  -H "X-User-ID: user123" \
  -d '{
    "name": "Paracetamol",
    "dosage": "1 tableta",
    "frequency": "three times daily",
    "startDate": "2024-01-01T00:00:00"
  }'
```

### Registrar Dosis
```bash
curl -X POST http://localhost:8080/api/medications/dose \
  -H "Content-Type: application/json" \
  -H "X-User-ID: user123" \
  -d '{
    "medicationId": "med123",
    "date": "2024-01-15",
    "mealType": "BREAKFAST",
    "taken": true
  }'
```

### Obtener Calendario
```bash
curl -X GET http://localhost:8080/api/medications/calendar/2024/1 \
  -H "X-User-ID: user123"
```

---

**¡Sistema listo para producción con optimización de bitmap indexing!** 🎉



Documentacion
https://poisonedyouth.github.io/DynamoDB_Advanced

