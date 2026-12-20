# sentia_api.model.ChatEventsDoc

## Load the model package
```dart
import 'package:sentia_api/api.dart';
```

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**stream** | **String** | Flujo `text/event-stream`. Cada evento: `event: <nombre>` y `data: <JSON>`. `meta` {sessionId, riskLevel 0-3}: siempre primero. `delta` {text}: fragmento de la respuesta generada (solo con riesgo < 2). `crisis` {level, code, resourcesPath}: con riesgo >= 2; sin texto generado, la app muestra su respuesta de crisis aprobada y los recursos. `replaced` {code}: la respuesta generada se descartó por la revisión de salida; la app muestra su mensaje seguro. `done` {source: llm | crisis | replaced}: siempre último. | 

[[Back to Model list]](../README.md#documentation-for-models) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to README]](../README.md)


