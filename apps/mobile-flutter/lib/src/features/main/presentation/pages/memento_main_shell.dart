import 'package:flutter/material.dart';

import '../../../../core/localization/build_context_localizations.dart';
import '../../../../core/localization/memento_locale_controller.dart';
import '../../../../core/theme/memento_theme_controller.dart';
import '../../../auth/application/memento_auth_controller.dart';
import '../../../clinical/presentation/pages/clinical_training_page.dart';
import '../../../dashboard/presentation/pages/memento_home_page.dart';
import '../../../dashboard/presentation/widgets/memento_bottom_navigation.dart';
import '../../../learning/presentation/pages/medical_learning_page.dart';
import '../../../profile/presentation/pages/memento_profile_page.dart';
import '../../../residency/presentation/pages/residency_toolkit_page.dart';

/// Hosts the primary medical learning tabs and shared bottom navigation.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MementoMainShell extends StatefulWidget {
  const MementoMainShell({
    required this.localeController,
    required this.themeController,
    required this.authController,
    super.key,
  });

  final MementoLocaleController localeController;
  final MementoThemeController themeController;
  final MementoAuthController authController;

  @override
  State<MementoMainShell> createState() => _MementoMainShellState();
}

class _MementoMainShellState extends State<MementoMainShell> {
  int _selectedNavigationIndex = 0;

  @override
  Widget build(BuildContext context) {
    final l10n = context.l10n;

    return Scaffold(
      body: IndexedStack(
        index: _selectedNavigationIndex,
        children: [
          MementoHomePage(onNavigateToTab: _selectNavigationIndex),
          const MedicalLearningPage(),
          const ClinicalTrainingPage(),
          const ResidencyToolkitPage(),
          MementoProfilePage(
            localeController: widget.localeController,
            themeController: widget.themeController,
            authController: widget.authController,
          ),
        ],
      ),
      bottomNavigationBar: MementoBottomNavigation(
        selectedIndex: _selectedNavigationIndex,
        labels: [
          l10n.navHome,
          l10n.navLearning,
          l10n.navClinical,
          l10n.navResidency,
          l10n.navProfile,
        ],
        onSelected: (index) {
          setState(() => _selectedNavigationIndex = index);
        },
      ),
    );
  }

  void _selectNavigationIndex(int index) {
    setState(() => _selectedNavigationIndex = index);
  }
}
