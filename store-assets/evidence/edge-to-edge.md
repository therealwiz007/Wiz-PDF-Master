# Edge-to-edge evidence (WizEdgeToEdge helper, build 2.1.0 (15))

Method: release APK (R8 on), `dexdump -d` of every classes*.dex, list of the methods that call a banned API
(script: scan of `invoke-*` lines). Class names are R8-obfuscated; mapping.txt names below.

## Before: main @ 421b5aa (2.0.1 (14)), release APK
```
layoutInDisplayCutoutMode 2
    G2.g.B:(Landroid/view/WindowManager$LayoutParams;)V
    G2.g.q:(Landroid/view/WindowManager$LayoutParams;)V
setDecorFitsSystemWindows 1
    T1.I.a:(Landroid/view/Window;Z)V
setNavigationBarColor 2
    b.n.b:(Lb/C;Lb/C;Landroid/view/Window;Landroid/view/View;ZZ)V
    b.p.b:(Lb/C;Lb/C;Landroid/view/Window;Landroid/view/View;ZZ)V
setStatusBarColor 2
    b.n.b:(Lb/C;Lb/C;Landroid/view/Window;Landroid/view/View;ZZ)V
    b.p.b:(Lb/C;Lb/C;Landroid/view/Window;Landroid/view/View;ZZ)V
setStatusBarContrast 1
    V.K.p:(Landroid/view/Window;)V
setSystemUiVisibility 6
    T1.g0.a:(Z)V
    T1.g0.b:(Z)V
    T1.h0.a:(Z)V
    T1.h0.b:(Z)V
    Y2.k5.a:(Landroid/view/Window;Z)V
    com.google.android.play.core.common.PlayCoreDialogWrapperActivity.onCreate:(Landroid/os/Bundle;)V
```
Mapping: `b.n` = androidx.activity.EdgeToEdgeApi26, `b.p` = androidx.activity.EdgeToEdgeApi29 (setUp: setStatusBarColor +
setNavigationBarColor); `G2.g` = a R8 API-model outline (cutout mode, reached from EdgeToEdgeApi28/Base);
`T1.I` = androidx.core WindowCompat$Api30Impl; `T1.g0/h0` = WindowInsetsControllerCompat$Impl26/30;
`V.K` = compose DrawStretchOverscroll outline. These match Play's "start in" list for release 14 (b.o.b, b.q.b, G2.g.q).

## After: feat/pdf-master-2.1.0, release APK
```
setDecorFitsSystemWindows 1
    T1.I.a:(Landroid/view/Window;Z)V
setSystemUiVisibility 6
    T1.g0.a:(Z)V
    T1.g0.b:(Z)V
    T1.h0.a:(Z)V
    T1.h0.b:(Z)V
    Y2.k5.a:(Landroid/view/Window;Z)V
    com.google.android.play.core.common.PlayCoreDialogWrapperActivity.onCreate:(Landroid/os/Bundle;)V
```
- `setStatusBarColor`, `setNavigationBarColor`, `layoutInDisplayCutoutMode`: **0 callers** (were 2 + 2 + 2). No `androidx.activity.EdgeToEdge*` class left in the dex.
- Remaining, not on Play's list for this app: `T1.I.a` = androidx.core `WindowCompat.setDecorFitsSystemWindows` (our WizEdgeToEdge call, API 26-34 path);
  `setSystemUiVisibility` = androidx.core `WindowInsetsControllerCompat` (icon colours) and two Google libraries.
  LIBRARY-INTERNAL: Y2.k5 (com.google.android.gms.internal.mlkit_vision_barcode.zzpx), com.google.android.play.core.common.PlayCoreDialogWrapperActivity (play core).
- App source grep (`app/src`) for the banned APIs and theme attributes: 0 (see PRE_PUBLISH_CHECK.md).
