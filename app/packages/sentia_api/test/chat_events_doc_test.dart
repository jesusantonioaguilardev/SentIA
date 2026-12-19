import 'package:test/test.dart';
import 'package:sentia_api/sentia_api.dart';

// tests for ChatEventsDoc
void main() {
  final ChatEventsDoc? instance = /* ChatEventsDoc(...) */ null;
  // TODO add properties to the entity

  group(ChatEventsDoc, () {
    // Flujo `text/event-stream`. Cada evento: `event: <nombre>` y `data: <JSON>`. `meta` {sessionId, riskLevel 0-3}: siempre primero. `delta` {text}: fragmento de la respuesta generada (solo con riesgo < 2). `crisis` {level, code, resourcesPath}: con riesgo >= 2; sin texto generado, la app muestra su respuesta de crisis aprobada y los recursos. `replaced` {code}: la respuesta generada se descartó por la revisión de salida; la app muestra su mensaje seguro. `done` {source: llm | crisis | replaced}: siempre último.
    // String stream
    test('to test the property `stream`', () async {
      // TODO
    });

  });
}
