//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'triage_result_dto.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class TriageResultDto {
  /// Returns a new [TriageResultDto] instance.
  TriageResultDto({

     this.assessment,

    required  this.urgency,

     this.transitionMessage,

    required  this.source_,
  });

      /// Cuestionario sugerido; la persona siempre decide si lo hace.
  @JsonKey(
    
    name: r'assessment',
    required: false,
    includeIfNull: false,
  )


  final TriageResultDtoAssessmentEnum? assessment;



      /// Nivel de riesgo de docs/08. Con 2 o más la app muestra el protocolo de crisis.
          // minimum: 0
          // maximum: 3
  @JsonKey(
    
    name: r'urgency',
    required: true,
    includeIfNull: false,
  )


  final int urgency;



      /// Mensaje breve de transición. Siempre null con urgencia ≥ 2 (la respuesta de crisis no se genera).
  @JsonKey(
    
    name: r'transitionMessage',
    required: false,
    includeIfNull: false,
  )


  final String? transitionMessage;



      /// fallback = no se usó el LLM (falla, expiración, límite o respuesta inválida).
  @JsonKey(
    
    name: r'source',
    required: true,
    includeIfNull: false,
  )


  final TriageResultDtoSource_Enum source_;





    @override
    bool operator ==(Object other) => identical(this, other) || other is TriageResultDto &&
      other.assessment == assessment &&
      other.urgency == urgency &&
      other.transitionMessage == transitionMessage &&
      other.source_ == source_;

    @override
    int get hashCode =>
        (assessment == null ? 0 : assessment.hashCode) +
        urgency.hashCode +
        (transitionMessage == null ? 0 : transitionMessage.hashCode) +
        source_.hashCode;

  factory TriageResultDto.fromJson(Map<String, dynamic> json) => _$TriageResultDtoFromJson(json);

  Map<String, dynamic> toJson() => _$TriageResultDtoToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

/// Cuestionario sugerido; la persona siempre decide si lo hace.
enum TriageResultDtoAssessmentEnum {
@JsonValue(r'ASQ')
ASQ(r'ASQ'),
@JsonValue(r'HAM_A')
HAM_A(r'HAM_A'),
@JsonValue(r'TOP_8')
TOP_8(r'TOP_8');

const TriageResultDtoAssessmentEnum(this.value);

final String value;

@override
String toString() => value;
}


/// fallback = no se usó el LLM (falla, expiración, límite o respuesta inválida).
enum TriageResultDtoSource_Enum {
@JsonValue(r'llm')
llm(r'llm'),
@JsonValue(r'fallback')
fallback(r'fallback');

const TriageResultDtoSource_Enum(this.value);

final String value;

@override
String toString() => value;
}


