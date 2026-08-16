part of '../pages/memento_login_page.dart';

const _mingmingCaptchaAsset = 'assets/brand/mingming_doctor.png';

/// Generates one-time randomized Mingming slide challenges.
///
/// The mobile trajectory check improves interaction quality, while the backend
/// must remain responsible for production-grade anti-bot verification.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class _MementoSlideChallenge {
  final math.Random _random = math.Random.secure();
  _MementoActiveSlideChallenge? _activeChallenge;

  /// Builds a new branded puzzle with randomized artwork and target geometry.
  ///
  /// @return generated slide captcha model
  Future<SlideCaptchaModel?> build() async {
    const masterWidth = 320;
    const masterHeight = 174;
    final thumbSize = 50 + _random.nextInt(3) * 4;
    final artworkOnRight = _random.nextBool();
    final minTargetX = artworkOnRight ? 176 : 104;
    final maxTargetX = artworkOnRight
        ? masterWidth - thumbSize - 14
        : math.min(162, masterWidth - thumbSize - 14);
    final maxTargetY = masterHeight - thumbSize - 18;
    final targetX = minTargetX + _random.nextInt(maxTargetX - minTargetX + 1);
    final targetY = 34 + _random.nextInt(maxTargetY - 34 + 1);
    final seed = _random.nextInt(0x7fffffff);
    final puzzleVariant = _random.nextInt(3);
    final captchaId =
        'memento-med-mingming-${DateTime.now().microsecondsSinceEpoch}-${_random.nextInt(999999)}';
    final renderedImages = await _renderMingmingSlideImages(
      width: masterWidth,
      height: masterHeight,
      targetX: targetX,
      targetY: targetY,
      thumbSize: thumbSize,
      seed: seed,
      puzzleVariant: puzzleVariant,
      artworkOnRight: artworkOnRight,
    );
    _activeChallenge = _MementoActiveSlideChallenge(
      captchaId: captchaId,
      targetX: targetX.toDouble(),
      targetY: targetY,
      masterWidth: masterWidth,
      tolerance: 6 + _random.nextInt(5),
      createdAt: DateTime.now(),
    );
    return SlideCaptchaModel(
      captchaId: captchaId,
      captchaKey: 'memento-med-phone-security',
      displayX: 0,
      displayY: targetY,
      masterWidth: masterWidth,
      masterHeight: masterHeight,
      thumbWidth: thumbSize,
      thumbHeight: thumbSize,
      thumbSize: thumbSize,
      masterImageBase64: renderedImages.master,
      thumbImageBase64: renderedImages.thumb,
    );
  }

  /// Validates target accuracy, challenge lifetime, and a permissive human drag.
  ///
  /// @param attempt completed slider movement
  /// @return true when the active challenge is solved by a plausible gesture
  Future<bool> verify(_MementoSlideAttempt attempt) async {
    final active = _activeChallenge;
    if (active == null || active.consumed) {
      return false;
    }
    active.consumed = true;
    if (attempt.captchaId != active.captchaId ||
        DateTime.now().difference(active.createdAt) >
            const Duration(seconds: 90)) {
      return false;
    }
    if ((attempt.finalX - active.targetX).abs() > active.tolerance ||
        attempt.targetY != active.targetY) {
      return false;
    }
    if (attempt.elapsed < const Duration(milliseconds: 120) ||
        attempt.elapsed > const Duration(seconds: 12) ||
        attempt.trace.length < 3) {
      return false;
    }

    var forwardDistance = 0.0;
    var reverseDistance = 0.0;
    var largestStep = 0.0;
    for (var index = 1; index < attempt.trace.length; index++) {
      final delta = attempt.trace[index].x - attempt.trace[index - 1].x;
      largestStep = math.max(largestStep, delta.abs());
      if (delta >= 0) {
        forwardDistance += delta;
      } else {
        reverseDistance += delta.abs();
      }
    }
    final enoughTravel = forwardDistance >= active.targetX * 0.72;
    final reasonableCorrection =
        reverseDistance <= math.max(52, active.targetX * 0.48);
    final noTeleport = largestStep <= active.masterWidth * 0.62;
    return enoughTravel && reasonableCorrection && noTeleport;
  }
}

class _MementoActiveSlideChallenge {
  _MementoActiveSlideChallenge({
    required this.captchaId,
    required this.targetX,
    required this.targetY,
    required this.masterWidth,
    required this.tolerance,
    required this.createdAt,
  });

