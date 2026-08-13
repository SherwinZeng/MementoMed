/// Residency toolkit data for shift work and rotation preparation.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class ResidencyToolkitSnapshot {
  const ResidencyToolkitSnapshot({
    required this.currentRotation,
    required this.weekLabel,
    required this.pendingTaskCount,
    required this.toolkits,
    required this.shiftChecklist,
  });

  final String currentRotation;
  final String weekLabel;
  final int pendingTaskCount;
  final List<ResidencyToolkitItem> toolkits;
  final List<ResidencyShiftChecklistItem> shiftChecklist;
}

/// Residency tool entry that supports repeated hospital workflows.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class ResidencyToolkitItem {
  const ResidencyToolkitItem({
    required this.title,
    required this.description,
    required this.badgeLabel,
    required this.iconCode,
  });

  final String title;
  final String description;
  final String badgeLabel;
  final String iconCode;
}

/// Checklist item for handoff, documentation, and duty preparation.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class ResidencyShiftChecklistItem {
  const ResidencyShiftChecklistItem({
    required this.title,
    required this.description,
    required this.statusLabel,
  });

  final String title;
  final String description;
  final String statusLabel;
}
