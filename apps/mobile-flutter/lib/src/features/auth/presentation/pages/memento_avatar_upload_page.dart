import 'dart:typed_data';

import 'package:flutter/material.dart';
import 'package:image_picker/image_picker.dart';

import '../../../../core/localization/build_context_localizations.dart';
import '../../../../shared/presentation/widgets/memento_account_avatar.dart';
import '../../../../shared/presentation/widgets/memento_auth_feedback.dart';
import '../../../../shared/presentation/widgets/memento_mingming_companion.dart';
import '../../../dashboard/presentation/widgets/medical_grid_background.dart';
import '../../application/memento_auth_controller.dart';
import '../../infrastructure/identity_auth_api_client.dart';

/// Account avatar selection and Aliyun OSS upload page.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MementoAvatarUploadPage extends StatefulWidget {
  MementoAvatarUploadPage({
    required this.authController,
    ImagePicker? imagePicker,
    super.key,
  }) : imagePicker = imagePicker ?? ImagePicker();

  final MementoAuthController authController;
  final ImagePicker imagePicker;

  @override
  State<MementoAvatarUploadPage> createState() =>
      _MementoAvatarUploadPageState();
}

class _MementoAvatarUploadPageState extends State<MementoAvatarUploadPage> {
  static const int _maximumAvatarBytes = 5 * 1024 * 1024;

  Uint8List? _selectedImageBytes;
  String _selectedFileName = '';
  bool _selecting = false;
  bool _uploading = false;

