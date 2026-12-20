# sentia_api.model.TriageResultDto

## Load the model package
```dart
import 'package:sentia_api/api.dart';
```

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**assessment** | **String** | Cuestionario sugerido; la persona siempre decide si lo hace. | [optional] 
**urgency** | **int** | Nivel de riesgo de docs/08. Con 2 o más la app muestra el protocolo de crisis. | 
**transitionMessage** | **String** | Mensaje breve de transición. Siempre null con urgencia ≥ 2 (la respuesta de crisis no se genera). | [optional] 
**source_** | **String** | fallback = no se usó el LLM (falla, expiración, límite o respuesta inválida). | 

[[Back to Model list]](../README.md#documentation-for-models) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to README]](../README.md)


