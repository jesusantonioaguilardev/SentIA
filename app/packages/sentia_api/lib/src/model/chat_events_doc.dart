//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'chat_events_doc.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class ChatEventsDoc {
  /// Returns a new [ChatEventsDoc] instance.
  ChatEventsDoc({

    required  this.stream,
  });

      /// Flujo `text/event-stream`. Cada evento: `event: <nombre>` y `data: <JSON>`. `meta` {sessionId, riskLevel 0-3}: siempre primero. `delta` {text}: fragmento de la respuesta generada (solo con riesgo < 2). `crisis` {level, code, resourcesPath}: con riesgo >= 2; sin texto generado, la app muestra su respuesta de crisis aprobada y los recursos. `replaced` {code}: la respuesta generada se descartó por la revisión de salida; la app muestra su mensaje seguro. `done` {source: llm | crisis | replaced}: siempre último.
  @JsonKey(
    
    name: r'stream',
    required: true,
    includeIfNull: false,
  )


  final String stream;





    @override
    bool operator ==(Object other) => identical(this, other) || other is ChatEventsDoc &&
      other.stream == stream;

    @override
    int get hashCode =>
        stream.hashCode;

  factory ChatEventsDoc.fromJson(Map<String, dynamic> json) => _$ChatEventsDocFromJson(json);

  Map<String, dynamic> toJson() => _$ChatEventsDocToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