  @override
  Widget build(BuildContext context) {
    final session = widget.authController.value;
    final colorScheme = Theme.of(context).colorScheme;

    return Scaffold(
      body: Stack(
        children: [
          const Positioned.fill(child: MedicalGridBackground()),
          SafeArea(
            child: Center(
              child: ConstrainedBox(
                constraints: const BoxConstraints(maxWidth: 430),
                child: CustomScrollView(
                  slivers: [
                    SliverPadding(
                      padding: const EdgeInsets.fromLTRB(18, 10, 18, 28),
                      sliver: SliverList.list(
                        children: [
                          Row(
                            children: [
                              IconButton(
                                tooltip: MaterialLocalizations.of(
                                  context,
                                ).backButtonTooltip,
                                onPressed: _uploading
                                    ? null
                                    : () => Navigator.of(context).pop(),
                                style: IconButton.styleFrom(
                                  backgroundColor: colorScheme.surface,
                                  side: BorderSide(
                                    color: colorScheme.outlineVariant,
                                  ),
                                  fixedSize: const Size(46, 46),
                                ),
                                icon: const Icon(Icons.arrow_back_rounded),
                              ),
                              const SizedBox(width: 12),
                              Expanded(
                                child: Text(
                                  context.l10n.avatarPageTitle,
                                  style: Theme.of(
                                    context,
                                  ).textTheme.headlineSmall,
                                ),
                              ),
                            ],
                          ),
                          const SizedBox(height: 18),
                          MementoMingmingCompanion(
                            title: context.l10n.mingmingAccountCompanionTitle,
                            message: context.l10n.avatarMingmingMessage,
                          ),
                          const SizedBox(height: 16),
                          Container(
                            padding: const EdgeInsets.all(20),
                            decoration: BoxDecoration(
                              color: colorScheme.surface,
                              borderRadius: BorderRadius.circular(8),
                              border: Border.all(
                                color: colorScheme.outlineVariant,
                              ),
                            ),
                            child: Column(
                              children: [
                                Text(
                                  context.l10n.avatarPreviewTitle,
                                  style: Theme.of(context).textTheme.titleLarge,
                                ),
                                const SizedBox(height: 8),
                                Text(
                                  context.l10n.avatarPageDescription,
                                  textAlign: TextAlign.center,
                                  style: Theme.of(context).textTheme.bodyMedium,
                                ),
                                const SizedBox(height: 22),
                                _AvatarPreview(
                                  currentAvatarUrl: session.avatarUrl,
                                  selectedImageBytes: _selectedImageBytes,
                                ),
                                const SizedBox(height: 22),
                                Row(
                                  children: [
                                    Expanded(
                                      child: OutlinedButton.icon(
                                        onPressed: _canSelect
                                            ? () => _selectImage(
                                                ImageSource.gallery,
                                              )
                                            : null,
                                        icon: const Icon(
                                          Icons.photo_library_outlined,
                                        ),
                                        label: Text(
                                          context.l10n.avatarGalleryButton,
                                        ),
                                      ),
                                    ),
                                    const SizedBox(width: 10),
                                    Expanded(
                                      child: OutlinedButton.icon(
                                        onPressed: _canSelect
                                            ? () => _selectImage(
                                                ImageSource.camera,
                                              )
                                            : null,
                                        icon: const Icon(
                                          Icons.photo_camera_outlined,
                                        ),
                                        label: Text(
                                          context.l10n.avatarCameraButton,
                                        ),
                                      ),
                                    ),
                                  ],
                                ),
                                const SizedBox(height: 12),
                                SizedBox(
                                  width: double.infinity,
                                  height: 52,
                                  child: FilledButton.icon(
                                    onPressed:
                                        _selectedImageBytes == null ||
                                            _uploading
                                        ? null
                                        : _uploadAvatar,
                                    icon: _uploading
                                        ? const SizedBox(
                                            width: 18,
                                            height: 18,
                                            child: CircularProgressIndicator(
                                              strokeWidth: 2,
                                            ),
                                          )
                                        : const Icon(
                                            Icons.cloud_upload_outlined,
                                          ),
                                    label: Text(
                                      _uploading
                                          ? context.l10n.avatarUploading
                                          : context.l10n.avatarUploadButton,
                                    ),
                                  ),
                                ),
                                const SizedBox(height: 12),
                                Row(
                                  mainAxisAlignment: MainAxisAlignment.center,
                                  children: [
                                    Icon(
                                      Icons.verified_user_outlined,
                                      size: 18,
                                      color: colorScheme.primary,
                                    ),
                                    const SizedBox(width: 7),
                                    Flexible(
                                      child: Text(
                                        context.l10n.avatarFormatHint,
                                        textAlign: TextAlign.center,
                                        style: Theme.of(
                                          context,
                                        ).textTheme.bodySmall,
                                      ),
                                    ),
                                  ],
                                ),
                              ],
                            ),
                          ),
                        ],
                      ),
                    ),
                  ],
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }

  bool get _canSelect => !_selecting && !_uploading;

  Future<void> _selectImage(ImageSource source) async {
    setState(() => _selecting = true);
    try {
      final image = await widget.imagePicker.pickImage(
        source: source,
        maxWidth: 1440,
        maxHeight: 1440,
        imageQuality: 90,
      );
      if (image == null || !mounted) {
        return;
      }
      final bytes = await image.readAsBytes();
      if (!mounted) {
        return;
      }
      if (bytes.length > _maximumAvatarBytes) {
        MementoAuthFeedback.info(context, context.l10n.avatarTooLargeMessage);
        return;
      }
      setState(() {
        _selectedImageBytes = bytes;
        _selectedFileName = image.name;
      });
    } catch (_) {
      if (mounted) {
        MementoAuthFeedback.error(
          context,
          context.l10n.avatarSelectionFailedMessage,
        );
      }
    } finally {
      if (mounted) {
        setState(() => _selecting = false);
      }
    }
  }

  Future<void> _uploadAvatar() async {
    final imageBytes = _selectedImageBytes;
    if (imageBytes == null) {
      return;
    }
    setState(() => _uploading = true);
    try {
      await widget.authController.uploadCurrentAvatar(
        fileBytes: imageBytes,
        fileName: _selectedFileName,
      );
      if (!mounted) {
        return;
      }
      MementoAuthFeedback.success(
        context,
        context.l10n.avatarUploadSucceededMessage,
      );
      Navigator.of(context).pop(true);
    } on IdentityAuthApiException {
      if (mounted) {
        MementoAuthFeedback.error(
          context,
          context.l10n.avatarUploadFailedMessage,
        );
      }
    } catch (_) {
      if (mounted) {
        MementoAuthFeedback.error(
          context,
          context.l10n.avatarUploadFailedMessage,
        );
      }
    } finally {
      if (mounted) {
        setState(() => _uploading = false);
      }
    }
  }
}

class _AvatarPreview extends StatelessWidget {
  const _AvatarPreview({
    required this.currentAvatarUrl,
    required this.selectedImageBytes,
  });

  final String currentAvatarUrl;
  final Uint8List? selectedImageBytes;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Stack(
      clipBehavior: Clip.none,
      children: [
        Container(
          width: 184,
          height: 184,
          padding: const EdgeInsets.all(7),
          decoration: BoxDecoration(
            color: colorScheme.surfaceContainerHighest,
            shape: BoxShape.circle,
            border: Border.all(color: colorScheme.primary, width: 2),
          ),
          child: selectedImageBytes == null
              ? MementoAccountAvatar(avatarUrl: currentAvatarUrl, size: 168)
              : ClipOval(
                  child: Image.memory(
                    selectedImageBytes!,
                    width: 168,
                    height: 168,
                    fit: BoxFit.cover,
                  ),
                ),
        ),
        Positioned(
          right: 4,
          bottom: 8,
          child: Container(
            width: 46,
            height: 46,
            decoration: BoxDecoration(
              color: colorScheme.primary,
              shape: BoxShape.circle,
              border: Border.all(color: colorScheme.surface, width: 3),
            ),
            child: Icon(
              Icons.edit_rounded,
              color: colorScheme.onPrimary,
              size: 22,
            ),
          ),
        ),
      ],
    );
  }
}