  final String captchaId;
  final double targetX;
  final int targetY;
  final int masterWidth;
  final int tolerance;
  final DateTime createdAt;
  bool consumed = false;
}

class _MementoSlideAttempt {
  const _MementoSlideAttempt({
    required this.captchaId,
    required this.finalX,
    required this.targetY,
    required this.elapsed,
    required this.trace,
  });

  final String captchaId;
  final double finalX;
  final int targetY;
  final Duration elapsed;
  final List<_MementoSlideTracePoint> trace;
}

class _MementoSlideTracePoint {
  const _MementoSlideTracePoint({
    required this.x,
    required this.elapsedMilliseconds,
  });

  final double x;
  final int elapsedMilliseconds;
}

/// Branded slide verification dialog with trajectory collection.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class _MementoSlideCaptchaDialog extends StatefulWidget {
  const _MementoSlideCaptchaDialog({
    required this.title,
    required this.challenge,
    required this.onSuccess,
  });

  final String title;
  final _MementoSlideChallenge challenge;
  final VoidCallback onSuccess;

  @override
  State<_MementoSlideCaptchaDialog> createState() =>
      _MementoSlideCaptchaDialogState();
}

class _MementoSlideCaptchaDialogState
    extends State<_MementoSlideCaptchaDialog> {
  SlideCaptchaModel? _model;
  final Stopwatch _dragStopwatch = Stopwatch();
  final List<_MementoSlideTracePoint> _trace = [];
  double _left = 0;
  bool _loading = true;
  bool _verifying = false;
  bool _retrying = false;
  int _loadSequence = 0;

  @override
  void initState() {
    super.initState();
    _loadChallenge();
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final model = _model;
    return Dialog(
      insetPadding: const EdgeInsets.symmetric(horizontal: 18, vertical: 24),
      backgroundColor: Colors.transparent,
      child: ConstrainedBox(
        constraints: const BoxConstraints(maxWidth: 368),
        child: Container(
          decoration: BoxDecoration(
            color: colorScheme.surface,
            borderRadius: BorderRadius.circular(8),
            border: Border.all(color: colorScheme.outlineVariant),
            boxShadow: [
              BoxShadow(
                color: Colors.black.withValues(alpha: 0.18),
                blurRadius: 24,
                offset: const Offset(0, 10),
              ),
            ],
          ),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              _buildHeader(context),
              Divider(height: 1, color: colorScheme.outlineVariant),
              Padding(
                padding: const EdgeInsets.fromLTRB(16, 14, 16, 16),
                child: _loading || model == null
                    ? _buildLoading(context)
                    : _buildChallenge(context, model),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildHeader(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    return Padding(
      padding: const EdgeInsets.fromLTRB(14, 12, 8, 12),
      child: Row(
        children: [
          Container(
            width: 48,
            height: 48,
            padding: const EdgeInsets.fromLTRB(3, 3, 3, 0),
            decoration: BoxDecoration(
              color: colorScheme.primaryContainer,
              shape: BoxShape.circle,
              border: Border.all(color: colorScheme.primary),
            ),
            clipBehavior: Clip.antiAlias,
            child: Image.asset(_mingmingCaptchaAsset, fit: BoxFit.cover),
          ),
          const SizedBox(width: 11),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  context.l10n.slideCaptchaMingmingTitle,
                  style: Theme.of(context).textTheme.titleMedium,
                ),
                const SizedBox(height: 3),
                Text(
                  widget.title,
                  style: Theme.of(context).textTheme.bodySmall?.copyWith(
                    color: colorScheme.onSurfaceVariant,
                  ),
                ),
              ],
            ),
          ),
          IconButton(
            onPressed: _loading || _verifying ? null : _loadChallenge,
            icon: const Icon(Icons.refresh_rounded),
            tooltip: context.l10n.slideCaptchaRefreshTooltip,
          ),
          IconButton(
            onPressed: _verifying ? null : () => Navigator.of(context).pop(),
            icon: const Icon(Icons.close_rounded),
            tooltip: MaterialLocalizations.of(context).closeButtonTooltip,
          ),
        ],
      ),
    );
  }

  Widget _buildLoading(BuildContext context) {
    return SizedBox(
      height: 258,
      child: Center(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            const CircularProgressIndicator(strokeWidth: 2.5),
            const SizedBox(height: 12),
            Text(
              context.l10n.slideCaptchaInstruction,
              style: Theme.of(context).textTheme.bodyMedium,
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildChallenge(BuildContext context, SlideCaptchaModel model) {
    final colorScheme = Theme.of(context).colorScheme;
    final logicalWidth = model.masterWidth!.toDouble();
    final logicalThumbWidth = model.thumbWidth!.toDouble();
    return LayoutBuilder(
      builder: (context, constraints) {
        final visualWidth = math.min(logicalWidth, constraints.maxWidth);
        final scale = visualWidth / logicalWidth;
        final visualThumbWidth = logicalThumbWidth * scale;
        final controlWidth = math.max(44.0, visualThumbWidth);
        final visualLeft = _left * scale;
        final controlLeft = visualLeft
            .clamp(0.0, math.max(0.0, visualWidth - controlWidth))
            .toDouble();
        return Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              context.l10n.slideCaptchaInstruction,
              style: Theme.of(context).textTheme.bodyMedium,
            ),
            const SizedBox(height: 11),
            Center(
              child: ClipRRect(
                borderRadius: BorderRadius.circular(8),
                child: SizedBox(
                  width: visualWidth,
                  height: model.masterHeight!.toDouble() * scale,
                  child: Stack(
                    children: [
                      Positioned.fill(
                        child: Image.memory(
                          model.masterImageBase64!,
                          fit: BoxFit.fill,
                          gaplessPlayback: true,
                        ),
                      ),
                      Positioned(
                        left: visualLeft,
                        top: model.displayY!.toDouble() * scale,
                        child: Image.memory(
                          model.thumbImageBase64!,
                          width: visualThumbWidth,
                          height: model.thumbHeight!.toDouble() * scale,
                          gaplessPlayback: true,
                        ),
                      ),
                    ],
                  ),
                ),
              ),
            ),
            const SizedBox(height: 10),
            Semantics(
              label: context.l10n.slideCaptchaAccessibilityLabel,
              slider: true,
              child: Center(
                child: SizedBox(
                  width: visualWidth,
                  height: 54,
                  child: Stack(
                    alignment: Alignment.centerLeft,
                    children: [
                      Container(
                        height: 42,
                        decoration: BoxDecoration(
                          color: colorScheme.surfaceContainerHighest,
                          borderRadius: BorderRadius.circular(8),
                          border: Border.all(color: colorScheme.outlineVariant),
                        ),
                        alignment: Alignment.center,
                        child: Text(
                          context.l10n.slideCaptchaDragHint,
                          style: Theme.of(context).textTheme.labelMedium
                              ?.copyWith(color: colorScheme.onSurfaceVariant),
                        ),
                      ),
                      Container(
                        width: math.min(
                          visualWidth,
                          visualLeft + controlWidth / 2,
                        ),
                        height: 42,
                        decoration: BoxDecoration(
                          color: colorScheme.primaryContainer.withValues(
                            alpha: 0.72,
                          ),
                          borderRadius: BorderRadius.circular(8),
                        ),
                      ),
                      Positioned(
                        left: controlLeft,
                        child: GestureDetector(
                          behavior: HitTestBehavior.opaque,
                          onHorizontalDragStart: _verifying
                              ? null
                              : (_) => _startDrag(),
                          onHorizontalDragUpdate: _verifying
                              ? null
                              : (details) => _updateDrag(
                                  details,
                                  model,
                                  coordinateScale: scale,
                                ),
                          onHorizontalDragEnd: _verifying
                              ? null
                              : (_) => _finishDrag(model),
                          child: Container(
                            width: controlWidth,
                            height: 50,
                            decoration: BoxDecoration(
                              color: colorScheme.primary,
                              borderRadius: BorderRadius.circular(8),
                              border: Border.all(color: colorScheme.onPrimary),
                            ),
                            child: ClipRRect(
                              borderRadius: BorderRadius.circular(7),
                              child: Stack(
                                alignment: Alignment.center,
                                children: [
                                  Positioned.fill(
                                    child: Image.asset(
                                      _mingmingCaptchaAsset,
                                      fit: BoxFit.cover,
                                      alignment: Alignment.topCenter,
                                    ),
                                  ),
                                  Positioned(
                                    right: 2,
                                    bottom: 2,
                                    child: Container(
                                      width: 18,
                                      height: 18,
                                      decoration: BoxDecoration(
                                        color: colorScheme.primary,
                                        shape: BoxShape.circle,
                                      ),
                                      child: Icon(
                                        Icons.chevron_right_rounded,
                                        size: 16,
                                        color: colorScheme.onPrimary,
                                      ),
                                    ),
                                  ),
                                ],
                              ),
                            ),
                          ),
                        ),
                      ),
                    ],
                  ),
                ),
              ),
            ),
            SizedBox(
              height: 22,
              child: AnimatedSwitcher(
                duration: const Duration(milliseconds: 180),
                child: _retrying
                    ? Text(
                        context.l10n.slideCaptchaRetryMessage,
                        key: const ValueKey('slide-captcha-retry'),
                        style: Theme.of(context).textTheme.bodySmall?.copyWith(
                          color: colorScheme.error,
                        ),
                      )
                    : null,
              ),
            ),
          ],
        );
      },
    );
  }

  Future<void> _loadChallenge() async {
    final sequence = ++_loadSequence;
    setState(() {
      _loading = true;
      _retrying = false;
      _left = 0;
    });
    final model = await widget.challenge.build();
    if (!mounted || sequence != _loadSequence) {
      return;
    }
    setState(() {
      _model = model;
      _left = model?.displayX?.toDouble() ?? 0;
      _loading = false;
    });
  }

  void _startDrag() {
    _trace.clear();
    _dragStopwatch
      ..reset()
      ..start();
    _trace.add(const _MementoSlideTracePoint(x: 0, elapsedMilliseconds: 0));
  }

  void _updateDrag(
    DragUpdateDetails details,
    SlideCaptchaModel model, {
    required double coordinateScale,
  }) {
    final maximum =
        model.masterWidth!.toDouble() - model.thumbWidth!.toDouble();
    setState(
      () => _left = (_left + details.delta.dx / coordinateScale).clamp(
        0,
        maximum,
      ),
    );
    _trace.add(
      _MementoSlideTracePoint(
        x: _left,
        elapsedMilliseconds: _dragStopwatch.elapsedMilliseconds,
      ),
    );
  }

  Future<void> _finishDrag(SlideCaptchaModel model) async {
    _dragStopwatch.stop();
    if (_trace.isEmpty || _verifying) {
      return;
    }
    _trace.add(
      _MementoSlideTracePoint(
        x: _left,
        elapsedMilliseconds: _dragStopwatch.elapsedMilliseconds,
      ),
    );
    setState(() => _verifying = true);
    final verified = await widget.challenge.verify(
      _MementoSlideAttempt(
        captchaId: model.captchaId!,
        finalX: _left,
        targetY: model.displayY!,
        elapsed: _dragStopwatch.elapsed,
        trace: List.unmodifiable(_trace),
      ),
    );
    if (!mounted) {
      return;
    }
    if (verified) {
      widget.onSuccess();
      return;
    }
    setState(() {
      _verifying = false;
      _retrying = true;
    });
    await Future<void>.delayed(const Duration(milliseconds: 650));
    if (mounted) {
      await _loadChallenge();
    }
  }
}

class _RenderedSlideImages {
  const _RenderedSlideImages({required this.master, required this.thumb});

  final Uint8List master;
  final Uint8List thumb;
}

class _MementoCaptchaPalette {
  const _MementoCaptchaPalette({
    required this.background,
    required this.band,
    required this.accent,
    required this.secondary,
    required this.grid,
  });

  final Color background;
  final Color band;
  final Color accent;
  final Color secondary;
  final Color grid;
}

const _mementoCaptchaPalettes = [
  _MementoCaptchaPalette(
    background: Color(0xFFEAF7F8),
    band: Color(0xFFFFE5D9),
    accent: Color(0xFF087F8C),
    secondary: Color(0xFFC65345),
    grid: Color(0xFF8AB9BC),
  ),
  _MementoCaptchaPalette(
    background: Color(0xFFF1F5FF),
    band: Color(0xFFFFF1C9),
    accent: Color(0xFF386CB5),
    secondary: Color(0xFF98642F),
    grid: Color(0xFFA8B7D2),
  ),
  _MementoCaptchaPalette(
    background: Color(0xFFEDF7F0),
    band: Color(0xFFFFE5E2),
    accent: Color(0xFF307B59),
    secondary: Color(0xFFB64945),
    grid: Color(0xFFA5C2AF),
  ),
  _MementoCaptchaPalette(
    background: Color(0xFFF7F1FA),
    band: Color(0xFFDFF4F1),
    accent: Color(0xFF755494),
    secondary: Color(0xFF167D7A),
    grid: Color(0xFFC0ADCC),
  ),
];

Future<ui.Image>? _cachedMingmingCaptchaImage;

Future<ui.Image> _loadMingmingCaptchaImage() {
  return _cachedMingmingCaptchaImage ??= _decodeMingmingCaptchaImage();
}

Future<ui.Image> _decodeMingmingCaptchaImage() async {
  final data = await rootBundle.load(_mingmingCaptchaAsset);
  final codec = await ui.instantiateImageCodec(data.buffer.asUint8List());
  final frame = await codec.getNextFrame();
  codec.dispose();
  return frame.image;
}

Future<_RenderedSlideImages> _renderMingmingSlideImages({
  required int width,
  required int height,
  required int targetX,
  required int targetY,
  required int thumbSize,
  required int seed,
  required int puzzleVariant,
  required bool artworkOnRight,
}) async {
  final random = math.Random(seed);
  final palette =
      _mementoCaptchaPalettes[random.nextInt(_mementoCaptchaPalettes.length)];
  final mingming = await _loadMingmingCaptchaImage();
  final baseRecorder = ui.PictureRecorder();
  final baseCanvas = Canvas(baseRecorder);
  baseCanvas.drawRect(
    Rect.fromLTWH(0, 0, width.toDouble(), height.toDouble()),
    Paint()..color = palette.background,
  );
  baseCanvas.drawRect(
    Rect.fromLTWH(
      artworkOnRight ? width * 0.43 : 0,
      0,
      width * 0.57,
      height.toDouble(),
    ),
    Paint()..color = palette.band,
  );
  final gridPaint = Paint()
    ..color = palette.grid.withValues(alpha: 0.42)
    ..strokeWidth = 1;
  final gridOffset = 6 + random.nextDouble() * 12;
  for (var x = gridOffset; x < width; x += 27) {
    baseCanvas.drawLine(Offset(x, 0), Offset(x, height.toDouble()), gridPaint);
  }
  for (var y = gridOffset; y < height; y += 27) {
    baseCanvas.drawLine(Offset(0, y), Offset(width.toDouble(), y), gridPaint);
  }

  final characterWidth = width * (0.57 + random.nextDouble() * 0.05);
  final characterHeight = characterWidth * 2 / 3;
  final characterLeft = artworkOnRight
      ? width - characterWidth + 6
      : -8 - random.nextDouble() * 8;
  final characterTop = height - characterHeight + 5;
  baseCanvas.drawImageRect(
    mingming,
    Rect.fromLTWH(0, 0, mingming.width.toDouble(), mingming.height.toDouble()),
    Rect.fromLTWH(characterLeft, characterTop, characterWidth, characterHeight),
    Paint()..filterQuality = FilterQuality.high,
  );

  final labelPainter = TextPainter(
    text: TextSpan(
      text: 'MINGMING',
      style: TextStyle(
        color: palette.accent,
        fontSize: 17,
        fontWeight: FontWeight.w900,
        letterSpacing: 0,
      ),
    ),
    textDirection: TextDirection.ltr,
  )..layout(maxWidth: width * 0.45);
  labelPainter.paint(
    baseCanvas,
    Offset(artworkOnRight ? 18 : width * 0.61, 20 + random.nextDouble() * 8),
  );
  _drawMedicalStudyMarks(
    baseCanvas,
    palette: palette,
    artworkOnRight: artworkOnRight,
    width: width.toDouble(),
    height: height.toDouble(),
    random: random,
  );

  final basePicture = baseRecorder.endRecording();
  final baseImage = await basePicture.toImage(width, height);
  final puzzlePath = _buildMementoPuzzlePath(
    thumbSize.toDouble(),
    puzzleVariant,
  );

  final thumbRecorder = ui.PictureRecorder();
  final thumbCanvas = Canvas(thumbRecorder);
  thumbCanvas.save();
  thumbCanvas.clipPath(puzzlePath);
  thumbCanvas.drawImageRect(
    baseImage,
    Rect.fromLTWH(
      targetX.toDouble(),
      targetY.toDouble(),
      thumbSize.toDouble(),
      thumbSize.toDouble(),
    ),
    Rect.fromLTWH(0, 0, thumbSize.toDouble(), thumbSize.toDouble()),
    Paint()..filterQuality = FilterQuality.high,
  );
  thumbCanvas.restore();
  thumbCanvas.drawPath(
    puzzlePath,
    Paint()
      ..color = Colors.white
      ..style = PaintingStyle.stroke
      ..strokeWidth = 2.2,
  );
  final thumbPicture = thumbRecorder.endRecording();
  final thumbImage = await thumbPicture.toImage(thumbSize, thumbSize);

  final masterRecorder = ui.PictureRecorder();
  final masterCanvas = Canvas(masterRecorder);
  masterCanvas.drawImage(baseImage, Offset.zero, Paint());
  final targetPath = puzzlePath.shift(
    Offset(targetX.toDouble(), targetY.toDouble()),
  );
  masterCanvas.drawPath(
    targetPath,
    Paint()..color = palette.accent.withValues(alpha: 0.30),
  );
  masterCanvas.drawPath(
    targetPath,
    Paint()
      ..color = Colors.white.withValues(alpha: 0.92)
      ..style = PaintingStyle.stroke
      ..strokeWidth = 2.2,
  );
  final masterPicture = masterRecorder.endRecording();
  final masterImage = await masterPicture.toImage(width, height);

  final masterBytes = await masterImage.toByteData(
    format: ui.ImageByteFormat.png,
  );
  final thumbBytes = await thumbImage.toByteData(
    format: ui.ImageByteFormat.png,
  );
  baseImage.dispose();
  masterImage.dispose();
  thumbImage.dispose();
  return _RenderedSlideImages(
    master: masterBytes!.buffer.asUint8List(),
    thumb: thumbBytes!.buffer.asUint8List(),
  );
}

Path _buildMementoPuzzlePath(double size, int variant) {
  final radius = size * 0.16;
  final base = switch (variant) {
    0 =>
      Path()..addRRect(
        RRect.fromRectAndRadius(
          Rect.fromLTWH(3, 3, size - radius - 4, size - 6),
          const Radius.circular(8),
        ),
      ),
    1 || 2 =>
      Path()..addRRect(
        RRect.fromRectAndRadius(
          Rect.fromLTWH(
            3,
            variant == 1 ? radius : 3,
            size - 6,
            size - radius - 3,
          ),
          const Radius.circular(8),
        ),
      ),
    _ => Path(),
  };
  final bump = switch (variant) {
    0 =>
      Path()..addOval(
        Rect.fromCircle(
          center: Offset(size - radius - 1, size / 2),
          radius: radius,
        ),
      ),
    1 =>
      Path()..addOval(
        Rect.fromCircle(center: Offset(size / 2, radius + 1), radius: radius),
      ),
    2 =>
      Path()..addOval(
        Rect.fromCircle(
          center: Offset(size / 2, size - radius - 1),
          radius: radius,
        ),
      ),
    _ => Path(),
  };
  return Path.combine(PathOperation.union, base, bump);
}

void _drawMedicalStudyMarks(
  Canvas canvas, {
  required _MementoCaptchaPalette palette,
  required bool artworkOnRight,
  required double width,
  required double height,
  required math.Random random,
}) {
  final originX = artworkOnRight ? 20.0 : width * 0.62;
  final linePaint = Paint()
    ..color = palette.secondary.withValues(alpha: 0.72)
    ..style = PaintingStyle.stroke
    ..strokeWidth = 2.2
    ..strokeCap = StrokeCap.round;
  final baseline = 85 + random.nextDouble() * 14;
  final pulsePath = Path()
    ..moveTo(originX, baseline)
    ..lineTo(originX + 18, baseline)
    ..lineTo(originX + 25, baseline - 12)
    ..lineTo(originX + 34, baseline + 15)
    ..lineTo(originX + 43, baseline - 22)
    ..lineTo(originX + 54, baseline)
    ..lineTo(originX + 84, baseline);
  canvas.drawPath(pulsePath, linePaint);

  final crossCenter = Offset(originX + 24, height - 31);
  canvas.drawLine(
    Offset(crossCenter.dx - 9, crossCenter.dy),
    Offset(crossCenter.dx + 9, crossCenter.dy),
    linePaint,
  );
  canvas.drawLine(
    Offset(crossCenter.dx, crossCenter.dy - 9),
    Offset(crossCenter.dx, crossCenter.dy + 9),
    linePaint,
  );
}
