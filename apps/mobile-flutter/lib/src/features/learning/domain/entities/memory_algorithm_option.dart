/// Memory algorithm option returned by the medical education backend.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MemoryAlgorithmOption {
  const MemoryAlgorithmOption({
    required this.code,
    required this.messageKey,
    required this.displayName,
    required this.displayOrder,
  });

  final String code;
  final String messageKey;
  final String displayName;
  final int displayOrder;

  /// Builds a memory algorithm option from backend JSON.
  factory MemoryAlgorithmOption.fromJson(Map<String, Object?> json) {
    return MemoryAlgorithmOption(
      code: json['code'] as String? ?? '',
      messageKey: json['messageKey'] as String? ?? '',
      displayName: json['displayName'] as String? ?? '',
      displayOrder: (json['displayOrder'] as num?)?.toInt() ?? 0,
    );
  }
}
