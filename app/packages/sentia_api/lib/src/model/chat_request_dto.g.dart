// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'chat_request_dto.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$ChatRequestDtoCWProxy {
  ChatRequestDto sessionId(String? sessionId);

  ChatRequestDto message(String message);

  /// This function **does support** nullification of nullable fields. All `null` values passed to `non-nullable` fields will be ignored. You can also use `ChatRequestDto(...).copyWith.fieldName(...)` to override fields one at a time with nullification support.
  ///
  /// Usage
  /// ```dart
  /// ChatRequestDto(...).copyWith(id: 12, name: "My name")
  /// ````
  ChatRequestDto call({String? sessionId, String message});
}

/// Proxy class for `copyWith` functionality. This is a callable class and can be used as follows: `instanceOfChatRequestDto.copyWith(...)`. Additionally contains functions for specific fields e.g. `instanceOfChatRequestDto.copyWith.fieldName(...)`
class _$ChatRequestDtoCWProxyImpl implements _$ChatRequestDtoCWProxy {
  const _$ChatRequestDtoCWProxyImpl(this._value);

  final ChatRequestDto _value;

  @override
  ChatRequestDto sessionId(String? sessionId) => this(sessionId: sessionId);

  @override
  ChatRequestDto message(String message) => this(message: message);

  @override
  /// This function **does support** nullification of nullable fields. All `null` values passed to `non-nullable` fields will be ignored. You can also use `ChatRequestDto(...).copyWith.fieldName(...)` to override fields one at a time with nullification support.
  ///
  /// Usage
  /// ```dart
  /// ChatRequestDto(...).copyWith(id: 12, name: "My name")
  /// ````
  ChatRequestDto call({
    Object? sessionId = const $CopyWithPlaceholder(),
    Object? message = const $CopyWithPlaceholder(),
  }) {
    return ChatRequestDto(
      sessionId: sessionId == const $CopyWithPlaceholder()
          ? _value.sessionId
          // ignore: cast_nullable_to_non_nullable
          : sessionId as String?,
      message: message == const $CopyWithPlaceholder()
          ? _value.message
          // ignore: cast_nullable_to_non_nullable
          : message as String,
    );
  }
}

extension $ChatRequestDtoCopyWith on ChatRequestDto {
  /// Returns a callable class that can be used as follows: `instanceOfChatRequestDto.copyWith(...)` or like so:`instanceOfChatRequestDto.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$ChatRequestDtoCWProxy get copyWith => _$ChatRequestDtoCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

ChatRequestDto _$ChatRequestDtoFromJson(Map<String, dynamic> json) =>
    $checkedCreate('ChatRequestDto', json, ($checkedConvert) {
      $checkKeys(json, requiredKeys: const ['message']);
      final val = ChatRequestDto(
        sessionId: $checkedConvert('sessionId', (v) => v as String?),
        message: $checkedConvert('message', (v) => v as String),
      );
      return val;
    });

Map<String, dynamic> _$ChatRequestDtoToJson(ChatRequestDto instance) =>
    <String, dynamic>{
      'sessionId': ?instance.sessionId,
      'message': instance.message,
    };
