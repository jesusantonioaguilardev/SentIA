//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'triage_request_dto.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class TriageRequestDto {
  /// Returns a new [TriageRequestDto] instance.
  TriageRequestDto({

    required  this.message,
  });

      /// Texto de la persona usuaria. No se guarda ni se registra.
  @JsonKey(
    
    name: r'message',
    required: true,
    includeIfNull: false,
  )


  final String message;





    @override
    bool operator ==(Object other) => identical(this, other) || other is TriageRequestDto &&
      other.message == message;

    @override
    int get hashCode =>
        message.hashCode;

  factory TriageRequestDto.fromJson(Map<String, dynamic> json) => _$TriageRequestDtoFromJson(json);

  Map<String, dynamic> toJson() => _$TriageRequestDtoToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

