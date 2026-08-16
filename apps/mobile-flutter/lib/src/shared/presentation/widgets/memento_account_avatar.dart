import 'package:flutter/material.dart';

/// Displays a user's remote avatar with a neutral medical account fallback.
///
/// The fallback is intentionally independent from the Mingming brand image so
/// that a missing profile photo cannot be mistaken for the user's identity.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MementoAccountAvatar extends StatelessWidget {
  const MementoAccountAvatar({
    required this.avatarUrl,
    required this.size,
    super.key,
  });

  final String avatarUrl;
  final double size;

  @override
  Widget build(BuildContext context) {
    final normalizedAvatarUrl = avatarUrl.trim();

    return Container(
      width: size,
      height: size,
      padding: EdgeInsets.all(size >= 80 ? 5 : 3),
      decoration: BoxDecoration(
        shape: BoxShape.circle,
        gradient: LinearGradient(
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
          colors: normalizedAvatarUrl.isEmpty
              ? const [Color(0xFFEAF7F8), Color(0xFFEFF4FF)]
              : const [Color(0xFFFFF7EF), Color(0xFFEAF7F8)],
        ),
      ),
      child: ClipOval(
        child: normalizedAvatarUrl.isEmpty
            ? _DefaultAccountAvatarArtwork(size: size)
            : Image.network(
                normalizedAvatarUrl,
                width: size,
                height: size,
                fit: BoxFit.cover,
                errorBuilder: (context, error, stackTrace) {
                  return _DefaultAccountAvatarArtwork(size: size);
                },
              ),
      ),
    );
  }
}

class _DefaultAccountAvatarArtwork extends StatelessWidget {
  const _DefaultAccountAvatarArtwork({required this.size});

  final double size;

  @override
  Widget build(BuildContext context) {
    return ColoredBox(
      color: const Color(0xFFEAF7F8),
      child: Center(
        child: Icon(
          Icons.person_rounded,
          color: Theme.of(context).colorScheme.primary,
          size: size * 0.58,
        ),
      ),
    );
  }
}
