//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'chat_request_dto.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class ChatRequestDto {
  /// Returns a new [ChatRequestDto] instance.
  ChatRequestDto({

     this.sessionId,

    required  this.message,
  });

      /// Sesión a continuar. Sin él se abre una nueva; el id llega en el evento `meta`.
  @JsonKey(
    
    name: r'sessionId',
    required: false,
    includeIfNull: false,
  )


  final String? sessionId;



      /// Texto de la persona usuaria. No se registra en logs.
  @JsonKey(
    
    name: r'message',
    required: true,
    includeIfNull: false,
  )


  final String message;





    @override
    bool operator ==(Object other) => identical(this, other) || other is ChatRequestDto &&
      other.sessionId == sessionId &&
      other.message == message;

    @override
    int get hashCode =>
        sessionId.hashCode +
        message.hashCode;

  factory ChatRequestDto.fromJson(Map<String, dynamic> json) => _$ChatRequestDtoFromJson(json);

  Map<String, dynamic> toJson() => _$ChatRequestDtoToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

