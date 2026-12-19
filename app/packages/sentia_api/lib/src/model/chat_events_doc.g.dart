// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'chat_events_doc.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$ChatEventsDocCWProxy {
  ChatEventsDoc stream(String stream);

  /// This function **does support** nullification of nullable fields. All `null` values passed to `non-nullable` fields will be ignored. You can also use `ChatEventsDoc(...).copyWith.fieldName(...)` to override fields one at a time with nullification support.
  ///
  /// Usage
  /// ```dart
  /// ChatEventsDoc(...).copyWith(id: 12, name: "My name")
  /// ````
  ChatEventsDoc call({String stream});
}

/// Proxy class for `copyWith` functionality. This is a callable class and can be used as follows: `instanceOfChatEventsDoc.copyWith(...)`. Additionally contains functions for specific fields e.g. `instanceOfChatEventsDoc.copyWith.fieldName(...)`
class _$ChatEventsDocCWProxyImpl implements _$ChatEventsDocCWProxy {
  const _$ChatEventsDocCWProxyImpl(this._value);

  final ChatEventsDoc _value;

  @override
  ChatEventsDoc stream(String stream) => this(stream: stream);

  @override
  /// This function **does support** nullification of nullable fields. All `null` values passed to `non-nullable` fields will be ignored. You can also use `ChatEventsDoc(...).copyWith.fieldName(...)` to override fields one at a time with nullification support.
  ///
  /// Usage
  /// ```dart
  /// ChatEventsDoc(...).copyWith(id: 12, name: "My name")
  /// ````
  ChatEventsDoc call({Object? stream = const $CopyWithPlaceholder()}) {
    return ChatEventsDoc(
      stream: stream == const $CopyWithPlaceholder()
          ? _value.stream
          // ignore: cast_nullable_to_non_nullable
          : stream as String,
    );
  }
}

extension $ChatEventsDocCopyWith on ChatEventsDoc {
  /// Returns a callable class that can be used as follows: `instanceOfChatEventsDoc.copyWith(...)` or like so:`instanceOfChatEventsDoc.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$ChatEventsDocCWProxy get copyWith => _$ChatEventsDocCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

ChatEventsDoc _$ChatEventsDocFromJson(Map<String, dynamic> json) =>
    $checkedCreate('ChatEventsDoc', json, ($checkedConvert) {
      $checkKeys(json, requiredKeys: const ['stream']);
      final val = ChatEventsDoc(
        stream: $checkedConvert('stream', (v) => v as String),
      );
      return val;
    });

Map<String, dynamic> _$ChatEventsDocToJson(ChatEventsDoc instance) =>
    <String, dynamic>{'stream': instance.stream};
