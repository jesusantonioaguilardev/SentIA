// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'triage_result_dto.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$TriageResultDtoCWProxy {
  TriageResultDto assessment(TriageResultDtoAssessmentEnum? assessment);

  TriageResultDto urgency(int urgency);

  TriageResultDto transitionMessage(String? transitionMessage);

  TriageResultDto source_(TriageResultDtoSource_Enum source_);

  /// This function **does support** nullification of nullable fields. All `null` values passed to `non-nullable` fields will be ignored. You can also use `TriageResultDto(...).copyWith.fieldName(...)` to override fields one at a time with nullification support.
  ///
  /// Usage
  /// ```dart
  /// TriageResultDto(...).copyWith(id: 12, name: "My name")
  /// ````
  TriageResultDto call({
    TriageResultDtoAssessmentEnum? assessment,
    int urgency,
    String? transitionMessage,
    TriageResultDtoSource_Enum source_,
  });
}

/// Proxy class for `copyWith` functionality. This is a callable class and can be used as follows: `instanceOfTriageResultDto.copyWith(...)`. Additionally contains functions for specific fields e.g. `instanceOfTriageResultDto.copyWith.fieldName(...)`
class _$TriageResultDtoCWProxyImpl implements _$TriageResultDtoCWProxy {
  const _$TriageResultDtoCWProxyImpl(this._value);

  final TriageResultDto _value;

  @override
  TriageResultDto assessment(TriageResultDtoAssessmentEnum? assessment) =>
      this(assessment: assessment);

  @override
  TriageResultDto urgency(int urgency) => this(urgency: urgency);

  @override
  TriageResultDto transitionMessage(String? transitionMessage) =>
      this(transitionMessage: transitionMessage);

  @override
  TriageResultDto source_(TriageResultDtoSource_Enum source_) =>
      this(source_: source_);

  @override
  /// This function **does support** nullification of nullable fields. All `null` values passed to `non-nullable` fields will be ignored. You can also use `TriageResultDto(...).copyWith.fieldName(...)` to override fields one at a time with nullification support.
  ///
  /// Usage
  /// ```dart
  /// TriageResultDto(...).copyWith(id: 12, name: "My name")
  /// ````
  TriageResultDto call({
    Object? assessment = const $CopyWithPlaceholder(),
    Object? urgency = const $CopyWithPlaceholder(),
    Object? transitionMessage = const $CopyWithPlaceholder(),
    Object? source_ = const $CopyWithPlaceholder(),
  }) {
    return TriageResultDto(
      assessment: assessment == const $CopyWithPlaceholder()
          ? _value.assessment
          // ignore: cast_nullable_to_non_nullable
          : assessment as TriageResultDtoAssessmentEnum?,
      urgency: urgency == const $CopyWithPlaceholder()
          ? _value.urgency
          // ignore: cast_nullable_to_non_nullable
          : urgency as int,
      transitionMessage: transitionMessage == const $CopyWithPlaceholder()
          ? _value.transitionMessage
          // ignore: cast_nullable_to_non_nullable
          : transitionMessage as String?,
      source_: source_ == const $CopyWithPlaceholder()
          ? _value.source_
          // ignore: cast_nullable_to_non_nullable
          : source_ as TriageResultDtoSource_Enum,
    );
  }
}

extension $TriageResultDtoCopyWith on TriageResultDto {
  /// Returns a callable class that can be used as follows: `instanceOfTriageResultDto.copyWith(...)` or like so:`instanceOfTriageResultDto.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$TriageResultDtoCWProxy get copyWith => _$TriageResultDtoCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

TriageResultDto _$TriageResultDtoFromJson(Map<String, dynamic> json) =>
    $checkedCreate('TriageResultDto', json, ($checkedConvert) {
      $checkKeys(json, requiredKeys: const ['urgency', 'source']);
      final val = TriageResultDto(
        assessment: $checkedConvert(
          'assessment',
          (v) => $enumDecodeNullable(_$TriageResultDtoAssessmentEnumEnumMap, v),
        ),
        urgency: $checkedConvert('urgency', (v) => (v as num).toInt()),
        transitionMessage: $checkedConvert(
          'transitionMessage',
          (v) => v as String?,
        ),
        source_: $checkedConvert(
          'source',
          (v) => $enumDecode(_$TriageResultDtoSource_EnumEnumMap, v),
        ),
      );
      return val;
    }, fieldKeyMap: const {'source_': 'source'});

Map<String, dynamic> _$TriageResultDtoToJson(
  TriageResultDto instance,
) => <String, dynamic>{
  'assessment': ?_$TriageResultDtoAssessmentEnumEnumMap[instance.assessment],
  'urgency': instance.urgency,
  'transitionMessage': ?instance.transitionMessage,
  'source': _$TriageResultDtoSource_EnumEnumMap[instance.source_]!,
};

const _$TriageResultDtoAssessmentEnumEnumMap = {
  TriageResultDtoAssessmentEnum.ASQ: 'ASQ',
  TriageResultDtoAssessmentEnum.HAM_A: 'HAM_A',
  TriageResultDtoAssessmentEnum.TOP_8: 'TOP_8',
};

const _$TriageResultDtoSource_EnumEnumMap = {
  TriageResultDtoSource_Enum.llm: 'llm',
  TriageResultDtoSource_Enum.fallback: 'fallback',
};
