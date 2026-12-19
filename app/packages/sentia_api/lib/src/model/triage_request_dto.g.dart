// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'triage_request_dto.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$TriageRequestDtoCWProxy {
  TriageRequestDto message(String message);

  /// This function **does support** nullification of nullable fields. All `null` values passed to `non-nullable` fields will be ignored. You can also use `TriageRequestDto(...).copyWith.fieldName(...)` to override fields one at a time with nullification support.
  ///
  /// Usage
  /// ```dart
  /// TriageRequestDto(...).copyWith(id: 12, name: "My name")
  /// ````
  TriageRequestDto call({String message});
}

/// Proxy class for `copyWith` functionality. This is a callable class and can be used as follows: `instanceOfTriageRequestDto.copyWith(...)`. Additionally contains functions for specific fields e.g. `instanceOfTriageRequestDto.copyWith.fieldName(...)`
class _$TriageRequestDtoCWProxyImpl implements _$TriageRequestDtoCWProxy {
  const _$TriageRequestDtoCWProxyImpl(this._value);

  final TriageRequestDto _value;

  @override
  TriageRequestDto message(String message) => this(message: message);

  @override
  /// This function **does support** nullification of nullable fields. All `null` values passed to `non-nullable` fields will be ignored. You can also use `TriageRequestDto(...).copyWith.fieldName(...)` to override fields one at a time with nullification support.
  ///
  /// Usage
  /// ```dart
  /// TriageRequestDto(...).copyWith(id: 12, name: "My name")
  /// ````
  TriageRequestDto call({Object? message = const $CopyWithPlaceholder()}) {
    return TriageRequestDto(
      message: message == const $CopyWithPlaceholder()
          ? _value.message
          // ignore: cast_nullable_to_non_nullable
          : message as String,
    );
  }
}

extension $TriageRequestDtoCopyWith on TriageRequestDto {
  /// Returns a callable class that can be used as follows: `instanceOfTriageRequestDto.copyWith(...)` or like so:`instanceOfTriageRequestDto.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$TriageRequestDtoCWProxy get copyWith => _$TriageRequestDtoCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

TriageRequestDto _$TriageRequestDtoFromJson(Map<String, dynamic> json) =>
    $checkedCreate('TriageRequestDto', json, ($checkedConvert) {
      $checkKeys(json, requiredKeys: const ['message']);
      final val = TriageRequestDto(
        message: $checkedConvert('message', (v) => v as String),
      );
      return val;
    });

Map<String, dynamic> _$TriageRequestDtoToJson(TriageRequestDto instance) =>
    <String, dynamic>{'message': instance.message};
