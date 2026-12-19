import 'package:test/test.dart';
import 'package:sentia_api/sentia_api.dart';

// tests for TriageResultDto
void main() {
  final TriageResultDto? instance = /* TriageResultDto(...) */ null;
  // TODO add properties to the entity

  group(TriageResultDto, () {
    // Cuestionario sugerido; la persona siempre decide si lo hace.
    // String assessment
    test('to test the property `assessment`', () async {
      // TODO
    });

    // Nivel de riesgo de docs/08. Con 2 o más la app muestra el protocolo de crisis.
    // int urgency
    test('to test the property `urgency`', () async {
      // TODO
    });

    // Mensaje breve de transición. Siempre null con urgencia ≥ 2 (la respuesta de crisis no se genera).
    // String transitionMessage
    test('to test the property `transitionMessage`', () async {
      // TODO
    });

    // fallback = no se usó el LLM (falla, expiración, límite o respuesta inválida).
    // String source_
    test('to test the property `source_`', () async {
      // TODO
    });

  });
}
